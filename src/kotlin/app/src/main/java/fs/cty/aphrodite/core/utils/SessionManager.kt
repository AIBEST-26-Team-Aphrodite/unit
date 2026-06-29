package fs.cty.aphrodite.core.utils

import fs.cty.aphrodite.core.api.storage.TokenRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single
import java.util.UUID
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlin.uuid.toKotlinUuid

enum class UserRole {
    Student, Organizer;

    companion object {
        fun from(raw: String): UserRole = when (raw) {
            "organizer" -> Organizer
            else -> Student
        }
    }
}

sealed interface SessionState {
    object Initializing : SessionState
    object Unauthenticated : SessionState
    data class Authenticated @OptIn(ExperimentalUuidApi::class) constructor(
        val userId: Uuid,
        val roles: Set<UserRole>
    ) : SessionState {
        val isOrganizer = UserRole.Organizer in roles
        val isStudent = UserRole.Student in roles
    }
}

@OptIn(ExperimentalUuidApi::class)
@Single
class SessionManager(
    tokenRepository: TokenRepository,
    private val jwtValidator: JWTValidator
) {
    val sessionState: Flow<SessionState> = tokenRepository.tokensFlow.map { (access, refresh) ->
        when {
            access.isNullOrBlank() || refresh.isNullOrBlank() -> SessionState.Unauthenticated
            jwtValidator.isExpired(access) -> SessionState.Unauthenticated
            else -> SessionState.Authenticated(
                userId = UUID.fromString(jwtValidator.getSub(access)!!).toKotlinUuid(),
                roles = jwtValidator.getRoles(access)
                    .map { UserRole.from(it) }
                    .toSet()
            )
        }
    }
}