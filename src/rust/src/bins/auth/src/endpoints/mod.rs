use crate::{AppState, api_docs::ApiDoc};
use axum::{
    Router,
    routing::{get, post},
};
use utoipa::OpenApi;
use utoipa_swagger_ui::SwaggerUi;

pub mod get_ping;
use get_ping::get_ping;

pub mod get_public_pem;
use get_public_pem::get_public_pem;

pub mod post_login;
use post_login::post_login;

pub mod post_refresh;
use post_refresh::post_refresh;

pub mod post_signup;
use post_signup::post_signup;

pub fn endpoints(_state: &AppState) -> Router<AppState> {
    Router::new()
        .route("/ping", get(get_ping))
        .route("/public_pem", get(get_public_pem))
        .route("/signup", post(post_signup))
        .route("/login", post(post_login))
        .route("/refresh", post(post_refresh))
        .merge(SwaggerUi::new("/swagger").url("/api-docs/openapi.json", ApiDoc::openapi()))
}
