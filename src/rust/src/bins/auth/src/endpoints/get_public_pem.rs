use crate::AppState;
use axum::{Extension, extract::State};
use unit_middleware::logging_middleware::LoggingCTX;
use unit_schemas::auth::get_public_pem::Res;

#[utoipa::path(
    get,
    path = "/public_pem",
    responses(
        (status = 200, body = String, example = "<whole public pem>"),
    ),
    tag = "Auth"
)]
pub async fn get_public_pem(
    State(state): State<AppState>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> Res {
    log::debug!(ctx:serde = logging_ctx; "returning the public pem");
    String::from_utf8(state.ec_key_pair.public_key.to_vec())
        .expect("Public key PEM should be valid UTF-8")
}
