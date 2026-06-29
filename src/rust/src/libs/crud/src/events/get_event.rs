use sqlx::{Pool, Postgres};
use uuid::Uuid;

use crate::tables::Events;

pub async fn get_event(
    event_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<Option<Events>, sqlx::Error> {
    let event = sqlx::query_as!(
        Events,
        r#"
            SELECT * FROM events
            WHERE id = $1;
        "#,
        event_id
    )
    .fetch_optional(db_pool)
    .await?;

    Ok(event)
}
