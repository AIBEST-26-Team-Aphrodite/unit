use std::{
    net::{IpAddr, SocketAddr},
    ops::Deref,
};

use argon2::Argon2;
use axum::{Router, middleware::from_fn_with_state, routing::get};
use envconfig::Envconfig;
use rdkafka::producer::FutureProducer;
use sqlx::{Pool, Postgres};
use tower_http::{
    cors::{Any, CorsLayer},
    trace::TraceLayer,
};
use unit_auth::{KeyPair, rsa_key_pair_generator::generate_rsa_keypair};
use unit_init::{init_kafka, init_logger, init_postgres, load_env_vars};
use unit_middleware::logging_middleware::logging_middleware;
use utoipa::OpenApi;
use utoipa_swagger_ui::SwaggerUi;

use crate::{api_docs::ApiDoc, endpoints::get_ping::get_ping};

pub mod api_docs;

pub struct AppStateInner {
    pub db_pool: Pool<Postgres>,
    pub kafka_producer: FutureProducer,
    pub ec_key_pair: KeyPair,
    pub argon2: Argon2<'static>,
}

#[derive(Clone)]
pub struct AppState(&'static AppStateInner);
impl Deref for AppState {
    type Target = AppStateInner;

    fn deref(&self) -> &Self::Target {
        self.0
    }
}
impl AppState {
    pub fn new(inner: AppStateInner) -> Self {
        let inner = Box::leak(Box::new(inner));
        Self(inner)
    }
}

mod endpoints;

#[derive(Envconfig)]
pub struct EnvVars {
    #[envconfig(from = "RUST_LOG", default = "info")]
    pub rust_log: String,

    #[envconfig(from = "UNIT_AUTH_PORT", default = "6565")]
    pub auth_port: u16,
    #[envconfig(from = "UNIT_AUTH_BIND_ADDRESS", default = "0.0.0.0")]
    pub auth_bind_address: IpAddr,
    #[envconfig(from = "UNIT_AUTH_DNS", default = "unit_auth")]
    pub auth_dns: String,

    // kafka
    #[envconfig(from = "KAFKA_PORT", default = "9092")]
    pub kafka_port: u16,
    #[envconfig(from = "KAFKA_DNS", default = "kafka")]
    pub kafka_dns: String,
    #[envconfig(from = "KAFKA_MESSAGE_TIMEOUT_MS", default = "5000")]
    pub kafka_message_timeout_ms: u64,
    #[envconfig(from = "KAFKA_AUTH_LOGS_TOPIC", default = "auth_logs")]
    pub kafka_auth_logs_topic: String,

    // Postgres
    #[envconfig(from = "POSTGRES_USER")]
    pub postgres_user: String,
    #[envconfig(from = "POSTGRES_PASSWORD")]
    pub postgres_password: String,
    #[envconfig(from = "POSTGRES_DB")]
    pub postgres_db: String,
    #[envconfig(from = "DB_DNS", default = "postgres")]
    pub db_dns: String,
    #[envconfig(from = "DB_PORT", default = "5432")]
    pub db_port: u16,
    #[envconfig(from = "POOL_MAX_CONN", default = "5")]
    pub pool_max_conn: u32,
}

#[tokio::main]
async fn main() {
    let env: &'static EnvVars = load_env_vars();

    let kafka_producer: FutureProducer = init_kafka(
        &env.kafka_dns,
        env.kafka_port,
        env.kafka_message_timeout_ms,
        None,
    )
    .await
    .expect("failed to init kafka producer");

    init_logger(
        env.kafka_auth_logs_topic.to_owned(),
        Some(kafka_producer.to_owned()),
    )
    .await;

    let db_pool = init_postgres(
        &env.postgres_user,
        &env.postgres_password,
        &env.db_dns,
        env.db_port,
        &env.postgres_db,
        env.pool_max_conn,
    )
    .await;

    log::info!("running migrations!");
    sqlx::migrate!("./../../../migrations")
        .run(&db_pool)
        .await
        .expect("failed to run sql migrations");

    let ec_key_pair = generate_rsa_keypair().expect("failed to generate rsa key pair in init");
    let argon2 = Argon2::default();
    let state = AppState::new(AppStateInner {
        db_pool,
        kafka_producer,
        ec_key_pair,
        argon2,
    });

    let listener = {
        let addr = SocketAddr::new(env.auth_bind_address, env.auth_port);
        tokio::net::TcpListener::bind(addr).await.unwrap()
    };
    let cors = CorsLayer::new()
        .allow_origin(Any)
        .allow_methods(Any)
        .allow_headers(Any);
    let api_router = Router::new()
        .merge(endpoints::endpoints(&state))
        .with_state(state.clone())
        // .layer(from_fn_with_state(state.clone(), jwt_headers_middleware))
        .layer(from_fn_with_state(state.clone(), logging_middleware))
        .layer(TraceLayer::new_for_http())
        .layer(cors);

    let router = Router::new()
        .merge(api_router)
        .merge(SwaggerUi::new("/swagger").url("/api-docs/openapi.json", ApiDoc::openapi()))
        .route("/ping", get(get_ping))
        .with_state(state.clone()); // Ensure state is provided to the final merged router if needed

    log::info!("Binding and listening on {listener:?}");
    axum::serve(
        listener,
        router.into_make_service_with_connect_info::<SocketAddr>(),
    )
    .await
    .unwrap();
}
