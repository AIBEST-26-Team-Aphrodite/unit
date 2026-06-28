use sqlx::{Pool, Postgres};
use uuid::Uuid;

use crate::tables::Events;

pub async fn get_events_for_organizer(
    organizer_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<Vec<Events>, sqlx::Error> {
    let events = sqlx::query_as!(
        Events,
        r#"
            SELECT *
            FROM events 
            WHERE status = 'PUBLISHED' OR organizer_id = $1 
            ORDER BY starts_at ASC;
        "#,
        organizer_id
    )
    .fetch_all(db_pool) // Use fetch_all to retrieve multiple rows
    .await?;

    Ok(events)
}
