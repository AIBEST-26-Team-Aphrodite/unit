use crate::AppState;
use axum::{Router, routing::any};

pub mod get_ping;

pub mod ws;
use ws::ws_handler;

pub fn endpoints(_state: &AppState) -> Router<AppState> {
    Router::new().route("/ws", any(ws_handler))
}
