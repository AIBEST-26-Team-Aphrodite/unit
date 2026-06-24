use axum::{
    Extension,
    extract::{
        State, WebSocketUpgrade,
        ws::{Message, WebSocket},
    },
    response::Response,
};
use redis::AsyncCommands;
use tokio::sync::mpsc::{self, Receiver};
use unit_auth::JWTClaims;
use unit_middleware::logging_middleware::LoggingCTX;

use crate::AppState;

#[utoipa::path(
    post,
    path = "/",
    description = "This endpoint is a WS, it sends notifications aimed at the user",
    params(
      ("sub" = String, Header, description = "the user_id"),
    ),
    tag = "Notifications"
)]
pub async fn ws_handler(
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
    ws: WebSocketUpgrade,
) -> Response {
    let (tx, rx) = mpsc::channel(256);

    let redis_key = format!("offline_notifications:{}", claims.sub);
    let mut redis_conn = state.redis_pool.clone();

    let cached_msgs: Result<Vec<String>, redis::RedisError> =
        redis_conn.lrange(&redis_key, 0, -1).await;
    let cached_msgs = match cached_msgs {
        Ok(e) => e,
        Err(err) => {
            log::error!(ctx:serde = logging_ctx; "failed to query redis for cached notifications: {err}");
            vec![]
        }
    };

    let res: Result<(), _> = redis_conn.del(&redis_key).await;
    if let Err(err) = res {
        log::error!(ctx:serde = logging_ctx; "failed to delete cached notifications from redis: {err}");
    }

    state.connection_store.connect(claims.sub, tx);

    ws.on_upgrade(|socket| handle_socket(socket, rx, cached_msgs, logging_ctx))
}

async fn handle_socket(
    mut socket: WebSocket,
    mut rx: Receiver<String>,
    init_msgs: Vec<String>,
    logging_ctx: LoggingCTX,
) {
    for msg in init_msgs {
        if socket.send(Message::Text(msg.into())).await.is_err() {
            log::error!(ctx:serde = logging_ctx; "failed to fully send the initial notifications to the user, they will be lost forever :(");
            break;
        }
    }

    while let Some(msg) = rx.recv().await {
        if socket.send(Message::Text(msg.into())).await.is_err() {
            break;
        }
    }
}
