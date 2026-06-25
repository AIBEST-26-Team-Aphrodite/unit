use sqlx::{Pool, Postgres};
use uuid::Uuid;

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum RegistrationStatus {
    Confirmed,
    Waitlisted,
}

pub async fn create_registration(
    event_id: &Uuid,
    user_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<Option<RegistrationStatus>, sqlx::Error> {
    let mut tx = db_pool.begin().await?;

    let event = sqlx::query!(
        r#"SELECT capacity, status FROM events WHERE id = $1 FOR UPDATE;"#,
        event_id
    )
    .fetch_optional(&mut *tx)
    .await?;

    let Some(event) = event else {
        return Ok(None);
    };

    let count_record = sqlx::query!(
        r#"SELECT COUNT(*) as "count!" FROM registrations WHERE event_id = $1 AND status = 'CONFIRMED';"#,
        event_id
    )
    .fetch_optional(&mut *tx)
    .await?;

    let Some(count_record) = count_record else {
        return Ok(None);
    };

    let (dynamic_status, status_enum) = match count_record.count < (event.capacity as i64) {
        true => ("CONFIRMED", RegistrationStatus::Confirmed),
        false => ("WAITLISTED", RegistrationStatus::Waitlisted),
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

    Ok(Some(status_enum))
}
