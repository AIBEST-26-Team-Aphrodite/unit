use crate::tables::Events;
use sqlx::{Pool, Postgres};
use uuid::Uuid;

pub async fn get_events_for_organizer(
    organizer_id: &Uuid,
    limit: i64,
    offset: i64,
    db_pool: &Pool<Postgres>,
) -> Result<Vec<Events>, sqlx::Error> {
    let events = sqlx::query_as!(
        Events,
        r#"
            SELECT *
            FROM events 
            WHERE status = 'PUBLISHED' OR organizer_id = $1 
            ORDER BY starts_at ASC
            LIMIT $2 OFFSET $3;
        "#,
        organizer_id,
        limit,
        offset
    )
    .fetch_all(db_pool)
    .await?;

    Ok(events)
}
