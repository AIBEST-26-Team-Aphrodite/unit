use serde::{Deserialize, Serialize};
use utoipa::ToSchema;

// #[derive(Serialize, Deserialize, ToSchema)]
// #[schema(as = Post::Events::Req)]
// pub struct Req {}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Post::Events::Res)]
pub struct Res {}
