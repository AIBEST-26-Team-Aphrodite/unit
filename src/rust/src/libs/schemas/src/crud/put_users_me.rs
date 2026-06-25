use serde::{Deserialize, Serialize};
use utoipa::ToSchema;

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Put::Users::Me::Req)]
pub struct Req {
    pub new_name: String,
}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Put::Users::Me::Res)]
pub struct Res {}
