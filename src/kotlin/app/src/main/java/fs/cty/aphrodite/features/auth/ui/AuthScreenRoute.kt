package fs.cty.aphrodite.features.auth.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fs.cty.aphrodite.features.auth.data.AuthMode
import fs.cty.aphrodite.features.auth.data.AuthViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AuthScreenRoute(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = koinViewModel()
) {
    val authState by authViewModel.authState.collectAsStateWithLifecycle()

    BackHandler(enabled = authState.authMode == AuthMode.Register) {
        authViewModel.toggleMode()
    }

    AuthScreen(
        state = authState,
        onNameChanged = authViewModel::onNameChanged,
        onEmailChanged = authViewModel::onEmailChanged,
        onPasswordChanged = authViewModel::onPasswordChanged,
        onConfirmPasswordChanged = authViewModel::onConfirmPasswordChanged,
        onToggleMode = authViewModel::toggleMode,
        onSubmit = authViewModel::submit,
        modifier = modifier
    )
}