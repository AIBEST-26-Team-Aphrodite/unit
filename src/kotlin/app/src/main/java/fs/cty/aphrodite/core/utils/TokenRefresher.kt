package fs.cty.aphrodite.core.utils

import android.util.Log
import fs.cty.aphrodite.core.api.models.RefreshRequest
import fs.cty.aphrodite.core.api.models.RefreshResponse
import fs.cty.aphrodite.core.api.models.RefreshSuccessResponse
import fs.cty.aphrodite.core.api.services.AuthService
import fs.cty.aphrodite.core.api.storage.TokenRepository
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Single

interface TokenRefresher {
    suspend fun refresh(refreshToken: String): Result<RefreshResponse>
}

@Single
class TokenRefresherImpl(
    private val tokenRepository: TokenRepository,
    private val json: Json
) : TokenRefresher {
    private val rawClient = HttpClient(OkHttp) {
        install(ContentNegotiation) { json(json) }
    }

    private val mutex = Mutex()

    override suspend fun refresh(refreshToken: String): Result<RefreshResponse> = mutex.withLock {
        Log.d("TokenRefresher", "Invoked refresh()")
        try {
            val response = rawClient.post("${AuthService.AUTH_BASE_URL}/refresh") {
                contentType(ContentType.Application.Json)
                setBody(RefreshRequest(refreshToken))
            }
            if (response.status.isSuccess()) {
                val body = response.body<RefreshSuccessResponse>()
                tokenRepository.updateTokens(body.accessToken, refreshToken)
                Result.success(RefreshResponse.Success(body.accessToken))
            } else {
                tokenRepository.clearTokens()
                Result.success(RefreshResponse.Failure)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
