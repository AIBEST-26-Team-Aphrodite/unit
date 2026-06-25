use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use uuid::Uuid;

#[derive(Debug, Serialize, Deserialize, sqlx::FromRow)]
pub struct Registrations {
    pub id: Uuid,
    pub event_id: Uuid,
    pub user_id: Uuid,
    pub status: String, // CONFIRMED, WAITLISTED, CANCELLED
    pub created_at: DateTime<Utc>,
    pub updated_at: DateTime<Utc>,
}
