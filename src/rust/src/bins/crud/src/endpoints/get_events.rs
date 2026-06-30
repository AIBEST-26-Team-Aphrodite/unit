use crate::AppState;
use axum::{
    Extension, Json,
    extract::{Query, State},
};
use exn::ResultExt;
use unit_auth::{JWTClaims, ORGANIZER};
use unit_crud::events::{
    get_events_for_organizer::get_events_for_organizer, get_published_events::get_published_events,
};
use unit_http_error::HttpError;
use unit_macros::exn_error;
use unit_middleware::logging_middleware::LoggingCTX;

use unit_schemas::crud::get_events::{Params, Res, ResEvent};

#[utoipa::path(
    get,
    path = "/events",
    responses(
        (status = 200, body = Res),
    ),
    params(
        Params,
        ("X-Gateway-sub" = Uuid, Header, description = "the user id"),
        ("X-Gateway-roles" = String, Header, description = "the user roles (JSON array string)", example = "[\"organizer\"]"),
    ),
    description = "Get event",
    tag = "Events", 
)]
#[exn_error(LoggingCTX)]
pub async fn get_events(
    State(state): State<AppState>,
    Query(params): Query<Params>,
    Extension(claims): Extension<JWTClaims>,
    Extension(logging_ctx): Extension<LoggingCTX>,
) -> exn::Result<Json<Res>, HttpError> {
    let is_organizer = claims.roles.iter().any(|role| role == ORGANIZER);
    let user_id = claims.sub;

    let (limit, offset) = {
        let per_page = params.per_page.unwrap_or(10).clamp(1, 30);
        let page = params.page.unwrap_or(1).max(1);
        (per_page, (page - 1) * per_page)
    };

    let db_events = match is_organizer {
        true => get_events_for_organizer(&user_id, limit, offset, &state.db_pool)
            .await
            .or_raise(|| HttpError::Internal("db error".into()))?,
        false => get_published_events(limit, offset, &state.db_pool)
            .await
            .or_raise(|| HttpError::Internal("db error".into()))?,
    };

    let events = db_events
        .into_iter()
        .map(|e| ResEvent {
            id: e.id,
            organizer_id: e.organizer_id,
            title: e.title,
            description: e.description,
            starts_at: e.starts_at,
            ends_at: e.ends_at,
            capacity: e.capacity,
            location_or_url: e.location_or_url,
            status: e.status,
            created_at: e.created_at,
            updated_at: e.updated_at,
        })
        .collect();

    log::info!(ctx:serde = logging_ctx; "sent events");
    Ok(Json(Res { events }))
}
