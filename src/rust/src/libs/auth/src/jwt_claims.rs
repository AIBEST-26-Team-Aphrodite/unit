use serde::{Deserialize, Serialize};
use uuid::Uuid;

#[derive(Debug, Serialize, Deserialize)]
pub struct JWTClaims {
    pub sub: Uuid,          // User ID
    pub iat: i64,           // when its created (unix timestamp)
    pub exp: i64,           // Expiration time (Unix timestamp)
    pub roles: Vec<String>, // User role
}
