package fs.cty.aphrodite.features.auth.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fs.cty.aphrodite.core.api.models.AuthResponse
import fs.cty.aphrodite.core.api.models.LoginRequest
import fs.cty.aphrodite.core.api.models.RegisterRequest
import fs.cty.aphrodite.core.api.services.AuthService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class AuthViewModel(
    private val authService: AuthService
) : ViewModel() {
    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private fun String.toStateValue(): String? = this.ifBlank { null }

    fun onNameChanged(name: String) = _authState.update {
        it.copy(name = name.toStateValue(), backendError = null)
    }

    fun onEmailChanged(email: String) = _authState.update {
        it.copy(email = email.toStateValue(), backendError = null)
    }

    fun onPasswordChanged(pass: String) = _authState.update {
        it.copy(password = pass.toStateValue(), backendError = null)
    }

    fun onConfirmPasswordChanged(pass: String) = _authState.update {
        it.copy(confirmPassword = pass.toStateValue(), backendError = null)
    }

    fun toggleMode() {
        _authState.update {
            it.copy(
                authMode = if (it.authMode == AuthMode.Login) AuthMode.Register else AuthMode.Login,
                backendError = null,
                confirmPassword = null
            )
        }
    }

    fun submit() {
        val currentState = _authState.value

        val name = currentState.name.orEmpty()
        val email = currentState.email.orEmpty()
        val password = currentState.password.orEmpty()

        viewModelScope.launch {
            _authState.update { it.copy(isLoading = true, backendError = null) }

            val result = if (currentState.authMode == AuthMode.Login) {
                val request = LoginRequest(email, password)
                authService.login(request)
            } else {
                val request = RegisterRequest(name, email, password)
                authService.register(request)
            }

            result.fold(
                onSuccess = { authResponse ->
                    if (authResponse is AuthResponse.Failure) {
                        _authState.update {
                            it.copy(
                                isLoading = false,
                                backendError = authResponse.error
                            )
                        }
                    }
                },
                onFailure = { exception ->
                    _authState.update {
                        it.copy(
                            isLoading = false,
                            backendError = exception.message
                                ?: "Unknown authentication error" // TODO: make this a string resource
                        )
                    }
                }
            )
        }
    }
}