use utoipa::OpenApi;

use crate::endpoints::get_events;
use crate::endpoints::get_ping;
use crate::endpoints::post_events;

#[derive(OpenApi)]
#[openapi(
    paths(get_ping::get_ping, post_events::post_events, get_events::get_events),
    tags(),
    security()
)]
pub struct ApiDoc;
