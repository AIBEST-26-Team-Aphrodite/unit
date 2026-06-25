use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use utoipa::ToSchema;
use uuid::Uuid;

#[derive(Serialize, Deserialize, ToSchema, Debug)]
#[schema(as = Get::Events::Res)]
pub struct Res {
    pub events: Vec<ResEvent>,
}

#[derive(Serialize, Deserialize, ToSchema, Debug)]
#[schema(as = Get::Events::Res::Event)]
pub struct ResEvent {
    pub id: Uuid,
    pub organizer_id: Uuid,
    pub title: String,
    pub description: String,
    pub starts_at: DateTime<Utc>,
    pub ends_at: DateTime<Utc>,
    pub capacity: i32,
    pub location_or_url: Option<String>,
    pub status: String,
    pub created_at: DateTime<Utc>,
    pub updated_at: DateTime<Utc>,
}
