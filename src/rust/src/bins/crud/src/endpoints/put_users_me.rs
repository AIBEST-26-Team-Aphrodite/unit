use axum::{Extension, Json, extract::State};
use exn::ResultExt;
use unit_auth::JWTClaims;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use crate::AppState;
use unit_schemas::crud::put_users_me::{Req, Res};

use unit_crud::users::update_user_name_by_id::update_user_name_by_id;

#[utoipa::path(
    put,
    path = "/users/me",
    request_body = Req,
    responses(
        (status = 200, body = Res),
    ),
    params(
      ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
    ),
    description = "Update your user data",
    tag = "Users", 
)]
#[exn_error(LoggingCTX)]
pub async fn put_users_me(
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
    Json(req): Json<Req>,
) -> exn::Result<Json<Res>, HttpError> {
    update_user_name_by_id(&req.new_name, &claims.sub, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;

    log::info!(ctx:serde = logging_ctx; "updated user");
    Ok(Json(Res {}))
}
