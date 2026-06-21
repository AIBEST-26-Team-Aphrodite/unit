use crate::JWTClaims;
use exn::{Result, ResultExt};
use jsonwebtoken::{Algorithm, DecodingKey, EncodingKey, Header, Validation, decode, encode};

#[derive(thiserror::Error, Debug)]
pub enum SignError {
    #[error("failed to encode jwt bc private key is invalid")]
    InvalidPrivateKey,
    #[error("failed build and sign jwt")]
    Sign,
}

pub fn sign_jwt(private_key_pem: &[u8], claims: JWTClaims) -> Result<String, SignError> {
    let header = Header::new(Algorithm::RS256);
    let encoding_key =
        EncodingKey::from_rsa_pem(private_key_pem).or_raise(|| SignError::InvalidPrivateKey)?;

    exn::Ok(encode(&header, &claims, &encoding_key).or_raise(|| SignError::Sign)?)
}

#[derive(thiserror::Error, Debug)]
pub enum VerifyError {
    #[error("failed to decode jwt bc public key is invalid")]
    InvalidPublicKey,
    #[error("failed build and sign jwt")]
    Decode,
}

pub fn verify_jwt(public_key_pem: &[u8], token: &str) -> Result<JWTClaims, VerifyError> {
    let decoding_key =
        DecodingKey::from_rsa_pem(public_key_pem).or_raise(|| VerifyError::InvalidPublicKey)?;

    let mut validation = Validation::new(Algorithm::RS256);
    validation.validate_exp = true;

    let token_data =
        decode::<JWTClaims>(token, &decoding_key, &validation).or_raise(|| VerifyError::Decode)?;

    exn::Ok(token_data.claims)
}
