use serde::{Deserialize, Serialize};
use utoipa::ToSchema;
use zeroize::{Zeroize, ZeroizeOnDrop};

#[derive(Serialize, Deserialize, ToSchema, Zeroize, ZeroizeOnDrop)]
#[schema(as = Post::Logout::Req)]
pub struct Req {
    pub refresh_token: String,
}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Post::Login::Res)]
pub struct Res {}
