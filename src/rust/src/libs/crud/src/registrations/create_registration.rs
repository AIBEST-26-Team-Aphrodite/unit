use sqlx::{Pool, Postgres};
use uuid::Uuid;

pub async fn create_registration(
    event_id: &Uuid,
    user_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<(), sqlx::Error> {
    let mut tx = db_pool.begin().await?;

    let event = sqlx::query!(
        r#"SELECT capacity, status FROM events WHERE id = $1 FOR UPDATE;"#,
        event_id
    )
    .fetch_one(&mut *tx)
    .await?;

    let count_record = sqlx::query!(
        r#"SELECT COUNT(*) as "count!" FROM registrations WHERE event_id = $1 AND status = 'CONFIRMED';"#,
        event_id
    )
    .fetch_one(&mut *tx)
    .await?;

    let dynamic_status = match count_record.count < (event.capacity as i64) {
        true => "CONFIRMED",
        false => "WAITLISTED",
    };

    sqlx::query!(
        r#"
            INSERT INTO registrations (event_id, user_id, status)
            VALUES ($1, $2, $3);
        "#,
        event_id,
        user_id,
        dynamic_status
    )
    .execute(&mut *tx)
    .await?;

    tx.commit().await?;

    Ok(())
}
