use utoipa::OpenApi;

use crate::endpoints::get_ping;
use crate::endpoints::get_public_pem;
use crate::endpoints::post_signup;
// use crate::endpoints::post_login;
// use crate::endpoints::post_refresh;
// use crate::endpoints::post_signup;

#[derive(OpenApi)]
#[openapi(
    paths(
        get_ping::get_ping,
        get_public_pem::get_public_pem,
        post_signup::post_signup
    ),
    tags(),
    security()
)]
pub struct ApiDoc;
