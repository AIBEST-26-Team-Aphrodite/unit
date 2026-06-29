use crate::AppState;
use axum::{
    Extension, Json,
    extract::{Path, State},
};
use exn::{ResultExt, bail};
use unit_auth::{JWTClaims, ORGANIZER};
use unit_crud::events::{
    cancel_event::cancel_event, get_event::get_event,
    get_registrated_user_ids_for_event::get_registrated_user_ids_for_events,
};
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;
use unit_notifications::{Notification, send_notification};
use uuid::Uuid;

use unit_schemas::crud::post_events_event_id_cancel::Res;

#[utoipa::path(
    post,
    path = "/events/{event_id}/cancel",
    responses(
        (status = 200, body = Res),
    ),
    params(
        ("event_id" = Uuid, Path, description = "The unique identifier of the event"),
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Cancel an event",
    tag = "Events", 
)]
#[exn_error(LoggingCTX)]
pub async fn post_events_event_id_cancel(
    Path(event_id): Path<Uuid>,
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    let is_organizer = claims.roles.iter().any(|role| role == ORGANIZER);
    if !is_organizer {
        bail!(HttpError::Forbidden(
            "Only organizers can cancel events".into()
        ));
    }

    if cancel_event(&event_id, &claims.sub, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?
        .is_none()
    {
        bail!(HttpError::NotFound(
            "Event not found, unauthorized, or it is already published".into()
        ));
    }

    let user_ids = get_registrated_user_ids_for_events(&event_id, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;

    let Some(event) = get_event(&event_id, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?
    else {
        bail!(HttpError::NotFound("event not found".into()));
    };

    log::info!("sending bulk notifications to: {user_ids:?}");
    for user_id in user_ids {
        let _ = send_notification(
            &state.kafka_producer,
            &state.env.kafka_notifications_topic,
            user_id,
            Notification::EventCancelled(format!("The event {} was cancelled!", event.title)),
        )
        .await;
    }

    log::info!(ctx:serde = logging_ctx; "Successfully canceled event with id: {event_id}");
    Ok(Json(Res {}))
}
