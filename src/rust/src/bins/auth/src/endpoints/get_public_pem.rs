use crate::AppState;
use axum::extract::State;

#[utoipa::path(
    get,
    path = "/public_pem",
    responses(
        (status = 200, body = String, example = "<whole public pem>"),
    ),
    tag = "Auth"
)]
pub async fn get_public_pem(State(state): State<AppState>) -> String {
    String::from_utf8(state.rsa_key_pair.public_key.to_vec())
        .expect("Public key PEM should be valid UTF-8")
}
