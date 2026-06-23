use crate::{AppState, api_docs::ApiDoc};
use axum::{Router, routing::get};
use utoipa::OpenApi;
use utoipa_swagger_ui::SwaggerUi;

pub mod get_ping;
use get_ping::get_ping;

// pub mod ws;
// use ws::ws_handler;

pub fn endpoints(_state: &AppState) -> Router<AppState> {
    Router::new()
        .route("/ping", get(get_ping))
        // .route("/", any(ws_handler))
        .merge(SwaggerUi::new("/swagger").url("/api-docs/openapi.json", ApiDoc::openapi()))
}
