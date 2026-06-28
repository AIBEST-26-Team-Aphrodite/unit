package fs.cty.aphrodite.core.utils

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object EventsRefreshSignal {
    private val _signal = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val signal = _signal.asSharedFlow()

    fun emit() {
        _signal.tryEmit(Unit)
    }
}