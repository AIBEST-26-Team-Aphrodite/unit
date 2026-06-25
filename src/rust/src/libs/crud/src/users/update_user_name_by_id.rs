use sqlx::{Pool, Postgres};
use uuid::Uuid;

pub async fn update_user_name_by_id(
    new_name: &str,
    user_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<(), sqlx::Error> {
    sqlx::query!(
        r#"
            UPDATE users
            SET name = $1, updated_at = NOW()
            WHERE id = $2;
        "#,
        new_name,
        user_id
    )
    .execute(db_pool)
    .await?;

    Ok(())
}
