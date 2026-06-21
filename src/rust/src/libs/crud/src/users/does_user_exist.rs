use email_address::EmailAddress;
use sqlx::{Pool, Postgres};

pub async fn does_user_exist(
    email: &EmailAddress,
    db_pool: &Pool<Postgres>,
) -> Result<bool, sqlx::Error> {
    let account_count = sqlx::query_scalar!(
        r#"
            SELECT COUNT(*) AS count
                FROM users
                WHERE email = $1
            ;
        "#,
        email.as_str()
    )
    .fetch_one(db_pool)
    .await?
    .unwrap_or(0);

    Ok(account_count > 0)
}
