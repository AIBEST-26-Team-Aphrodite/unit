use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use uuid::Uuid;

#[derive(Debug, Serialize, Deserialize, sqlx::FromRow)]
pub struct Events {
    pub id: Uuid,
    pub organizer_id: Uuid,
    pub title: String,
    pub description: String,
    pub starts_at: DateTime<Utc>,
    pub ends_at: DateTime<Utc>,
    pub capacity: i32,
    pub location_or_url: Option<String>,
    pub status: String, // DRAFT, PUBLISHED, CANCELLED
    pub created_at: DateTime<Utc>,
    pub updated_at: DateTime<Utc>,
}
