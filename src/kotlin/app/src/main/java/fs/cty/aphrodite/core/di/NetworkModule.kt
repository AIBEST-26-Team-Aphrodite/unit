package fs.cty.aphrodite.core.di

import fs.cty.aphrodite.core.api.models.RefreshResponse
import fs.cty.aphrodite.core.api.storage.TokenRepository
import fs.cty.aphrodite.core.utils.TokenRefresher
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single
import org.koin.mp.KoinPlatformTools

@Module
class NetworkModule {
    @Single
    fun provideJson(): Json {
        return Json {
            isLenient = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }

    @Single
    fun provideHttpClient(
        tokenRepository: TokenRepository,
        tokenRefresher: TokenRefresher,
        json: Json
    ): HttpClient {
        return HttpClient(CIO) {
            install(ContentNegotiation) { json(json) }
            install(Auth) {
                bearer {
                    loadTokens {
                        val access = tokenRepository.getAccessToken()
                        val refresh = tokenRepository.getRefreshToken()
                        if (access != null && refresh != null) BearerTokens(access, refresh)
                        else null
                    }
                    refreshTokens {
                        val refreshToken = tokenRepository.getRefreshToken()
                            ?: return@refreshTokens null
                        when (val r = tokenRefresher.refresh(refreshToken).getOrNull()) {
                            is RefreshResponse.Success -> BearerTokens(r.accessToken, refreshToken)
                            else -> null
                        }
                    }
                }
            }
        }
    }
}