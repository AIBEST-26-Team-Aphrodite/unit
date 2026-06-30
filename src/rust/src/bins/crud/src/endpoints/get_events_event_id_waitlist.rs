use crate::AppState;
use axum::{
    Extension, Json,
    extract::{Path, Query, State},
};
use exn::{ResultExt, bail};
use unit_auth::{JWTClaims, ORGANIZER};
use unit_crud::registrations::get_event_registrations::get_waitlisted_registrations;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use unit_schemas::crud::get_events_event_id_waitlist::{Params, Res, ResRegistration};
use uuid::Uuid;

#[utoipa::path(
    get,
    path = "/events/{event_id}/waitlist",
    responses(
        (status = 200, body = Res, description = "Waitlist registrations successfully sent"),
    ),
    params(
        Params,
        ("event_id" = Uuid, Path, description = "The unique identifier of the event"),
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Get waitlisted registrations",
    tag = "Registrations", 
)]
#[exn_error(LoggingCTX)]
pub async fn get_events_event_id_waitlist(
    Path(event_id): Path<Uuid>,
    State(state): State<AppState>,
    Query(params): Query<Params>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    if !claims.roles.iter().any(|role| role == ORGANIZER) {
        bail!(HttpError::Unauthorized("User is not an organizer!".into()));
    }
    let organizer_id = claims.sub;

    let (limit, offset) = {
        let per_page = params.per_page.unwrap_or(10).clamp(1, 30);
        let page = params.page.unwrap_or(1).max(1);
        (per_page, (page - 1) * per_page)
    };

    let registrations: Vec<_> =
        get_waitlisted_registrations(&event_id, &organizer_id, limit, offset, &state.db_pool)
            .await
            .or_raise(|| HttpError::Internal("db error".into()))?
            .into_iter()
            .map(|e| ResRegistration {
                registration_id: e.registration_id,
                user_id: e.user_id,
                name: e.name,
                email: e.email,
                created_at: e.created_at,
            })
            .collect();

    if registrations.is_empty() {
        bail!(HttpError::NotFound(
            "Event does not exist or user does not own the event!".into()
        ));
    }

    log::info!(ctx:serde = logging_ctx; "sent waitlisted registrations");
    Ok(Json(Res { registrations }))
}
