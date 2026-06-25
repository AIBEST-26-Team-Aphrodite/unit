use crate::AppState;
use axum::{
    Extension, Json,
    extract::{Path, State},
};
use exn::{ResultExt, bail};
use unit_auth::{JWTClaims, ORGANIZER};
use unit_crud::events::update_event_draft::{UpdateEventDriftInput, update_event_draft};
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;
use uuid::Uuid;

use unit_schemas::crud::put_events_event_id::{Req, Res};

#[utoipa::path(
    put,
    path = "/events/{event_id}",
    request_body = Req,
    responses(
        (status = 200, description = "Event updated successfully"),
        (status = 403, description = "Forbidden: User is not an organizer"),
        (status = 404, description = "Event not found, not owned by you, or no longer in DRAFT status"),
    ),
    params(
        ("event_id" = Uuid, Path, description = "The unique identifier of the event to update"),
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Update an event draft. Only allowed if the caller is the organizer and the event is still a DRAFT.",
    tag = "Events", 
)]
#[exn_error(LoggingCTX)]
pub async fn put_events_event_id(
    Path(event_id): Path<Uuid>,
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
    Json(req): Json<Req>,
) -> exn::Result<Json<Res>, HttpError> {
    let is_organizer = claims.roles.iter().any(|role| role == ORGANIZER);
    if !is_organizer {
        bail!(HttpError::Forbidden(
            "Only verified organizers can update event drafts.".into(),
        ));
    }

    let input = UpdateEventDriftInput {
        id: &event_id,
        organizer_id: &claims.sub,
        title: &req.title,
        description: &req.description,
        starts_at: &req.starts_at,
        ends_at: &req.ends_at,
        capacity: req.capacity,
        location_or_url: req.location_or_url.as_deref(),
    };

    if update_event_draft(input, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?
        .is_none()
    {
        bail!(HttpError::BadRequest("No such event".into(),));
    };

    log::info!(ctx:serde = logging_ctx; "put patched events with id: {event_id}");
    Ok(Json(Res {}))
}
