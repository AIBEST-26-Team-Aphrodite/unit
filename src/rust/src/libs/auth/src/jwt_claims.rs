use chrono::{Duration, Utc};
use serde::{Deserialize, Serialize};
use uuid::Uuid;

#[derive(Debug, Serialize, Deserialize, Clone)]
pub struct JWTClaims {
    pub sub: Uuid,          // User ID
    pub iat: i64,           // when its created (unix timestamp)
    pub exp: i64,           // Expiration time (Unix timestamp)
    pub roles: Vec<String>, // User role
}
impl JWTClaims {
    pub fn new(user_id: Uuid, roles: Vec<String>, jwt_lifetime: Duration) -> Self {
        let now = Utc::now().naive_utc();
        Self {
            sub: user_id,
            iat: now.and_utc().timestamp(),
            exp: (now + jwt_lifetime).and_utc().timestamp(),
            roles,
        }
    }
}
