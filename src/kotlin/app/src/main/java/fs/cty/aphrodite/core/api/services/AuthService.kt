package fs.cty.aphrodite.core.api.services

import fs.cty.aphrodite.core.api.models.AuthErrorResponse
import fs.cty.aphrodite.core.api.models.AuthResponse
import fs.cty.aphrodite.core.api.models.AuthSuccessResponse
import fs.cty.aphrodite.core.api.models.LoginRequest
import fs.cty.aphrodite.core.api.models.RegisterRequest
import fs.cty.aphrodite.core.api.storage.TokenRepository
import fs.cty.aphrodite.core.utils.TokenRefresher
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import org.koin.core.annotation.Single

@Single
class AuthService(
    private val client: HttpClient,
    private val tokenRepository: TokenRepository,
    private val tokenRefresher: TokenRefresher
) {
    companion object {
        const val AUTH_BASE_URL = "https://unit.ate6.org/auth"
    }

    suspend fun register(credentials: RegisterRequest): Result<AuthResponse> =
        authenticate("$AUTH_BASE_URL/signup", credentials)

    suspend fun login(credentials: LoginRequest): Result<AuthResponse> =
        authenticate("$AUTH_BASE_URL/login", credentials)

    private suspend inline fun <reified T : Any> authenticate(
        url: String,
        body: T
    ): Result<AuthResponse> = try {
        val response = client.post(url) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }

        val authResponse = if (response.status == HttpStatusCode.OK) {
            val success = response.body<AuthSuccessResponse>()
            tokenRepository.updateTokens(
                access = success.accessToken,
                refresh = success.refreshToken
            )
            AuthResponse.Success(accessToken = success.accessToken, refreshToken = success.refreshToken)
        } else {
            val errorBody = response.body<AuthErrorResponse>()
            AuthResponse.Failure(error = errorBody.error)
        }
        Result.success(authResponse)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun refresh(refreshToken: String) = tokenRefresher.refresh(refreshToken)
}
