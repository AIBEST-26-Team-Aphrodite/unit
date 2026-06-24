use axum::{debug_middleware, extract::Request, middleware::Next, response::Response};
use unit_auth::JWTClaims;
use unit_http_error::HttpError;
use uuid::Uuid;

use crate::logging_middleware::LoggingCTX;

#[debug_middleware]
pub async fn jwt_headers_middleware(
    mut request: Request,
    next: Next,
) -> Result<Response, HttpError> {
    let claims = {
        let headers = request.headers();
        let sub = headers
            .get("sub")
            .and_then(|h| h.to_str().ok())
            .and_then(|s| Uuid::parse_str(s).ok());
        let iat = headers
            .get("iat")
            .and_then(|h| h.to_str().ok())
            .and_then(|s| s.parse::<i64>().ok());
        let exp = headers
            .get("exp")
            .and_then(|h| h.to_str().ok())
            .and_then(|s| s.parse::<i64>().ok());
        let roles = headers
            .get("roles")
            .and_then(|h| h.to_str().ok())
            .and_then(|s| serde_json::from_str::<Vec<String>>(s).ok());

        sub.map(|user_id| JWTClaims {
            sub: user_id,
            iat: iat.unwrap_or(0),
            exp: exp.unwrap_or(0),
            roles: roles.unwrap_or_default(),
        })
    };

    if let Some(claims) = &claims
        && let Some(logging_ctx) = request.extensions().get::<LoggingCTX>()
    {
        logging_ctx.add_extra("jwt", claims);
    }

    let Some(claims) = claims else {
        let error_message = if cfg!(debug_assertions) {
            "Nevalidni sa ti auth hedarite bratle, sloshi sub s uuid" // debug only 
        } else {
            "Missing or invalid authentication tokens"
        };

        return Err(HttpError::Unauthorized(error_message.into()));
    };

    request.extensions_mut().insert(claims);

    let response = next.run(request).await;

    Ok(response)
}
