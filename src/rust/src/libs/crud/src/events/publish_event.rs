use sqlx::{Pool, Postgres};
use uuid::Uuid;

pub async fn publish_event(
    id: &Uuid,
    organizer_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<Option<()>, sqlx::Error> {
    let result = sqlx::query!(
        r#"
            UPDATE events SET status = 'PUBLISHED', updated_at = NOW()
            WHERE id = $1 AND organizer_id = $2 AND status = 'DRAFT';
        "#,
        id,
        organizer_id
    )
    .execute(db_pool)
    .await?;

    match result.rows_affected() > 0 {
        true => Ok(Some(())),
        false => Ok(None),
    }
}
