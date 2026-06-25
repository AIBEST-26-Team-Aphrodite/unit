use sqlx::{Pool, Postgres};
use uuid::Uuid;

/// the first Option represents if at all a row of registrations has been updated
/// the second Option represents if a new user has been confirmed and what is their id
pub async fn cancel_registration(
    registration_id: &Uuid,
    user_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<Option<Option<Uuid>>, sqlx::Error> {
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
    .fetch_optional(&mut *tx)
    .await?;

    let Some(canceled_reg) = canceled_reg else {
        return Ok(None);
    };

    let next_in_line = sqlx::query!(
        r#"
            SELECT id, user_id FROM registrations 
            WHERE event_id = $1 AND status = 'WAITLISTED' 
            ORDER BY created_at ASC 
            LIMIT 1 FOR UPDATE;
        "#,
        canceled_reg.event_id
    )
    .fetch_optional(&mut *tx)
    .await?;

    let promoted_user_id = match next_in_line {
        Some(promoted_reg) => {
            sqlx::query!(
                r#"
                UPDATE registrations SET status = 'CONFIRMED', updated_at = NOW() 
                WHERE id = $1;
            "#,
                promoted_reg.id
            )
            .execute(&mut *tx)
            .await?;

            Some(promoted_reg.user_id)
        }
        None => None,
    };

    tx.commit().await?;

    Ok(Some(promoted_user_id))
}
