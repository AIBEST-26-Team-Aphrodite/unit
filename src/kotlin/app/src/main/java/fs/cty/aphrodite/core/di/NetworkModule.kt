package fs.cty.aphrodite.core.di

import fs.cty.aphrodite.core.api.storage.TokenRepository
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Module
import org.koin.core.annotation.Single

@Module(includes = [StorageModule::class])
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
    fun provideHttpClient(tokenRepository: TokenRepository, json: Json): HttpClient {
        return HttpClient(CIO) {
            install(ContentNegotiation) {
                json(json)
            }

            install(Auth) {
                bearer {
                    loadTokens {
                        val access = tokenRepository.getAccessToken()
                        val refresh = tokenRepository.getRefreshToken()
                        if (access != null && refresh != null) {
                            BearerTokens(access, refresh)
                        } else null
                    }

                    refreshTokens {
                        val currentRefresh =
                            tokenRepository.getRefreshToken() ?: return@refreshTokens null
                        try {
                            val refreshClient = HttpClient(CIO) {
                                install(ContentNegotiation) { json() }
                            }

                            val response =
                                refreshClient.post("https://api.example.com/auth/refresh") {
                                    markAsRefreshTokenRequest()
                                    contentType(ContentType.Application.Json)
                                    setBody(mapOf("refresh_token" to currentRefresh))
                                }

                            if (response.status.isSuccess()) {
                                val newAccess = "extracted_new_access_token"
                                val newRefresh = "extracted_new_refresh_token"

                                tokenRepository.updateTokens(newAccess, newRefresh)
                                BearerTokens(newAccess, newRefresh)
                            } else {
                                tokenRepository.clearTokens()
                                null
                            }
                        } catch (_: Exception) {
                            null
                        }
                    }
                }
            }
        }
    }
}