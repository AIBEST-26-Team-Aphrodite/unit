use envconfig::Envconfig;
use rdkafka::producer::FutureProducer;
use unit_init::{init_kafka_producer, init_logger, init_postgres, load_env_vars};

#[derive(Envconfig)]
pub struct EnvVars {
    #[envconfig(from = "RUST_LOG", default = "info")]
    pub rust_log: String,

    // kafka
    #[envconfig(from = "KAFKA_PORT", default = "19092")]
    pub kafka_port: u16,
    #[envconfig(from = "KAFKA_DNS")]
    pub kafka_dns: Option<String>, // depending if this is none you can disable kafka logging
    #[envconfig(from = "KAFKA_MESSAGE_TIMEOUT_MS", default = "5000")]
    pub kafka_message_timeout_ms: u64,
    #[envconfig(from = "KAFKA_HARVESTER_LOGS_TOPIC", default = "harvester_logs")]
    pub kafka_harvester_logs_topic: String,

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
    #[envconfig(from = "POOL_MAX_CONN", default = "25")]
    pub pool_max_conn: u32,
}

#[tokio::main]
async fn main() {
    let env: &'static EnvVars = load_env_vars();

    let producer: Option<FutureProducer> = match env.kafka_dns.as_ref() {
        Some(dns) => {
            let p = init_kafka_producer(dns, env.kafka_port, env.kafka_message_timeout_ms)
                .await
                .expect("failed to init kafka producer");
            Some(p)
        }
        None => None,
    };

    init_logger(
        env.kafka_harvester_logs_topic.to_owned(),
        producer.to_owned(),
    )
    .await;

    let _db_pool = init_postgres(
        &env.postgres_user,
        &env.postgres_password,
        &env.db_dns,
        env.db_port,
        &env.postgres_db,
        env.pool_max_conn,
    )
    .await;

    log::info!("we are so kafka");
}
