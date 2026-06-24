use std::ops::Deref;

use axum::{Json, http::StatusCode, response::IntoResponse};
use exn::Exn;
use serde::{Deserialize, Serialize};
use thiserror::Error;

#[derive(Error, Debug, Clone)]
pub enum HttpError {
    #[error("Bad request: {0}")]
    BadRequest(String),

    #[error("Unauthorized: {0}")]
    Unauthorized(String),

    #[error("Forbidden: {0}")]
    Forbidden(String),

    #[error("Not found: {0}")]
    NotFound(String),

    #[error("Conflict: {0}")]
    Conflict(String),

    #[error("Internal: {0}")]
    Internal(String),
}

impl From<Exn<HttpError>> for HttpError {
    fn from(err: Exn<HttpError>) -> Self {
        let e = err.deref();
        // if let HttpError::Internal(_) = e {
        //     log::error!("{:?}", err);
        // } else {
        //     log::debug!("{:?}", err);
        // };
        e.to_owned()
    }
}

impl IntoResponse for HttpError {
    fn into_response(self) -> axum::response::Response {
        #[derive(Serialize, Deserialize)]
        struct JsonError {
            pub error: String,
        }
        let (status, message) = match self {
            Self::BadRequest(e) => (StatusCode::BAD_REQUEST, e),
            Self::Unauthorized(e) => (StatusCode::UNAUTHORIZED, e),
            Self::Forbidden(e) => (StatusCode::FORBIDDEN, e),
            Self::NotFound(e) => (StatusCode::NOT_FOUND, e),
            Self::Conflict(e) => (StatusCode::CONFLICT, e),
            Self::Internal(e) => (StatusCode::INTERNAL_SERVER_ERROR, e),
        };

        (status, Json(JsonError { error: message })).into_response()
    }
}
