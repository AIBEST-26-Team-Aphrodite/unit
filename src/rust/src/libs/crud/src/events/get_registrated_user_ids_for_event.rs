use sqlx::{Pool, Postgres};
use uuid::Uuid;

pub async fn get_registrated_user_ids_for_events(
    event_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<Vec<Uuid>, sqlx::Error> {
    let events = sqlx::query_scalar!(
        r#"
            SELECT user_id
            FROM registrations
            WHERE event_id = $1
              AND status IN ('CONFIRMED', 'WAITLISTED')
            ORDER BY created_at;
        "#,
        event_id,
    )
    .fetch_all(db_pool)
    .await?;

    Ok(events)
}
