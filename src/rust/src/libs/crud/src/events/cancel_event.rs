use sqlx::{Pool, Postgres};
use uuid::Uuid;

pub async fn cancel_event(
    id: &Uuid,
    organizer_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<(), sqlx::Error> {
    sqlx::query!(
        r#"
            UPDATE events SET status = 'CANCELLED', updated_at = NOW()
            WHERE id = $1 AND organizer_id = $2;
        "#,
        id,
        organizer_id
    )
    .execute(db_pool)
    .await?;

    Ok(())
}
