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
sealed class AuthResponse {
    @Serializable
    data class Success(
        @SerialName("access_token") val accessToken: String,
        @SerialName("refresh_token") val refreshToken: String,
    ) : AuthResponse()

    @Serializable
    data class Failure(val error: String) : AuthResponse()
}

@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String
)

@Serializable
sealed class RefreshResponse {
    @Serializable
    data class Success(
        @SerialName("access_token") val accessToken: String
    ) : RefreshResponse()

    @Serializable
    data object Failure : RefreshResponse()
}