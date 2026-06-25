// use axum::{Json, extract::State};
// use unit_http_error::HttpError;
// use unit_macros::exn_error;
// use unit_middleware::logging_middleware::LoggingCTX;

// use crate::AppState;

// use unit_schemas::crud::post_events::{Req, Res};

// #[utoipa::path(
//     post,
//     path = "/events",
//     request_body = Req,
//     responses(
//         (status = 200, body = Res),
//     ),
//     description = "",
//     tag = "Auth",
// )]
// #[exn_error(LoggingCTX)]
// pub async fn post_events(
//     State(state): State<AppState>,
//     Json(req): Json<Req>,
// ) -> exn::Result<Json<Res>, HttpError> {
//     Ok(Json(Res {}))
// }
