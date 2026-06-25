use serde::{Deserialize, Serialize};
use utoipa::ToSchema;
use uuid::Uuid;
use zeroize::{Zeroize, ZeroizeOnDrop};

// #[derive(Serialize, Deserialize, ToSchema)]
// #[schema(as = Get::Users::Me::Req)]
// pub struct Req {}

#[derive(Serialize, Deserialize, ToSchema, Zeroize, ZeroizeOnDrop)]
#[schema(as = Get::Users::Me::Res)]
pub struct Res {
    #[zeroize(skip)]
    pub id: Uuid,
    pub email: String,
    pub name: String,
    pub roles: Vec<String>,
}
