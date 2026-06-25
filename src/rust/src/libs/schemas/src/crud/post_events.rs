use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use utoipa::ToSchema;
use uuid::Uuid;

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Post::Events::Req)]
pub struct Req {
    pub title: String,
    pub description: String,
    pub starts_at: DateTime<Utc>,
    pub end_at: DateTime<Utc>,
    pub capacity: u32,
    pub location_or_url: Option<String>,
}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Post::Events::Res)]
pub struct Res {
    pub event_id: Uuid,
}
