use chrono::Duration;
use chrono::NaiveDateTime;

mod jwt_claims;
pub use jwt_claims::JWTClaims;

pub mod generate_rsa_key_pair;

pub mod jwt;

pub const JWT_LIFETIME: Duration = Duration::hours(1);
pub const KEY_PAIR_LIFETIME: Duration = Duration::hours(512);

pub const MIN_USERNAME_LENGHT: usize = 5;
pub const MAX_USERNAME_LENGHT: usize = 20;

pub const MIN_PASSWORD_LENGHT: usize = 5;
pub const MAX_PASSWORD_LENGHT: usize = 64;

#[derive(Debug)]
pub struct KeyPair {
    pub private_key: Box<[u8]>,
    pub public_key: Box<[u8]>,
    pub creation_time: NaiveDateTime,
}
