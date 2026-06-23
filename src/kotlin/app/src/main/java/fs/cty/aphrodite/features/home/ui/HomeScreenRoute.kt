package fs.cty.aphrodite.features.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fs.cty.aphrodite.features.home.data.HomeViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreenRoute(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel()
) {
    val counter by viewModel.counter.collectAsStateWithLifecycle()
    val showNotificationsDisabled by viewModel.showNotificationsDisabled.collectAsStateWithLifecycle()

    LaunchedEffect(showNotificationsDisabled) {
        if (showNotificationsDisabled) {
            viewModel.onNotificationsDisabledShown()
        }
    }

    HomeScreen(
        counter = counter,
        onIncrement = viewModel::incrementCounter,
        onSendNotification = viewModel::sendOrUpdateNotification,
        onDismissNotification = viewModel::dismissNotification,
        onNotificationIdChanged = viewModel::changeNotificationId,
        modifier = modifier
    )
}