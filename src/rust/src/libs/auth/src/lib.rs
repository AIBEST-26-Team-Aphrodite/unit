use chrono::DateTime;
use chrono::Duration;
use serde::Deserialize;
use serde::Serialize;
use std::str::FromStr;

mod jwt_claims;
use chrono::Utc;
pub use jwt_claims::JWTClaims;

pub mod ec_key_pair_generator;

pub mod jwt;

mod rand_string;
pub use rand_string::rand_string;

pub const JWT_LIFETIME: Duration = Duration::hours(1);
pub const REFRESH_TOKEN_LIFETIME: Duration = Duration::days(365);
pub const KEY_PAIR_LIFETIME: Duration = Duration::hours(512);

pub const MIN_EMAIL_LENGTH: usize = 3;
pub const MAX_EMAIL_LENGTH: usize = 32;

pub const MIN_NAME_LENGTH: usize = 5;
pub const MAX_NAME_LENGTH: usize = 25;

pub const MIN_PASSWORD_LENGTH: usize = 5;
pub const MAX_PASSWORD_LENGTH: usize = 64;

#[derive(Serialize, Deserialize, Debug, PartialEq, Clone)]
#[serde(rename_all = "lowercase")]
pub enum Role {
    Student,
    Organizer,
    Admin,
}

impl Role {
    pub fn as_str(&self) -> &'static str {
        match self {
            Role::Student => "student",
            Role::Organizer => "organizer",
            Role::Admin => "admin",
        }
    }
}

impl FromStr for Role {
    type Err = String;

    fn from_str(s: &str) -> Result<Self, Self::Err> {
        match s.to_lowercase().as_str() {
            "student" => Ok(Role::Student),
            "organizer" => Ok(Role::Organizer),
            "admin" => Ok(Role::Admin),
            _ => Err(format!("Unknown role: {}", s)),
        }
    }
}

#[derive(Debug)]
pub struct KeyPair {
    pub private_key: Box<[u8]>,
    pub public_key: Box<[u8]>,
    pub created_at: DateTime<Utc>,
}
