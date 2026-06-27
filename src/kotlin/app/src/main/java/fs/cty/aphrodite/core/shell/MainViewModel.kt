package fs.cty.aphrodite.core.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fs.cty.aphrodite.core.api.services.AuthService
import fs.cty.aphrodite.core.api.storage.TokenRepository
import fs.cty.aphrodite.core.utils.SessionManager
import fs.cty.aphrodite.core.utils.SessionState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class MainViewModel(
    sessionManager: SessionManager,
    private val tokenRepository: TokenRepository,
    private val authService: AuthService
) : ViewModel() {
    val uiState: StateFlow<RootUIState> = sessionManager.sessionState
        .map { domainState ->
            when (domainState) {
                is SessionState.Authenticated -> RootUIState.Authenticated(session = domainState)
                is SessionState.Unauthenticated -> RootUIState.Unauthenticated
                is SessionState.Initializing -> RootUIState.Initializing
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RootUIState.Initializing
        )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val refreshToken = tokenRepository.getRefreshToken() ?: return@launch
            authService.refresh(refreshToken)
        }
    }
}