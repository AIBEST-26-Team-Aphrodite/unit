package fs.cty.aphrodite.core.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class AuthSuccessResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
)

@Serializable
data class AuthErrorResponse(
    val error: String
)

sealed class AuthResponse {
    data class Success(val accessToken: String, val refreshToken: String) : AuthResponse()
    data class Failure(val error: String) : AuthResponse()
}

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
data class RefreshSuccessResponse(
    @SerialName("access_token") val accessToken: String
)

sealed class RefreshResponse {
    data class Success(val accessToken: String) : RefreshResponse()
    data object Failure : RefreshResponse()
}
