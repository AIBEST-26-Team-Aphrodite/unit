use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use utoipa::ToSchema;

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Put::Events::EventId::Req)]
pub struct Req {
    pub title: String,
    pub description: String,
    pub starts_at: DateTime<Utc>,
    pub ends_at: DateTime<Utc>,
    pub capacity: u32,
    pub location_or_url: Option<String>,
}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Put::Events::EventId::Res)]
pub struct Res {}
