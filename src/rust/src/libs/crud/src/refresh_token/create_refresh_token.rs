use chrono::{Duration, Utc};
use sqlx::{Pool, Postgres};
use unit_auth::rand_string;
use uuid::Uuid; // Or use the `time` crate depending on your setup

pub async fn create_refresh_token(
    account_id: &Uuid,
    roles: &[String],
    expiration_duration: Duration,
    db_pool: &Pool<Postgres>,
) -> Result<String, sqlx::Error> {
    let token = rand_string(255);

    let expires_at = Utc::now() + expiration_duration;
    sqlx::query!(
        r#"
        INSERT INTO refresh_tokens
            (id, roles, refresh_token, user_id, expires_at)
            VALUES ($1, $2, $3, $4, $5)
        ;
        "#,
        Uuid::new_v4(),
        roles,
        &token,
        account_id,
        expires_at // Pass it here
    )
    .execute(db_pool)
    .await?;

    log::debug!(
        "created refresh token for: {} with role: {:?}",
        account_id,
        roles
    );

    Ok(token)
}
