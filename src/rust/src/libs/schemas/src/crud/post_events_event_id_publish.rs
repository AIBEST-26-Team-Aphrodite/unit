use serde::{Deserialize, Serialize};
use utoipa::ToSchema;

// #[derive(Serialize, Deserialize, ToSchema)]
// #[schema(as = Post::Events::EventId::Publish::Req)]
// pub struct Req {}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Post::Events::EventId::Publish::Res)]
pub struct Res {}
