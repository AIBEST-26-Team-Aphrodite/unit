package fs.cty.aphrodite.core.shell

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fs.cty.aphrodite.core.api.services.AuthService
import fs.cty.aphrodite.core.api.services.RegistrationsRepository
import fs.cty.aphrodite.core.api.storage.TokenRepository
import fs.cty.aphrodite.core.notifications.UnitNotificationService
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
    private val context: Application,
    sessionManager: SessionManager,
    private val tokenRepository: TokenRepository,
    private val authService: AuthService,
    private val registrationsRepository: RegistrationsRepository
) : ViewModel() {
    val uiState: StateFlow<RootUIState> = sessionManager.sessionState
        .map { domainState ->
            when (domainState) {
                is SessionState.Authenticated -> {
                    viewModelScope.launch { registrationsRepository.refresh() }
                    RootUIState.Authenticated(session = domainState)
                }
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
        viewModelScope.launch {
            uiState.collect { state ->
                when (state) {
                    is RootUIState.Authenticated -> {
                        if (!context.isServiceRunning(UnitNotificationService::class.java)) {
                            context.startForegroundService(
                                Intent(context, UnitNotificationService::class.java)
                            )
                        }
                    }

                    is RootUIState.Unauthenticated -> context.stopService(
                        Intent(context, UnitNotificationService::class.java)
                    )

                    is RootUIState.Initializing -> Unit
                }
            }
        }
    }
}

private fun Context.isServiceRunning(serviceClass: Class<*>): Boolean {
    val manager = getSystemService(ActivityManager::class.java)
    @Suppress("DEPRECATION") /* https://tenor.com/rpGPwKx9N0s.gif */
    return manager.getRunningServices(Int.MAX_VALUE)
        .any { it.service.className == serviceClass.name }
}