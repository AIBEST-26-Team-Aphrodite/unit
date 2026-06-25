use crate::AppState;
use axum::{Extension, Json, extract::State};
use exn::ResultExt;
use unit_auth::JWTClaims;
use unit_crud::registrations::get_user_registrations::get_user_registrations;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use unit_schemas::crud::get_registrations_me::{Res, ResRegistration};

#[utoipa::path(
    get,
    path = "/registrations/me",
    responses(
        (status = 200, body = Res, description = "Registrations successfully sent"),
    ),
    params(
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Get your own registrations",
    tag = "Registrations", 
)]
#[exn_error(LoggingCTX)]
pub async fn get_registrations_me(
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    let registrations = get_user_registrations(&claims.sub, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?
        .into_iter()
        .map(|e| ResRegistration {
            id: e.id,
            event_id: e.event_id,
            title: e.title,
            starts_at: e.starts_at,
            status: e.status,
            created_at: e.created_at,
            waitlist_position: e.waitlist_position,
        })
        .collect();

    log::info!(ctx:serde = logging_ctx; "sent confirmed registrations");
    Ok(Json(Res { registrations }))
}
