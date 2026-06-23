package fs.cty.aphrodite.features.network.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fs.cty.aphrodite.core.utils.SnackbarManager

@Composable
fun NetworkScreenRoute(
    modifier: Modifier = Modifier
) {
    NetworkScreen(
        modifier = modifier,
        onButtonClicked = { SnackbarManager.showMessage("I was clicked", SnackbarDuration.Long) }
    )
}