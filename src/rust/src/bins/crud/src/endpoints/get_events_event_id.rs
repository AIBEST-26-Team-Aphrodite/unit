use crate::AppState;
use axum::{
    Extension, Json,
    extract::{Path, State},
};
use exn::{ResultExt, bail};
use unit_auth::{JWTClaims, ORGANIZER};
use unit_crud::events::get_event_with_metrics_by_id::get_event_with_metrics_by_id;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;
use unit_schemas::crud::get_events_event_id::Res;
use uuid::Uuid;

#[utoipa::path(
    get,
    path = "/events/{event_id}",
    responses(
        (status = 200, body = Res),
    ),
    params(
        ("event_id" = Uuid, Path, description = "The unique identifier of the event"),
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Get event details along with registration counts depending on permissions.",
    tag = "Events", 
)]
#[exn_error(LoggingCTX)]
pub async fn get_events_event_id(
    Path(event_id): Path<Uuid>,
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    let event = get_event_with_metrics_by_id(&event_id, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;

    let Some(event) = event else {
        bail!(HttpError::BadRequest("No such event".into()));
    };

    let is_organizer = claims.roles.iter().any(|role| role == ORGANIZER);
    let is_owner = is_organizer && event.organizer_id == claims.sub;

    if event.status == "DRAFT" && !is_owner {
        bail!(HttpError::Forbidden(
            "You do not have permission to view this draft event".into(),
        ));
    }

    let response = Res {
        id: event.id,
        organizer_id: event.organizer_id,
        title: event.title,
        description: event.description,
        starts_at: event.starts_at,
        ends_at: event.ends_at,
        capacity: event.capacity,
        location_or_url: event.location_or_url,
        status: event.status,
        created_at: event.created_at,
        updated_at: event.updated_at,

        confirmed_count: if is_owner {
            event.confirmed_count
        } else {
            None
        },
        waitlist_count: if is_owner { event.waitlist_count } else { None },
    };

    log::info!(ctx:serde = logging_ctx; "sent event with id: {event_id}");
    Ok(Json(response))
}
