use crate::KeyPair;
use chrono::Utc;
use exn::{Result, ResultExt};
use openssl::rsa::Rsa;

#[derive(thiserror::Error, Debug)]
pub enum Error {
    #[error("Failed to generate a rsa keypair with openssl")]
    Generate,

    #[error("Failed to generate a rsa keypair private key with openssl")]
    PrivateKey,

    #[error("Failed to generate a rsa keypair public key with openssl")]
    PublicKey,
}

pub fn generate_rsa_key_pair() -> Result<KeyPair, Error> {
    let rsa = Rsa::generate(2048).or_raise(|| Error::Generate)?;

    let private_key = rsa
        .private_key_to_pem()
        .or_raise(|| Error::PrivateKey)?
        .into_boxed_slice();
    let public_key = rsa
        .public_key_to_pem()
        .or_raise(|| Error::PublicKey)?
        .into_boxed_slice();

    let now = Utc::now().naive_utc();

    Ok(KeyPair {
        private_key,
        public_key,
        creation_time: now,
    })
}
