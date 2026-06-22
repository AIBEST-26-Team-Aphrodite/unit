package fs.cty.aphrodite.features.network.data

import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import fs.cty.aphrodite.core.utils.SnackbarManager
import fs.cty.aphrodite.features.network.ui.NetworkScreen

@Composable
fun NetworkScreenRoute(
    modifier: Modifier = Modifier
) {
    NetworkScreen(
        modifier = modifier,
        onButtonClicked = { SnackbarManager.showMessage("I was clicked", SnackbarDuration.Long) }
    )
}