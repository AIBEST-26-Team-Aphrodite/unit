use crate::tables::Events;
use sqlx::{Pool, Postgres};

pub async fn get_published_events(db_pool: &Pool<Postgres>) -> Result<Vec<Events>, sqlx::Error> {
    let events = sqlx::query_as!(
        Events,
        r#"
            SELECT *
            FROM events 
            WHERE status = 'PUBLISHED' 
            ORDER BY starts_at ASC;
        "#
    )
    .fetch_all(db_pool) // Use fetch_all to retrieve multiple rows
    .await?;

    Ok(events)
}
