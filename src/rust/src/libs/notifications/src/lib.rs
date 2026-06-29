use exn::{Result, ResultExt, bail};
use rdkafka::{
    error::KafkaError,
    producer::{FutureProducer, FutureRecord},
    util::Timeout,
};
use serde::{Deserialize, Serialize};
use std::time::Duration;
use uuid::Uuid;

#[derive(Deserialize, Serialize)]
pub enum Notification {
    RegistrationConfirmed(String),
    EventCancelled(String),
}

#[derive(thiserror::Error, Debug)]
pub enum Error {
    #[error("failed to serialize the notification to get send to kafka")]
    Json,

    #[error("failed to deliver notification over kafka: {0}")]
    Deliver(KafkaError),
}

pub async fn send_notification(
    kafka_producer: &FutureProducer,
    kafka_notifications_topic: &str,
    user_id: Uuid,
    notification: Notification,
) -> Result<(), Error> {
    let payload = serde_json::to_string(&notification).or_raise(|| Error::Json)?;
    let user_id_key = user_id.to_string();

    let record = FutureRecord::to(kafka_notifications_topic)
        .payload(&payload)
        .key(&user_id_key);

    if let Err((err, _)) = kafka_producer
        .send(record, Timeout::After(Duration::from_secs(10)))
        .await
    {
        bail!(Error::Deliver(err));
    }

    Ok(())
}
