package fs.cty.aphrodite.core.utils

import fs.cty.aphrodite.core.api.storage.TokenRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

sealed interface SessionState {
    object Initializing : SessionState
    object Unauthenticated : SessionState
    object Authenticated : SessionState
}

@Single
class SessionManager(
    tokenRepository: TokenRepository,
    private val jwtValidator: JWTValidator
) {
    val sessionState: Flow<SessionState> = tokenRepository.tokensFlow.map { (access, refresh) ->
        when {
            access.isNullOrBlank() || refresh.isNullOrBlank() -> SessionState.Unauthenticated
            jwtValidator.isExpired(access) -> SessionState.Unauthenticated
            else -> SessionState.Authenticated
        }
    }
}