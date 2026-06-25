use serde::{Deserialize, Serialize};
use utoipa::ToSchema;

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Post::Events::EventId::Registrations::Req)]
pub struct Req {}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Post::Events::EventId::Registrations::Res)]
pub struct Res {
    pub status: ResStatus,
}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Post::Events::EventId::Registrations::Res::ResStatus)]
pub enum ResStatus {
    Confirmed,
    Waitlisted,
}
