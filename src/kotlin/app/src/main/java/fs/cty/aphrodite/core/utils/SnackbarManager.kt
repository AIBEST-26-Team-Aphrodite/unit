package fs.cty.aphrodite.core.utils

import androidx.compose.material3.SnackbarDuration
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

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
    private val _messages = MutableSharedFlow<SnackbarEvent>(
        replay = 0,
        extraBufferCapacity = 64, // I'm giving this a LOT of headroom but whatever; also this reduces memory fragmentation
        onBufferOverflow = BufferOverflow.SUSPEND
    )
    val messages = _messages.asSharedFlow()

    fun showMessage(message: String, duration: SnackbarDuration = SnackbarDuration.Short) {
        _messages.tryEmit(SnackbarEvent(message, duration))
    }
}