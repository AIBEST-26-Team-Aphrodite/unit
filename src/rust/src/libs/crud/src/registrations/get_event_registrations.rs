use chrono::{DateTime, Utc};
use sqlx::{Pool, Postgres};
use uuid::Uuid;

#[derive(Debug, serde::Serialize, sqlx::FromRow)]
pub struct RegistrationDetail {
    pub registration_id: Uuid,
    pub user_id: Uuid,
    pub name: String,
    pub email: String,
    pub created_at: DateTime<Utc>,
}

pub async fn get_confirmed_registrations(
    event_id: &Uuid,
    organizer_id: &Uuid,
    limit: i64,
    offset: i64,
    db_pool: &Pool<Postgres>,
) -> Result<Vec<RegistrationDetail>, sqlx::Error> {
    let list = sqlx::query_as!(
        RegistrationDetail,
        r#"
            SELECT r.id AS registration_id, u.id AS user_id, u.name, u.email, r.created_at
            FROM registrations r
            JOIN users u ON r.user_id = u.id
            JOIN events e ON r.event_id = e.id
            WHERE r.event_id = $1 AND e.organizer_id = $2 AND r.status = 'CONFIRMED'
            ORDER BY r.created_at ASC
            LIMIT $3 OFFSET $4;
        "#,
        event_id,
        organizer_id,
        limit,
        offset
    )
    .fetch_all(db_pool)
    .await?;

    Ok(list)
}

pub async fn get_waitlisted_registrations(
    event_id: &Uuid,
    organizer_id: &Uuid,
    limit: i64,
    offset: i64,
    db_pool: &Pool<Postgres>,
) -> Result<Vec<RegistrationDetail>, sqlx::Error> {
    let list = sqlx::query_as!(
        RegistrationDetail,
        r#"
            SELECT r.id AS registration_id, u.id AS user_id, u.name, u.email, r.created_at
            FROM registrations r
            JOIN users u ON r.user_id = u.id
            JOIN events e ON r.event_id = e.id
            WHERE r.event_id = $1 AND e.organizer_id = $2 AND r.status = 'WAITLISTED'
            ORDER BY r.created_at ASC
            LIMIT $3 OFFSET $4;
        "#,
        event_id,
        organizer_id,
        limit,
        offset
    )
    .fetch_all(db_pool)
    .await?;

    Ok(list)
}
