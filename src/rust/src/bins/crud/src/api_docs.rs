use utoipa::OpenApi;

use crate::endpoints::delete_registrations_registration_id;
use crate::endpoints::get_events;
use crate::endpoints::get_events_event_id;
use crate::endpoints::get_events_event_id_registrations;
use crate::endpoints::get_events_event_id_waitlist;
use crate::endpoints::get_ping;
use crate::endpoints::get_registrations_me;
use crate::endpoints::get_users_me;
use crate::endpoints::post_events;
use crate::endpoints::post_events_event_id_cancel;
use crate::endpoints::post_events_event_id_publish;
use crate::endpoints::post_events_event_id_registrations;
use crate::endpoints::put_events_event_id;
use crate::endpoints::put_users_me;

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
        post_events_event_id_registrations::post_events_event_id_registrations,
        delete_registrations_registration_id::delete_registrations_registration_id,
        get_registrations_me::get_registrations_me,
        get_events_event_id_registrations::get_events_event_id_registrations,
        get_events_event_id_waitlist::get_events_event_id_waitlist,
        get_users_me::get_users_me,
        put_users_me::put_users_me,
    ),
    tags(),
    security()
)]
pub struct ApiDoc;
