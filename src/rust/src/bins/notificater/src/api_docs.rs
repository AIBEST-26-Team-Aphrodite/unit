use utoipa::OpenApi;

use crate::endpoints::get_ping;
use crate::endpoints::ws;

#[derive(OpenApi)]
#[openapi(paths(get_ping::get_ping, ws::ws_handler), tags(), security())]
pub struct ApiDoc;
