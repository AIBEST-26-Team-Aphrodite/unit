package fs.cty.aphrodite.features.events.data

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
sealed interface CreateEventUIState {
    data object Idle : CreateEventUIState
    data object Saving : CreateEventUIState
    data object Publishing : CreateEventUIState
    data class Error(val message: String) : CreateEventUIState
    data class Drafted(val eventId: Uuid) : CreateEventUIState
}