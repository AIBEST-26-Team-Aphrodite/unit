use crate::JWTClaims;
use exn::Result;
use jsonwebtoken::{Algorithm, DecodingKey, EncodingKey, Header, Validation, decode, encode};

#[derive(thiserror::Error, Debug)]
pub enum SignError {
    #[error("failed to encode JWT: private key is invalid: {0}")]
    InvalidPrivateKey(jsonwebtoken::errors::Error),

    #[error("failed to sign JWT: {0}")]
    Sign(jsonwebtoken::errors::Error),
}

pub fn sign_jwt(private_key_pem: &[u8], claims: JWTClaims) -> Result<String, SignError> {
    let header = Header::new(Algorithm::ES256);
    let encoding_key =
        EncodingKey::from_ec_pem(private_key_pem)
        .map_err(SignError::InvalidPrivateKey)?;

    Ok(
        encode(&header, &claims, &encoding_key)
        .map_err(SignError::Sign)?
    )
}

#[derive(thiserror::Error, Debug)]
pub enum VerifyError {
    #[error("failed to decode JWT: public key is invalid: {0}")]
    InvalidPublicKey(jsonwebtoken::errors::Error),

    #[error("failed to decode JWT: {0}")]
    Decode(jsonwebtoken::errors::Error),
}

pub fn verify_jwt(public_key_pem: &[u8], token: &str) -> Result<JWTClaims, VerifyError> {
    let decoding_key =
        DecodingKey::from_ec_pem(public_key_pem)
        .map_err(VerifyError::InvalidPublicKey)?;

    let validation = Validation::new(Algorithm::ES256);
    /* validation.validate_exp = true; || validate_exp is `true` by default, have a look at the field */

    let token_data =
        decode::<JWTClaims>(token, &decoding_key, &validation)
        .map_err(VerifyError::Decode)?;

    Ok(token_data.claims)
}
