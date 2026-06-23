use std::{
    net::{IpAddr, SocketAddr},
    ops::Deref,
};

use axum::{Router, middleware::from_fn_with_state};
use envconfig::Envconfig;
use rdkafka::{consumer::StreamConsumer, producer::FutureProducer};
use redis::aio::ConnectionManager;
use tower_http::{
    cors::{Any, CorsLayer},
    trace::TraceLayer,
};
use unit_init::{init_kafka, init_logger, init_redis, load_env_vars};
use unit_middleware::{
    jwt_headers_middleware::jwt_headers_middleware, logging_middleware::logging_middleware,
};

pub mod api_docs;

mod connection_store;

pub mod endpoints;

pub struct AppStateInner {
    pub redis_pool: ConnectionManager,
    pub kafka_producer: FutureProducer,
    pub kafka_consumer: StreamConsumer,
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

#[derive(Envconfig)]
pub struct EnvVars {
    #[envconfig(from = "RUST_LOG", default = "info")]
    pub rust_log: String,

    #[envconfig(from = "REDIS_CONNECTION_STR", default = "redis://127.0.0.1:6379")]
    pub redis_connection_str: String,

    #[envconfig(from = "UNIT_NOTIFICATER_PORT", default = "6464")]
    pub notificater_port: u16,
    #[envconfig(from = "UNIT_NOTIFICATER_BIND_ADDRESS", default = "0.0.0.0")]
    pub notificater_bind_address: IpAddr,
    #[envconfig(from = "UNIT_NOTIFICATER_DNS", default = "unit_notificater")]
    pub notificater_dns: String,

    // kafka
    #[envconfig(from = "KAFKA_PORT", default = "9092")]
    pub kafka_port: u16,
    #[envconfig(from = "KAFKA_DNS")]
    pub kafka_dns: String,
    #[envconfig(from = "KAFKA_MESSAGE_TIMEOUT_MS", default = "5000")]
    pub kafka_message_timeout_ms: u64,
    #[envconfig(from = "KAFKA_NOTIFICATER_LOGS_TOPIC", default = "notificater_logs")]
    pub kafka_notificater_logs_topic: String,
    #[envconfig(from = "KAFKA_NOTIFICATIONS_TOPIC", default = "notifications")]
    pub kafka_notifications_topic: String,
}

#[tokio::main]
async fn main() {
    let env: &'static EnvVars = load_env_vars();

    let kafka_producer: FutureProducer =
        init_kafka(&env.kafka_dns, env.kafka_port, env.kafka_message_timeout_ms)
            .await
            .expect("failed to init kafka producer");

    init_logger(
        env.kafka_notificater_logs_topic.to_owned(),
        Some(kafka_producer.to_owned()),
    )
    .await;

    let kafka_consumer: StreamConsumer =
        init_kafka(&env.kafka_dns, env.kafka_port, env.kafka_message_timeout_ms)
            .await
            .expect("failed to init kafka consumer");

    let redis_pool = init_redis(&env.redis_connection_str)
        .await
        .expect("failed to connect to redis");

    let state = AppState::new(AppStateInner {
        kafka_producer,
        kafka_consumer,
        redis_pool,
    });

    let listener = {
        let addr = SocketAddr::new(env.notificater_bind_address, env.notificater_port);
        tokio::net::TcpListener::bind(addr).await.unwrap()
    };
    let cors = CorsLayer::new()
        .allow_origin(Any)
        .allow_methods(Any)
        .allow_headers(Any);

    let router = Router::new()
        .merge(endpoints::endpoints(&state))
        .with_state(state.clone())
        .layer(from_fn_with_state(state.clone(), jwt_headers_middleware))
        .layer(from_fn_with_state(state.clone(), logging_middleware))
        .layer(TraceLayer::new_for_http())
        .layer(cors);
    log::info!("Binding and listening on {listener:?}");
    axum::serve(
        listener,
        router.into_make_service_with_connect_info::<SocketAddr>(),
    )
    .await
    .unwrap();
}

// pub async fn create_background_kafka_consumer(state: AppState) {
//     loop {
//         let msg = match state.kafka_consumer.recv().await {
//             Ok(e) => e,
//             Err(err) => {
//                 log::error!("failed to consume from kafka: {err}");
//                 continue;
//             }
//         };
//     }
// }
