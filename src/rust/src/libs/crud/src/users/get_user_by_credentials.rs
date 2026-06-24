use argon2::{Argon2, PasswordVerifier};
use email_address::EmailAddress;

use sqlx::{Pool, Postgres};

use crate::tables::User;

pub async fn get_user_by_credentials(
    email: &EmailAddress,
    password: &str,
    db_pool: &Pool<Postgres>,
    argon2: &Argon2<'_>,
) -> Result<Option<User>, sqlx::Error> {
    let db_res: Option<User> = sqlx::query_as!(
        User,
        r#"
            SELECT * FROM users
                WHERE email = $1
            ;
        "#,
        email.as_str()
    )
    .fetch_optional(db_pool)
    .await?;

    let user = db_res.and_then(|e| {
        match argon2.verify_password(password.as_bytes(), e.password.as_str()) {
            Ok(_) => Some(e),
            Err(_) => None,
        }
    });

    Ok(user)
}
