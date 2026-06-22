package fs.cty.aphrodite.features.home.data

import android.util.Log
import androidx.lifecycle.ViewModel
import fs.cty.aphrodite.AphroditeApp
import fs.cty.aphrodite.core.utils.NotificationService
import fs.cty.aphrodite.core.utils.SnackbarManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
class HomeViewModel(
    private val notificationService: NotificationService
) : ViewModel() {
    private val _counter = MutableStateFlow(0)
    val counter = _counter.asStateFlow()

    private val _showNotificationsDisabled = MutableStateFlow(false)
    val showNotificationsDisabled = _showNotificationsDisabled.asStateFlow()

    private val _notificationId = MutableStateFlow(1)

    fun onNotificationsDisabledShown() {
        _showNotificationsDisabled.update { false }
    }

    fun changeNotificationId(value: Int) {
        _notificationId.update { value }
    }

    fun incrementCounter() {
        _counter.update { it + 1 }
    }

    fun sendOrUpdateNotification(channelId: Int) {
        notificationService.showBasicNotification(
            id = channelId,
            channelId = AphroditeApp.Channels.UPDATES,
            title = "Counter",
            body = "Current count: ${counter.value}"
        ).onFailure {
            SnackbarManager.showMessage("Failed: ${it.message}")
        }
    }

    fun dismissNotification(channelId: Int) {
        notificationService.dismiss(channelId)
    }
}