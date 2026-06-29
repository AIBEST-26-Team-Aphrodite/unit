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
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use crate::AppState;

#[utoipa::path(
    post,
    path = "/ws",
    description = "This endpoint is a WS, it sends notifications aimed at the user",
    params(
      ("X-Gateway-sub" = String, Header, description = "the user_id"),
    ),
    tag = "Notifications"
)]
#[exn_error(LoggingCTX)]
pub async fn ws_handler(
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
    ws: WebSocketUpgrade,
) -> exn::Result<Response, HttpError> {
    if state.connection_store.is_connected(&claims.sub) {
        exn::bail!(HttpError::BadRequest("user is already connected!".into()));
    }

    let (tx, rx) = mpsc::channel(256);

    let redis_key = format!("offline_notifications:{}", claims.sub);
    let mut redis_conn = state.redis_pool.clone();

    let cached_msgs: std::result::Result<Vec<String>, redis::RedisError> =
        redis_conn.lrange(&redis_key, 0, -1).await;

    let cached_msgs = match cached_msgs {
        Ok(e) => e,
        Err(err) => {
            log::error!(ctx:serde = logging_ctx; "failed to query redis for cached notifications: {err}");
            vec![]
        }
    };

    let res: std::result::Result<(), _> = redis_conn.del(&redis_key).await;
    if let Err(err) = res {
        log::error!(ctx:serde = logging_ctx; "failed to delete cached notifications from redis: {err}");
    }

    state.connection_store.connect(claims.sub, tx);

    Ok(ws.on_upgrade(move |socket| async move {
        handle_socket(socket, rx, cached_msgs, logging_ctx).await;
        state.connection_store.disconnect(&claims.sub);
    }))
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
