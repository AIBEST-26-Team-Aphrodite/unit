use axum::{Json, extract::State};
use exn::{ResultExt, bail};
use unit_auth::{JWT_LIFETIME, JWTClaims, jwt::sign_jwt};
use unit_crud::refresh_token::get_refresh_token_data::get_refresh_token_data;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use crate::AppState;

use unit_schemas::auth::post_refresh::{Req, Res};

#[utoipa::path(
    post,
    path = "/refresh",
    request_body = Req,
    responses(),
    tag = "Auth"
)]
#[exn_error(LoggingCTX)]
pub async fn post_refresh(
    State(state): State<AppState>,
    Json(req): Json<Req>,
) -> exn::Result<Json<Res>, HttpError> {
    let token_data = get_refresh_token_data(&req.refresh_token, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;
    let token_data = match token_data {
        Some(e) => e,
        None => bail!(HttpError::BadRequest("invalid refresh token".into())),
    };
    let claims = JWTClaims::new(token_data.user_id, token_data.roles, JWT_LIFETIME);
    let jwt = sign_jwt(&state.ec_key_pair.private_key, claims)
        .or_raise(|| HttpError::Internal("jwt error".into()))?;

    Ok(Json(Res { access_token: jwt }))
}
