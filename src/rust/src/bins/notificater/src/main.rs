use std::{
    net::{IpAddr, SocketAddr},
    ops::Deref,
    str::FromStr,
    time::Duration,
};

use axum::{Router, middleware::from_fn_with_state, routing::get};
use envconfig::Envconfig;
use rdkafka::{
    Message,
    consumer::{Consumer, StreamConsumer},
    producer::FutureProducer,
};
use redis::{AsyncCommands, aio::ConnectionManager};
use tokio::time::sleep;
use tower_http::{
    cors::{Any, CorsLayer},
    trace::TraceLayer,
};
use unit_init::{init_kafka, init_logger, init_redis, load_env_vars};
use unit_middleware::{
    jwt_headers_middleware::jwt_headers_middleware, logging_middleware::logging_middleware,
};
use unit_notifications::{Notification, send_notification};
use utoipa::OpenApi;
use utoipa_swagger_ui::SwaggerUi;
use uuid::Uuid;

use crate::{api_docs::ApiDoc, connection_store::ConnectionStore, endpoints::get_ping::get_ping};

pub mod api_docs;

pub mod connection_store;

pub mod endpoints;

pub struct AppStateInner {
    pub redis_pool: ConnectionManager,
    pub kafka_producer: FutureProducer,
    pub kafka_consumer: StreamConsumer,
    pub connection_store: ConnectionStore,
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
    #[envconfig(from = "KAFKA_DNS", default = "kafka")]
    pub kafka_dns: String,
    #[envconfig(from = "KAFKA_MESSAGE_TIMEOUT_MS", default = "5000")]
    pub kafka_message_timeout_ms: u64,
    #[envconfig(from = "KAFKA_NOTIFICATER_LOGS_TOPIC", default = "notificater_logs")]
    pub kafka_notificater_logs_topic: String,
    #[envconfig(from = "KAFKA_NOTIFICATIONS_TOPIC", default = "notifications")]
    pub kafka_notifications_topic: String,
    #[envconfig(
        from = "KAFKA_NOTIFICATIONS_CONSUMER_GROUP_ID",
        default = "notifications_consumer_group"
    )]
    pub kafka_notifications_consumer_group_id: String,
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
        env.kafka_notificater_logs_topic.to_owned(),
        Some(kafka_producer.to_owned()),
    )
    .await;

    // to init the kafka topic
    send_notification(
        &kafka_producer,
        &env.kafka_notifications_topic,
        Uuid::from_str("17138e87-d5bd-470c-b142-a8631306dc7e").unwrap(),
        Notification::RegistrationConfirmed("you are lucky :)".into()),
    )
    .await
    .unwrap();

    let kafka_consumer: StreamConsumer = init_kafka(
        &env.kafka_dns,
        env.kafka_port,
        env.kafka_message_timeout_ms,
        Some(&env.kafka_notifications_consumer_group_id),
    )
    .await
    .expect("failed to init kafka consumer");
    kafka_consumer
        .subscribe(&[&env.kafka_notifications_topic])
        .expect("Can't subscribe to specified consumer topic");

    let redis_pool = init_redis(&env.redis_connection_str)
        .await
        .expect("failed to connect to redis");

    let state = AppState::new(AppStateInner {
        kafka_producer,
        kafka_consumer,
        redis_pool,
        connection_store: ConnectionStore::new(),
    });

    let listener = {
        let addr = SocketAddr::new(env.notificater_bind_address, env.notificater_port);
        tokio::net::TcpListener::bind(addr).await.unwrap()
    };
    let cors = CorsLayer::new()
        .allow_origin(Any)
        .allow_methods(Any)
        .allow_headers(Any);

    let api_router = Router::new()
        .merge(endpoints::endpoints(&state))
        .with_state(state.clone())
        .layer(from_fn_with_state(state.clone(), jwt_headers_middleware))
        .layer(from_fn_with_state(state.clone(), logging_middleware))
        .layer(TraceLayer::new_for_http())
        .layer(cors);

    let router = Router::new()
        .merge(api_router)
        .merge(SwaggerUi::new("/swagger").url("/api-docs/openapi.json", ApiDoc::openapi()))
        .route("/ping", get(get_ping))
        .with_state(state.clone()); // Ensure state is provided to the final merged router if needed

    tokio::spawn(create_background_kafka_consumer(state.clone()));

    log::info!("Binding and listening on {listener:?}");

    axum::serve(
        listener,
        router.into_make_service_with_connect_info::<SocketAddr>(),
    )
    .await
    .unwrap();
}

pub async fn create_background_kafka_consumer(state: AppState) {
    loop {
        let kafka_msg = match state.kafka_consumer.recv().await {
            Ok(e) => e,
            Err(err) => {
                log::error!("failed to consume from kafka: {err}");
                sleep(Duration::from_secs(3)).await;
                continue;
            }
        };

        let notification = match kafka_msg.payload_view::<str>() {
            Some(Ok(e)) => e,
            _ => continue,
        };

        let key = match kafka_msg.key_view::<str>() {
            Some(Ok(e)) => e,
            _ => continue,
        };

        let user_id = match Uuid::from_str(key) {
            Ok(e) => e,
            Err(_) => {
                log::error!("The kafka key is not a uuid user id");
                continue;
            }
        };

        if !state
            .connection_store
            .send_notification(&user_id, notification.to_owned())
            .await
        {
            log::info!(
                "User {} not connected. Forwarding message to Redis cache.",
                user_id
            );
            let redis_key = format!("offline_notifications:{}", user_id);

            let mut redis_conn = state.redis_pool.clone();

            let redis_res: Result<(), redis::RedisError> =
                redis_conn.rpush(&redis_key, notification).await;

            if let Err(err) = redis_res {
                log::error!(
                    "Failed to cache notification in Redis for user {}: {}",
                    user_id,
                    err
                );
            }
        };
    }
}
