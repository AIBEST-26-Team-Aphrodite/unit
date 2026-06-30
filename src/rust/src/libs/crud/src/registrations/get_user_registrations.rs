use chrono::{DateTime, Utc};
use sqlx::{Pool, Postgres};
use uuid::Uuid;

#[derive(Debug, serde::Serialize, sqlx::FromRow)]
pub struct UserRegistration {
    pub id: Uuid,
    pub event_id: Uuid,
    pub title: String,
    pub starts_at: DateTime<Utc>,
    pub status: String,
    pub created_at: DateTime<Utc>,
    pub waitlist_position: Option<i64>,
}

pub async fn get_user_registrations(
    user_id: &Uuid,
    limit: i64,
    offset: i64,
    db_pool: &Pool<Postgres>,
) -> Result<Vec<UserRegistration>, sqlx::Error> {
    let registrations = sqlx::query_as!(
        UserRegistration,
        r#"
            WITH WaitlistPositions AS (
                SELECT 
                    id, 
                    ROW_NUMBER() OVER (PARTITION BY event_id ORDER BY created_at ASC) as position
                FROM registrations
                WHERE status = 'WAITLISTED'
            )
            SELECT 
                r.id as "id!", 
                r.event_id as "event_id!", 
                e.title as "title!", 
                e.starts_at as "starts_at!", 
                r.status as "status!", 
                r.created_at as "created_at!",
                wp.position::BIGINT as "waitlist_position"
            FROM registrations r
            JOIN events e ON r.event_id = e.id
            LEFT JOIN WaitlistPositions wp ON r.id = wp.id
            WHERE r.user_id = $1
            ORDER BY r.created_at DESC
            LIMIT $2 OFFSET $3;
        "#,
        user_id,
        limit,
        offset,
    )
    .fetch_all(db_pool)
    .await?;

    Ok(registrations)
}
