use chrono::{DateTime, Utc};
use sqlx::{Pool, Postgres};
use uuid::Uuid;

pub struct UpdateEventDriftInput<'a> {
    pub id: &'a Uuid,
    pub organizer_id: &'a Uuid,
    pub title: &'a str,
    pub description: &'a str,
    pub starts_at: &'a DateTime<Utc>,
    pub ends_at: &'a DateTime<Utc>,
    pub capacity: u32,
    pub location_or_url: Option<&'a str>,
}

pub async fn update_event_draft(
    input: UpdateEventDriftInput<'_>,
    db_pool: &Pool<Postgres>,
) -> Result<Option<()>, sqlx::Error> {
    let result = sqlx::query!(
        r#"
            UPDATE events 
            SET title = $1, description = $2, starts_at = $3, ends_at = $4, capacity = $5, location_or_url = $6, updated_at = NOW()
            WHERE id = $7 AND organizer_id = $8 AND status = 'DRAFT';
        "#,
        input.title,
        input.description,
        input.starts_at,
        input.ends_at,
        input.capacity as i32,
        input.location_or_url,
        input.id,
        input.organizer_id
    )
    .execute(db_pool)
    .await?;

    match result.rows_affected() {
        0 => Ok(None),
        _ => Ok(Some(())),
    }
}
