use chrono::{DateTime, Utc};
use sqlx::{Pool, Postgres};
use uuid::Uuid;

#[derive(sqlx::FromRow, Debug)]
pub struct TokenData {
    pub user_id: Uuid,
    pub email: String,
    pub roles: Vec<String>,
    pub refresh_token: String,
    pub refresh_token_creation_date: DateTime<Utc>,
    pub user_creation_date: DateTime<Utc>,
}

#[derive(thiserror::Error, Debug)]
pub enum Error {
    #[error("No such refresh token in database")]
    InvalidRefreshToken,

    #[error("failed to select refresh token data from database")]
    DatabaseSelect,
}

pub async fn get_refresh_token_data(
    refresh_token: &String,
    db_pool: &Pool<Postgres>,
) -> Result<Option<TokenData>, sqlx::Error> {
    let db_res: Option<TokenData> = sqlx::query_as!(
        TokenData,
        r#"
            SELECT
                refresh_tokens.refresh_token,
                refresh_tokens.roles,
                refresh_tokens.created_at AS refresh_token_creation_date,
                users.email,
                users.id AS user_id,
                users.created_at AS user_creation_date
            FROM
                refresh_tokens
            INNER JOIN users ON
                refresh_tokens.user_id = users.id
            WHERE 
                refresh_token = $1
                AND refresh_tokens.expires_at > NOW(); 
        "#,
        refresh_token,
    )
    .fetch_optional(db_pool)
    .await?;

    Ok(db_res)
}
