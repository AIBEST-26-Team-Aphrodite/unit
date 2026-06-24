use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use uuid::Uuid;
use zeroize::{Zeroize, ZeroizeOnDrop};

#[derive(Debug, Serialize, Deserialize, sqlx::FromRow, Zeroize, ZeroizeOnDrop)]
pub struct User {
    #[zeroize(skip)]
    pub id: Uuid,
    pub email: String,
    pub name: String,
    pub password: String,
    pub roles: Vec<String>,
    #[zeroize(skip)]
    pub created_at: DateTime<Utc>,
    #[zeroize(skip)]
    pub updated_at: DateTime<Utc>,
}
