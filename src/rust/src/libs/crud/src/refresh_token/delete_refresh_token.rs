use sqlx::{Pool, Postgres};

pub async fn delete_refresh_token(
    refresh_token: &String,
    db_pool: &Pool<Postgres>,
) -> Result<(), sqlx::Error> {
    sqlx::query!(
        r#"
            DELETE FROM refresh_tokens WHERE refresh_token = $1;
        "#,
        refresh_token,
    )
    .execute(db_pool)
    .await?;

    Ok(())
}
