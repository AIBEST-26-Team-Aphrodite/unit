package fs.cty.aphrodite.core.api.services

import android.util.Log
import fs.cty.aphrodite.core.api.models.AuthResponse
import fs.cty.aphrodite.core.api.models.LoginRequest
import fs.cty.aphrodite.core.api.models.RefreshRequest
import fs.cty.aphrodite.core.api.models.RefreshResponse
import fs.cty.aphrodite.core.api.models.RegisterRequest
import fs.cty.aphrodite.core.api.storage.TokenRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.AuthCircuitBreaker
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.Single

@Single
class AuthService(
    private val client: HttpClient,
    private val tokenRepository: TokenRepository
) {
    private val refreshMutex = Mutex()

    companion object {
        private const val BASE_URL = "http://voyager-a1600.lan:6565"
    }

    suspend fun register(credentials: RegisterRequest): Result<AuthResponse> =
        authenticate("$BASE_URL/signup", credentials)

    suspend fun login(credentials: LoginRequest): Result<AuthResponse> =
        authenticate("$BASE_URL/login", credentials)

    private suspend inline fun <reified T : Any> authenticate(
        url: String,
        body: T
    ): Result<AuthResponse> = try {
        val response = client.post(url) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }

        val authResponse = if (response.status == HttpStatusCode.OK) {
            response.body<AuthResponse.Success>().also {
                tokenRepository.updateTokens(
                    access = it.accessToken,
                    refresh = it.refreshToken
                )
            }
        } else response.body<AuthResponse.Failure>()
        Result.success(authResponse)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun refresh(refreshToken: String): Result<RefreshResponse> = refreshMutex.withLock {
        Log.d("AuthService", "Invoked refresh()")
        try {
            val response = client.post("$BASE_URL/refresh") {
                attributes.put(AuthCircuitBreaker, Unit)
                contentType(ContentType.Application.Json)
                setBody(RefreshRequest(refreshToken))
            }
            if (response.status.isSuccess()) {
                val networkResponse = response.body<RefreshResponse.Success>()
                tokenRepository.updateTokens(
                    access = networkResponse.accessToken,
                    refresh = refreshToken
                )
                Result.success(networkResponse)
            } else {
                tokenRepository.clearTokens()
                Result.success(RefreshResponse.Failure)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}