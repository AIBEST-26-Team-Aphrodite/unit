use crate::AppState;
use axum::{
    Extension, Json,
    extract::{Query, State},
};
use exn::ResultExt;
use unit_auth::JWTClaims;
use unit_crud::registrations::get_user_registrations::get_user_registrations;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use unit_schemas::crud::get_registrations_me::{Params, Res, ResRegistration};

#[utoipa::path(
    get,
    path = "/registrations/me",
    responses(
        (status = 200, body = Res, description = "Registrations successfully sent"),
    ),
    params(
        Params,
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Get your own registrations",
    tag = "Registrations", 
)]
#[exn_error(LoggingCTX)]
pub async fn get_registrations_me(
    State(state): State<AppState>,
    Query(params): Query<Params>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    let (limit, offset) = {
        let per_page = params.per_page.unwrap_or(10).clamp(1, 30);
        let page = params.page.unwrap_or(1).max(1);
        (per_page, (page - 1) * per_page)
    };

    let registrations = get_user_registrations(&claims.sub, limit, offset, &state.db_pool)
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
