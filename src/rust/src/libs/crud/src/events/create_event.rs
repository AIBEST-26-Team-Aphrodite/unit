use chrono::{DateTime, Utc};
use exn::Result;
use sqlx::{Pool, Postgres};
use uuid::Uuid;

pub struct CreateEventInput<'a> {
    pub organizer_id: &'a Uuid,
    pub title: &'a str,
    pub description: &'a str,
    pub starts_at: &'a DateTime<Utc>,
    pub end_at: &'a DateTime<Utc>,
    pub capacity: u32,
    pub location_or_url: Option<&'a str>,
}

pub async fn create_event(
    input: CreateEventInput<'_>,
    db_pool: &Pool<Postgres>,
) -> Result<Uuid, sqlx::Error> {
    let event_id = Uuid::new_v4();

    sqlx::query!(
        r#"
            INSERT INTO events (id, organizer_id, title, description, starts_at, ends_at, capacity, location_or_url, status)
            VALUES ($1, $2, $3, $4, $5, $6, $7, $8, 'DRAFT');
        "#,
        event_id,
        input.organizer_id,
        input.title,
        input.description,
        input.starts_at,
        input.end_at,
        input.capacity as i32,
        input.location_or_url,
    )
    .execute(db_pool)
    .await?;

    Ok(event_id)
}
