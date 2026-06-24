use argon2::{Argon2, PasswordHasher};
use email_address::EmailAddress;
use exn::{Result, ResultExt};
use sqlx::{Pool, Postgres};
use uuid::Uuid;

#[derive(thiserror::Error, Debug)]
pub enum Error {
    #[error("failed to hash user password with argon2")]
    Hash,
    #[error("failed to insert data in user")]
    Insert,
}

pub async fn create_user(
    email: &EmailAddress,
    name: &str,
    password: &str,
    roles: &[String],
    db_pool: &Pool<Postgres>,
    argon2: &Argon2<'_>,
) -> Result<Uuid, Error> {
    let hashed_password = argon2
        .hash_password(password.as_bytes())
        .or_raise(|| Error::Hash)?
        .to_string();
    let id = Uuid::new_v4();

    sqlx::query!(
        r#"
            INSERT INTO users
                (id, roles, name, email, password)
                VALUES ($1, $2, $3, $4, $5)
            ;
        "#,
        &id,
        roles,
        name,
        email.as_str(),
        hashed_password
    )
    .execute(db_pool)
    .await
    .or_raise(|| Error::Insert)?;

    exn::Ok(id)
}
