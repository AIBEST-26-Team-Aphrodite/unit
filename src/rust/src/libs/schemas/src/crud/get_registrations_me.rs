use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use utoipa::ToSchema;
use uuid::Uuid;

// #[derive(Serialize, Deserialize, ToSchema, Debug)]
// #[schema(as = Get::Registrations::Me::Req)]
// pub struct Req {}

#[derive(Serialize, Deserialize, ToSchema, Debug)]
#[schema(as = Get::Registrations::Me::Res)]
pub struct Res {
    pub registrations: Vec<ResRegistration>,
}

#[derive(Serialize, Deserialize, ToSchema, Debug)]
#[schema(as = Get::Registrations::Me::Res::ResRegistration)]
pub struct ResRegistration {
    pub id: Uuid,
    pub event_id: Uuid,
    pub title: String,
    pub starts_at: DateTime<Utc>,
    pub status: String,
    pub created_at: DateTime<Utc>,
    pub waitlist_position: Option<i64>,
}
