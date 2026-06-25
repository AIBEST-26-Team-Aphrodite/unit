use axum::{Json, extract::State};
use exn::ResultExt;
use unit_crud::refresh_token::delete_refresh_token::delete_refresh_token;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use crate::AppState;

use unit_schemas::auth::post_logout::{Req, Res};

#[utoipa::path(
    post,
    path = "/logout",
    request_body = Req,
    responses(
        (status = 200, body = Res),
    ),
    description = "",
    tag = "Auth",
)]
#[exn_error(LoggingCTX)]
pub async fn post_logout(
    State(state): State<AppState>,
    Json(req): Json<Req>,
) -> exn::Result<Json<Res>, HttpError> {
    delete_refresh_token(&req.refresh_token, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;

    exn::Ok(Json(Res {}))
}
