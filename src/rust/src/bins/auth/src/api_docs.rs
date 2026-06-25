use utoipa::OpenApi;

use crate::endpoints::get_ping;
use crate::endpoints::get_public_pem;
use crate::endpoints::post_login;
use crate::endpoints::post_logout;
use crate::endpoints::post_refresh;
use crate::endpoints::post_signup;

#[derive(OpenApi)]
#[openapi(
    paths(
        get_ping::get_ping,
        get_public_pem::get_public_pem,
        post_signup::post_signup,
        post_login::post_login,
        post_refresh::post_refresh,
        post_logout::post_logout
    ),
    tags(),
    security()
)]
pub struct ApiDoc;
