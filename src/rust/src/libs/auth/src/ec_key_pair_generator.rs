use crate::KeyPair;
use chrono::Utc;
use exn::Result;
use openssl::ec::{EcGroup, EcKey};
use openssl::nid::Nid;
use openssl::pkey::PKey;

#[derive(thiserror::Error, Debug)]
pub enum GenerateECError {
    #[error("failed to generate EC keypair: {0}")]
    Generate(#[from] openssl::error::ErrorStack),
}

pub fn generate_ec_keypair() -> Result<KeyPair, GenerateECError> {
    let group =
        EcGroup::from_curve_name(Nid::X9_62_PRIME256V1).map_err(GenerateECError::Generate)?;
    let key = EcKey::generate(&group).map_err(GenerateECError::Generate)?;

    let pkey = PKey::from_ec_key(key).map_err(GenerateECError::Generate)?;

    let private_key = pkey
        .private_key_to_pem_pkcs8()
        .map_err(GenerateECError::Generate)?
        .into_boxed_slice();
    let public_key = pkey
        .public_key_to_pem()
        .map_err(GenerateECError::Generate)?
        .into_boxed_slice();

    Ok(KeyPair {
        private_key,
        public_key,
        created_at: Utc::now(),
    })
}
