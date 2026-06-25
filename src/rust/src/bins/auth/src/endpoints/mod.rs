use crate::AppState;
use axum::{
    Router,
    routing::{get, post},
};

pub mod get_ping;

pub mod get_public_pem;
use get_public_pem::get_public_pem;

pub mod post_login;
use post_login::post_login;

pub mod post_logout;
use post_logout::post_logout;

pub mod post_refresh;
use post_refresh::post_refresh;

pub mod post_signup;
use post_signup::post_signup;

pub fn endpoints(_state: &AppState) -> Router<AppState> {
    Router::new()
        .route("/public_pem", get(get_public_pem))
        .route("/signup", post(post_signup))
        .route("/login", post(post_login))
        .route("/refresh", post(post_refresh))
        .route("/logout", post(post_logout))
}
