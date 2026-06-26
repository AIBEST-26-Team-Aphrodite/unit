use crate::KeyPair;
use chrono::Utc;
use exn::{Result, ResultExt};
use openssl::rsa::Rsa;

#[derive(thiserror::Error, Debug)]
pub enum Error {
    #[error("failed to generate EC curve group")]
    Group,
    #[error("failed to generate EC key")]
    Generate,
    #[error("failed to generate EC priv key")]
    Private,
    #[error("failed to generate EC pub key")]
    Public,
}

pub fn generate_rsa_keypair() -> Result<KeyPair, Error> {
    let rsa = Rsa::generate(2048).or_raise(|| Error::Generate)?;

    let private_key = rsa
        .private_key_to_pem()
        .or_raise(|| Error::Private)?
        .into_boxed_slice();
    let public_key = rsa
        .public_key_to_pem()
        .or_raise(|| Error::Public)?
        .into_boxed_slice();

    Ok(KeyPair {
        private_key,
        public_key,
        created_at: Utc::now(),
    })
}
