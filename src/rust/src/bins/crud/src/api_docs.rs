use utoipa::OpenApi;

use crate::endpoints::get_events;
use crate::endpoints::get_events_event_id;
use crate::endpoints::get_ping;
use crate::endpoints::post_events;
use crate::endpoints::post_events_event_id_cancel;
use crate::endpoints::post_events_event_id_publish;
use crate::endpoints::put_events_event_id;

#[derive(OpenApi)]
#[openapi(
    paths(
        get_ping::get_ping,
        post_events::post_events,
        get_events::get_events,
        get_events_event_id::get_events_event_id,
        put_events_event_id::put_events_event_id,
        post_events_event_id_publish::post_events_event_id_publish,
        post_events_event_id_cancel::post_events_event_id_cancel,
    ),
    tags(),
    security()
)]
pub struct ApiDoc;
