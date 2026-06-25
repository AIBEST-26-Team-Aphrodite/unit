use crate::AppState;
use axum::{
    Extension, Json,
    extract::{Path, State},
};
use exn::{ResultExt, bail};
use unit_auth::JWTClaims;
use unit_crud::registrations::{
    create_registration::create_registration,
    get_user_event_registration::get_user_event_registration,
};
use unit_crud::{
    events::get_event_with_metrics_by_id::get_event_with_metrics_by_id,
    registrations::create_registration::RegistrationStatus,
};
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;
use unit_notifications::{Notification, send_notification};
use uuid::Uuid;

use unit_schemas::crud::post_events_event_id_registrations::{Res, ResStatus};

#[utoipa::path(
    post,
    path = "/events/{event_id}/registrations",
    responses(
        (status = 200, body = Res),
    ),
    params(
        ("event_id" = Uuid, Path, description = "The unique identifier of the event"),
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Registers a student for an event. The student will be status CONFIRMED if capacity allows, otherwise WAITLISTED.",
    tag = "Registrations", 
)]
#[exn_error(LoggingCTX)]
pub async fn post_events_event_id_registrations(
    Path(event_id): Path<Uuid>,
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    if get_user_event_registration(&event_id, &claims.sub, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?
        .is_some()
    {
        bail!(HttpError::BadRequest(
            "User already has a registration".into()
        ));
    }

    let event = get_event_with_metrics_by_id(&event_id, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;

    let Some(event) = event else {
        bail!(HttpError::BadRequest("No such event exists".into()));
    };

    if event.organizer_id == claims.sub {
        bail!(HttpError::BadRequest(
            "Organizer cant create a registration".into()
        ));
    }

    if event.status == "DRAFT" {
        bail!(HttpError::Forbidden(
            "Cannot register for a draft event".into()
        ));
    }

    let registration_status = create_registration(&event_id, &claims.sub, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("Failed to complete event registration".into()))?;

    let Some(registration_status) = registration_status else {
        bail!(HttpError::BadRequest("No such event".into()));
    };

    match registration_status {
        RegistrationStatus::Confirmed => {
            let notification = Notification::RegistrationConfirmed(format!(
                "You have been automatically confirmed for: {}",
                event.title
            ));

            send_notification(
                &state.kafka_producer,
                &state.env.kafka_notifications_topic,
                claims.sub,
                notification,
            )
            .await
            .or_raise(|| {
                HttpError::Internal("Registration succeeded, but notification failed".into())
            })?;

            log::info!(ctx:serde = logging_ctx; "Sent confirmation notification to user {}", claims.sub);

            Ok(Json(Res {
                status: ResStatus::Confirmed,
            }))
        }
        RegistrationStatus::Waitlisted => Ok(Json(Res {
            status: ResStatus::Waitlisted,
        })),
    }
}
