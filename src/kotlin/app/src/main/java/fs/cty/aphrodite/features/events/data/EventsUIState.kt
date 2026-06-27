package fs.cty.aphrodite.features.events.data

import fs.cty.aphrodite.core.api.models.EventSummary

sealed interface EventsUIState {
    data object Loading : EventsUIState
    data class Error(val message: String) : EventsUIState
    data class Success(val events: List<EventSummary>) : EventsUIState
}