@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.events.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fs.cty.aphrodite.core.api.models.GetEventsResponse
import fs.cty.aphrodite.core.api.services.CRUDService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed interface EventsNavEvent {
    data class GoToEvent(val eventId: Uuid) : EventsNavEvent
    data object GoToCreate : EventsNavEvent
}

@KoinViewModel
class EventsViewModel(
    private val service: CRUDService
) : ViewModel() {
    private val _uiState = MutableStateFlow<EventsUIState>(EventsUIState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _navEvents = Channel<EventsNavEvent>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = EventsUIState.Loading
            service.getEvents().fold(
                onSuccess = { response ->
                    when (response) {
                        is GetEventsResponse.Success -> _uiState.value =
                            EventsUIState.Success(response.events)

                        is GetEventsResponse.Failure -> _uiState.value =
                            EventsUIState.Error(response.error ?: "Failed to load events")
                    }
                },
                onFailure = {
                    _uiState.value = EventsUIState.Error(it.message ?: "Unexpected error")
                }
            )
        }
    }

    fun onEventClick(eventId: Uuid) {
        viewModelScope.launch { _navEvents.send(EventsNavEvent.GoToEvent(eventId)) }
    }

    fun onCreateClick() {
        viewModelScope.launch { _navEvents.send(EventsNavEvent.GoToCreate) }
    }
}