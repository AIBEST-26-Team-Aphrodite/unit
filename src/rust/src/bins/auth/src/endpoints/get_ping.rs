#[utoipa::path(
    get,
    path = "/ping",
    responses(
        (status = 200, body = String, example = "pong"),
    ),
    tag = "Health"
)]
#[axum::debug_handler]
pub async fn get_ping() -> &'static str {
    "pong"
}
