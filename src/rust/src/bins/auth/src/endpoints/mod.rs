use axum::{Router, routing::get};

pub mod get_ping;
use get_ping::get_ping;

mod get_public_pem;
mod post_login;
mod post_refresh;
mod post_signup;

use crate::AppState;

pub fn endpoints(_state: &AppState) -> Router<AppState> {
    Router::new().route("/health", get(get_ping))
}
