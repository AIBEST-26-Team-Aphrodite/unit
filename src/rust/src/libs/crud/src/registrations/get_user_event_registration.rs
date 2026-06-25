use sqlx::{Pool, Postgres};
use uuid::Uuid;

use crate::tables::Registrations;

pub async fn get_user_event_registration(
    event_id: &Uuid,
    user_id: &Uuid,
    db_pool: &Pool<Postgres>,
) -> Result<Option<Registrations>, sqlx::Error> {
    sqlx::query_as!(
        Registrations,
        r#"
            SELECT * 
            FROM registrations 
            WHERE event_id = $1 
              AND user_id = $2 
              AND status != 'CANCELLED' 
            LIMIT 1;
        "#,
        event_id,
        user_id
    )
    .fetch_optional(db_pool)
    .await
}
