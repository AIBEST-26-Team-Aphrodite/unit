use axum::{Extension, Json, extract::State};
use exn::{ResultExt, bail};
use unit_auth::JWTClaims;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use crate::AppState;
use unit_schemas::crud::get_users_me::Res;

use unit_crud::users::get_user_by_id::get_user_by_id;

#[utoipa::path(
    get,
    path = "/users/me",
    responses(
        (status = 200, body = Res),
    ),
    params(
      ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
    ),
    description = "Get your user data",
    tag = "Users", 
)]
#[exn_error(LoggingCTX)]
pub async fn get_users_me(
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    let user = get_user_by_id(&claims.sub, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;

    let Some(user) = user else {
        bail!(HttpError::Forbidden("user does not exist?".into()))
    };

    log::info!(ctx:serde = logging_ctx; "sending user me data");
    Ok(Json(Res {
        id: user.id,
        email: user.email.clone(),
        name: user.name.clone(),
        roles: user.roles.clone(),
    }))
}
