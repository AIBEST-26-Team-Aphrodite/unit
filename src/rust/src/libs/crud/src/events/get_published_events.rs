use crate::tables::Events;
use sqlx::{Pool, Postgres};

pub async fn get_published_events(
    limit: i64,
    offset: i64,
    db_pool: &Pool<Postgres>,
) -> Result<Vec<Events>, sqlx::Error> {
    let events = sqlx::query_as!(
        Events,
        r#"
            SELECT *
            FROM events 
            WHERE status = 'PUBLISHED' 
            ORDER BY starts_at ASC
            LIMIT $1 OFFSET $2;
        "#,
        limit,
        offset
    )
    .fetch_all(db_pool)
    .await?;

    Ok(events)
}
