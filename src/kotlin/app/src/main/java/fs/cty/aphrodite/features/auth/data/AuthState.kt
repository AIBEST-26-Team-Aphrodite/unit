package fs.cty.aphrodite.features.auth.data

enum class AuthMode {
    Login, Register
}

data class AuthState(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null,
    val authMode: AuthMode = AuthMode.Login,
    val isLoading: Boolean = false,
    val backendError: String? = null
)