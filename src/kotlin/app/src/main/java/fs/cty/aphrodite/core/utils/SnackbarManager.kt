package fs.cty.aphrodite.core.utils

import androidx.compose.material3.SnackbarDuration
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

data class SnackbarEvent(
    val message: String,
    val duration: SnackbarDuration = SnackbarDuration.Short
)

sealed interface SnackbarMessage {
    data object RegistrationConfirmed : SnackbarMessage
    data object RegistrationWaitlisted : SnackbarMessage
    data object RegistrationCancelled : SnackbarMessage

    data object EventPublished : SnackbarMessage
    data object EventCancelled : SnackbarMessage
    data object EventSaved : SnackbarMessage

    data class APIError(val raw: String?) : SnackbarMessage
}

object SnackbarManager {
    private val _messages = Channel<SnackbarEvent>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun showMessage(message: String, duration: SnackbarDuration = SnackbarDuration.Short) {
        _messages.trySend(SnackbarEvent(message, duration))
    }
}