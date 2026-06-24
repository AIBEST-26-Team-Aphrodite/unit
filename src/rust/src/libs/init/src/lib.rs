use envconfig::Envconfig;
use exn::{Result, ResultExt};
use kafka_writer_rs::KafkaLogWriter;
use log_json_serializer::parse_log;
use rdkafka::{ClientConfig, config::FromClientConfig, producer::FutureProducer};
use redis::aio::ConnectionManager;
use sqlx::{Pool, Postgres, postgres::PgPoolOptions};
use std::{path::Path, time::Duration};
use tokio::time::sleep;

pub async fn init_postgres(
    user: &str,
    pass: &str,
    dns: &str,
    port: u16,
    db: &str,
    max_conn_pool: u32,
) -> Pool<Postgres> {
    let db_url: String = format!("postgres://{}:{}@{}:{}/{}", user, pass, dns, port, db);
    log::info!("creating a connection with db: {}", db);
    // log::debug!("postgres connection url: {db_url}");

    let pool = loop {
        let pool = PgPoolOptions::new()
            .max_connections(max_conn_pool)
            .connect(&db_url)
            .await;
        match pool {
            Ok(e) => {
                break e;
            }
            Err(err) => {
                log::error!("failed to connect to postres: {err}, retrying in a few secs");
                sleep(Duration::from_secs(30)).await;
                continue;
            }
        };
    };
    log::info!("connected to the db successfully");

    pool
}

#[derive(thiserror::Error, Debug)]
pub enum KafkaError {
    #[error("Failed to connect to Kafka to create producer")]
    Connecton,
}

pub async fn init_kafka<KafkaClient>(
    kafka_dns: &str,
    kafka_port: u16,
    msg_timeout: u64,
    group_id: Option<&str>,
) -> Result<KafkaClient, KafkaError>
where
    KafkaClient: FromClientConfig,
{
    let kafka_connect_url = format!("{}:{}", kafka_dns, kafka_port);
    println!("Kafka connect url is: {kafka_connect_url}");

    let mut config = ClientConfig::new();
    config
        .set("bootstrap.servers", kafka_connect_url)
        .set("message.timeout.ms", msg_timeout.to_string());

    if let Some(group) = group_id {
        config.set("group.id", group);
    }

    let client = config.create().or_raise(|| KafkaError::Connecton)?;

    println!("Connected to kafka successfully");

    Ok(client)
}

pub async fn init_logger(logs_topic: String, producer: Option<FutureProducer>) {
    let fern = fern::Dispatch::new()
        .format(|out, message, record| {
            out.finish(format_args!(
                "{}",
                parse_log(message, record).expect("failed to serialize log into json")
            ));
        })
        .level(log::LevelFilter::Info)
        .chain(std::io::stdout());

    let fern = {
        match producer {
            Some(ref client) => {
                let kafka_writer = Box::new(
                    KafkaLogWriter::new(client.to_owned(), Box::leak(Box::new(logs_topic))).await,
                );

                fern.chain(fern::Output::writer(kafka_writer, "\n"))
            }
            _ => fern,
        }
    };
    fern.apply().expect("failed to create logger");
    log::info!("inited logger");
}

#[derive(thiserror::Error, Debug)]
pub enum RedisError {
    #[error("Failed to open a connection with redis")]
    Open,
    #[error("Failed to create redis connection manager")]
    ConnManager,
}

pub async fn init_redis(connection_str: &str) -> Result<ConnectionManager, RedisError> {
    let client = redis::Client::open(connection_str).or_raise(|| RedisError::Open)?;
    ConnectionManager::new(client)
        .await
        .or_raise(|| RedisError::ConnManager)
}

pub fn load_env_vars<EnvVars: Envconfig>() -> &'static EnvVars {
    if cfg!(debug_assertions) {
        let dev_env_path = Path::new("./.env.dev");
        if let Err(e) = dotenv::from_path(dev_env_path) {
            println!(
                "Failed to load env file: {} file: {}, will try next from shell enviroment",
                dev_env_path.display(),
                e
            );
        }
    }

    let env_vars = EnvVars::init_from_env();
    match env_vars {
        Ok(e) => Box::leak(Box::new(e)) as &'static EnvVars,
        Err(e) => panic!("failed to load env vars: {}", e),
    }
}
