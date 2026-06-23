package fs.cty.aphrodite.features.account.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fs.cty.aphrodite.core.utils.SnackbarManager

@Composable
fun AccountScreenRoute(
    modifier: Modifier = Modifier
) {
    AccountScreen(
        modifier = modifier,
        onButtonClicked = { SnackbarManager.showMessage("I was clicked but on account", SnackbarDuration.Long) }
    )
}