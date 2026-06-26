use chrono::DateTime;
use chrono::Duration;

mod jwt_claims;
use chrono::Utc;
pub use jwt_claims::JWTClaims;

pub mod rsa_key_pair_generator;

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

pub const ORGANIZER: &str = "organizer";
pub const STUDENT: &str = "student";

#[derive(Debug)]
pub struct KeyPair {
    pub private_key: Box<[u8]>,
    pub public_key: Box<[u8]>,
    pub created_at: DateTime<Utc>,
}
