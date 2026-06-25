use axum::{Json, extract::State};
use exn::{ResultExt, bail};
use unit_auth::{
    JWT_LIFETIME, JWTClaims, MAX_EMAIL_LENGTH, MAX_NAME_LENGTH, MAX_PASSWORD_LENGTH,
    MIN_EMAIL_LENGTH, MIN_NAME_LENGTH, MIN_PASSWORD_LENGTH, REFRESH_TOKEN_LIFETIME, STUDENT,
    jwt::sign_jwt,
};
use unit_crud::{
    refresh_token::create_refresh_token::create_refresh_token,
    users::{create_user::create_user, does_user_exist::does_user_exist},
};
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;
use unit_schemas::auth::post_signup::{Req, Res};

use crate::AppState;

#[utoipa::path(
    post,
    path = "/signup",
    request_body = Req,
    responses(
        (status = 200, body = Res),
    ),
    description = "",
    tag = "Auth",
)]
#[exn_error(LoggingCTX)]
pub async fn post_signup(
    State(state): State<AppState>,
    Json(req): Json<Req>,
) -> exn::Result<Json<Res>, HttpError> {
    if !(MIN_EMAIL_LENGTH..=MAX_EMAIL_LENGTH).contains(&req.email.as_str().len()) {
        bail!(HttpError::BadRequest(format!(
            "Email should be between {MIN_EMAIL_LENGTH} and {MAX_EMAIL_LENGTH}"
        )));
    }
    if !(MIN_NAME_LENGTH..=MAX_NAME_LENGTH).contains(&req.name.len()) {
        bail!(HttpError::BadRequest(format!(
            "Name should be between {MIN_NAME_LENGTH} and {MAX_NAME_LENGTH}"
        )));
    }
    if !(MIN_PASSWORD_LENGTH..=MAX_PASSWORD_LENGTH).contains(&req.password.len()) {
        bail!(HttpError::BadRequest(format!(
            "Password should be between {MIN_PASSWORD_LENGTH} and {MAX_PASSWORD_LENGTH}"
        )));
    }

    if does_user_exist(&req.email, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("".into()))?
    {
        bail!(HttpError::Conflict("Account already exists".to_string()));
    }

    let roles: [String; 1] = [STUDENT.to_owned()];
    let user_id = create_user(
        &req.email,
        &req.name,
        &req.password,
        &roles,
        &state.db_pool,
        &state.argon2,
    )
    .await
    .or_raise(|| HttpError::Internal("db error".into()))?;

    let refresh_token =
        create_refresh_token(&user_id, &roles, REFRESH_TOKEN_LIFETIME, &state.db_pool)
            .await
            .or_raise(|| HttpError::Internal("db error".into()))?;
    let claims = JWTClaims::new(user_id, roles.to_vec(), JWT_LIFETIME);
    let jwt = sign_jwt(&state.ec_key_pair.private_key, claims)
        .or_raise(|| HttpError::Internal("jwt error".into()))?;

    Ok(Json(Res {
        refresh_token,
        access_token: jwt,
    }))
}
