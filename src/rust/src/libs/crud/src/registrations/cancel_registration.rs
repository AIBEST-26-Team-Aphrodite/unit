use sqlx::{Pool, Postgres};
use uuid::Uuid;

pub async fn cancel_registration(
    registration_id: &Uuid,
    user_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<(), sqlx::Error> {
    let mut tx = db_pool.begin().await?;

    let canceled_reg = sqlx::query!(
        r#"
            UPDATE registrations SET status = 'CANCELLED', updated_at = NOW()
            WHERE id = $1 AND user_id = $2
            RETURNING event_id;
        "#,
        registration_id,
        user_id
    )
    .fetch_one(&mut *tx)
    .await?;

    let next_in_line = sqlx::query!(
        r#"
            SELECT id FROM registrations 
            WHERE event_id = $1 AND status = 'WAITLISTED' 
            ORDER BY created_at ASC 
            LIMIT 1 FOR UPDATE;
        "#,
        canceled_reg.event_id
    )
    .fetch_optional(&mut *tx)
    .await?;

    if let Some(promoted_reg) = next_in_line {
        sqlx::query!(
            r#"
                UPDATE registrations SET status = 'CONFIRMED', updated_at = NOW() 
                WHERE id = $1;
            "#,
            promoted_reg.id
        )
        .execute(&mut *tx)
        .await?;
    }

    tx.commit().await?;

    Ok(())
}
