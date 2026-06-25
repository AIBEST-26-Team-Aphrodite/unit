use serde::{Deserialize, Serialize};
use utoipa::ToSchema;

// #[derive(Serialize, Deserialize, ToSchema, Debug)]
// #[schema(as = Delete::Registrations::RegistrationId::Req)]
// pub struct Req {}

#[derive(Serialize, Deserialize, ToSchema, Debug)]
#[schema(as = Delete::Registrations::RegistrationId::Res)]
pub struct Res {}
