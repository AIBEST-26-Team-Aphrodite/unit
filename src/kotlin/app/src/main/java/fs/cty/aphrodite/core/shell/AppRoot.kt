package fs.cty.aphrodite.core.shell

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fs.cty.aphrodite.features.auth.ui.AuthScreenRoute

@Composable
fun AppRoot(
    modifier: Modifier = Modifier,
    uiState: RootUIState
) {

    when (uiState) {
        is RootUIState.Initializing -> SplashScreenShell(modifier)
        is RootUIState.Unauthenticated -> AuthScreenRoute(modifier)
        is RootUIState.Authenticated -> AuthenticatedMainScreenLayout(uiState.session)
    }
}