use email_address::EmailAddress;
use serde::{Deserialize, Serialize};
use utoipa::ToSchema;
use zeroize::{Zeroize, ZeroizeOnDrop};

#[derive(Serialize, Deserialize, ToSchema, Zeroize, ZeroizeOnDrop)]
#[schema(as = Post::Signup::Req)]
pub struct Req {
    #[schema(value_type = String, format = Email)]
    #[zeroize(skip)]
    pub email: EmailAddress,
    pub name: String,
    pub password: String,
}

#[derive(Serialize, Deserialize, ToSchema, Zeroize, ZeroizeOnDrop)]
#[schema(as = Post::Signup::Res)]
pub struct Res {
    pub refresh_token: String,
    pub access_token: String,
}
