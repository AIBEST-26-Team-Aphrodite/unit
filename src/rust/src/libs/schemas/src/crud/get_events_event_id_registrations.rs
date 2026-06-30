use chrono::{DateTime, Utc};
use serde::{Deserialize, Serialize};
use utoipa::{IntoParams, ToSchema};
use uuid::Uuid;

// #[derive(Serialize, Deserialize, ToSchema)]
// #[schema(as = Get::Events::EventId::Registrations::Req)]
// pub struct Req {}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Get::Events::EventId::Registrations::Res)]
pub struct Res {
    pub registrations: Vec<ResRegistration>,
}

#[derive(Serialize, Deserialize, ToSchema)]
#[schema(as = Get::Events::EventId::Registrations::Res::Registration)]
pub struct ResRegistration {
    pub registration_id: Uuid,
    pub user_id: Uuid,
    pub name: String,
    pub email: String,
    pub created_at: DateTime<Utc>,
}

#[derive(Serialize, Deserialize, ToSchema, Debug, IntoParams)]
#[schema(as = Get::Events::EventId::Registrations::Params)]
#[into_params(parameter_in = Query)]
pub struct Params {
    pub page: Option<i64>,
    pub per_page: Option<i64>,
}
