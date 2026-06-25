use sqlx::{Pool, Postgres};
use uuid::Uuid;

use crate::tables::User;

pub async fn get_user_by_id(
    user_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<Option<User>, sqlx::Error> {
    sqlx::query_as!(
        User,
        r#"
            SELECT * FROM users
                WHERE id = $1
            ;
        "#,
        user_id
    )
    .fetch_optional(db_pool)
    .await
}
