use crate::AppState;
use axum::{
    Extension, Json,
    extract::{Path, State},
};
use exn::{ResultExt, bail};
use unit_auth::{JWTClaims, ORGANIZER};
use unit_crud::events::publish_event::publish_event;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;
use uuid::Uuid;

use unit_schemas::crud::post_events_event_id_publish::Res;

#[utoipa::path(
    post,
    path = "/events/{event_id}/publish",
    responses(
        (status = 200, body = Res),
    ),
    params(
        ("event_id" = Uuid, Path, description = "The unique identifier of the event"),
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Publish an event for the public world",
    tag = "Events", 
)]
#[exn_error(LoggingCTX)]
pub async fn post_events_event_id_publish(
    Path(event_id): Path<Uuid>,
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    let is_organizer = claims.roles.iter().any(|role| role == ORGANIZER);
    if !is_organizer {
        bail!(HttpError::Forbidden(
            "Only organizers can publish events".into()
        ));
    }

    let is_updated = publish_event(&event_id, &claims.sub, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;

    if is_updated.is_none() {
        bail!(HttpError::NotFound(
            "Event not found, unauthorized, or it is already published".into()
        ));
    }

    log::info!(ctx:serde = logging_ctx; "Successfully published event with id: {event_id}");

    Ok(Json(Res {}))
}
