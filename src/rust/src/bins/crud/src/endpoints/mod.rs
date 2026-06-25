use crate::AppState;
use axum::{
    Router,
    middleware::from_fn_with_state,
    // routing::{get, post},
};
use unit_middleware::jwt_headers_middleware::jwt_headers_middleware;

pub mod get_ping;

pub mod post_events;

pub fn endpoints(state: &AppState) -> Router<AppState> {
    Router::new().layer(from_fn_with_state(state.clone(), jwt_headers_middleware))
    // .route("/public_pem", get(get_public_pem))
}
