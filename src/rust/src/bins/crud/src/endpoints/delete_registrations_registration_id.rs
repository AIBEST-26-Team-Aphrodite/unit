use crate::AppState;
use axum::{
    Extension, Json,
    extract::{Path, State},
};
use exn::{ResultExt, bail};
use unit_auth::JWTClaims;
use unit_crud::registrations::cancel_registration::cancel_registration;
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;
use unit_notifications::{Notification, send_notification};
use uuid::Uuid;

use unit_schemas::crud::delete_registrations_registration_id::Res;

#[utoipa::path(
    delete,
    path = "/registrations/{registration_id}",
    responses(
        (status = 204, description = "Registration successfully cancelled"),
        (status = 400, description = "Registration not found or unauthorized"),
    ),
    params(
        ("registration_id" = Uuid, Path, description = "The unique identifier of the registration to cancel"),
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Allows a student to cancel their own registration. Automatically promotes the next waitlisted user.",
    tag = "Registrations", 
)]
#[exn_error(LoggingCTX)]
pub async fn delete_registrations_registration_id(
    Path(registration_id): Path<Uuid>,
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    let cancellation_result = cancel_registration(&registration_id, &claims.sub, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;

    let Some(promoted_user_id) = cancellation_result else {
        bail!(HttpError::BadRequest(
            "Registration not found or you do not have permission to cancel it".into()
        ));
    };

    let Some(promoted_user_id) = promoted_user_id else {
        log::info!(ctx:serde = logging_ctx; "Cancelled registration {}. No waitlisted users to promote.", registration_id);
        return Ok(Json(Res {}));
    };

    let notification = Notification::RegistrationConfirmed(
        "You have been promoted from the waitlist and your registration is now CONFIRMED!".into(),
    );

    send_notification(
        &state.kafka_producer,
        &state.env.kafka_notifications_topic,
        promoted_user_id,
        notification,
    )
    .await
    .or_raise(|| HttpError::Internal("Cancellation complete, notification err".into()))?;

    log::info!(ctx:serde = logging_ctx; "Cancelled registration {}. Promoted and notified user {}.", registration_id, promoted_user_id);
    Ok(Json(Res {}))
}
