#[axum::debug_handler]
pub async fn get_ping() -> &'static str {
    "pong"
}
