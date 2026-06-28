use chrono::{DateTime, Utc};
use sqlx::{Pool, Postgres};
use uuid::Uuid;

#[derive(Debug, serde::Serialize, sqlx::FromRow)]
pub struct EventWithMetrics {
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
    pub confirmed_count: i64,
    pub waitlist_count: i64,
}

pub async fn get_event_with_metrics_by_id(
    event_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<Option<EventWithMetrics>, sqlx::Error> {
    let event = sqlx::query_as!(
        EventWithMetrics,
        r#"
            SELECT 
                e.id, e.organizer_id, e.title, e.description, e.starts_at, e.ends_at, 
                e.capacity, e.location_or_url, e.status, e.created_at, e.updated_at,
                COALESCE(COUNT(CASE WHEN r.status = 'CONFIRMED' THEN 1 END), 0) AS "confirmed_count!",
                COALESCE(COUNT(CASE WHEN r.status = 'WAITLISTED' THEN 1 END), 0) AS "waitlist_count!"
            FROM events e
            LEFT JOIN registrations r ON e.id = r.event_id
            WHERE e.id = $1
            GROUP BY e.id;
        "#,
        event_id
    )
    .fetch_optional(db_pool)
    .await?;

    Ok(event)
}
