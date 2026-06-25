use crate::AppState;
use axum::{
    Router,
    middleware::from_fn_with_state,
    routing::{get, post, put},
};
use unit_middleware::jwt_headers_middleware::jwt_headers_middleware;

pub mod get_ping;

pub mod post_events;
use post_events::post_events;

pub mod get_events;
use get_events::get_events;

pub mod get_events_event_id;
use get_events_event_id::get_events_event_id;

pub mod put_events_event_id;
use put_events_event_id::put_events_event_id;

pub fn endpoints(state: &AppState) -> Router<AppState> {
    Router::new()
        .route("/events", post(post_events))
        .route("/events", get(get_events))
        .route("/events/{event_id}", get(get_events_event_id))
        .route("/events/{event_id}", put(put_events_event_id))
        .layer(from_fn_with_state(state.clone(), jwt_headers_middleware))
}
