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

mod post_login;
mod post_refresh;

pub mod post_signup;
use post_signup::post_signup;

pub fn endpoints(_state: &AppState) -> Router<AppState> {
    Router::new()
        .route("/ping", get(get_ping))
        .route("/public_pem", get(get_public_pem))
        .route("/signup", post(post_signup))
        .merge(SwaggerUi::new("/swagger").url("/api-docs/openapi.json", ApiDoc::openapi()))
}
