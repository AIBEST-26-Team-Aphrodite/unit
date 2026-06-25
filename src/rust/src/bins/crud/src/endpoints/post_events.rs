use axum::{Extension, Json, extract::State};
use exn::{ResultExt, bail};
use unit_auth::{JWTClaims, ORGANIZER};
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use crate::AppState;
use unit_schemas::crud::post_events::{Req, Res};

use unit_crud::events::create_event::{CreateEventInput, create_event};

#[utoipa::path(
    post,
    path = "/events",
    request_body = Req,
    responses(
        (status = 200, body = Res),
    ),
    params(
      ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
      ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Create a new event draft",
    tag = "Events", 
)]
#[exn_error(LoggingCTX)]
pub async fn post_events(
    State(state): State<AppState>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
    Json(req): Json<Req>,
) -> exn::Result<Json<Res>, HttpError> {
    if !claims.roles.iter().any(|role| role == ORGANIZER) {
        bail!(HttpError::Unauthorized("User is not an organizer!".into()));
    }

    let input = CreateEventInput {
        organizer_id: &claims.sub,
        title: &req.title,
        description: &req.description,
        starts_at: &req.starts_at,
        end_at: &req.end_at,
        capacity: req.capacity,
        location_or_url: req.location_or_url.as_deref(),
    };

    let event_id = create_event(input, &state.db_pool)
        .await
        .or_raise(|| HttpError::Internal("db error".into()))?;

    log::info!(ctx:serde = logging_ctx; "Creating a event");
    Ok(Json(Res { event_id }))
}
