@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.events.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fs.cty.aphrodite.core.api.models.EventActionResponse
import fs.cty.aphrodite.core.api.models.EventSummary
import fs.cty.aphrodite.core.api.models.GetEventsResponse
import fs.cty.aphrodite.core.api.models.PostEventsRequest
import fs.cty.aphrodite.core.api.models.PostEventsResponse
import fs.cty.aphrodite.core.api.services.CRUDService
import fs.cty.aphrodite.core.utils.EventsRefreshSignal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed interface EventsNavEvent {
    data class GoToEvent(val eventId: Uuid) : EventsNavEvent
}

@KoinViewModel
class EventsViewModel(
    private val service: CRUDService
) : ViewModel() {
    private val perPage = 20
    private var currentPage = 1
    private var hasReachedEnd = false
    private val _events = MutableStateFlow<List<EventSummary>>(emptyList())

    private val _uiState = MutableStateFlow<EventsUIState>(EventsUIState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _sheetVisible = MutableStateFlow(false)
    val sheetVisible = _sheetVisible.asStateFlow()

    private val _formState = MutableStateFlow(EventFormState())
    val formState = _formState.asStateFlow()

    private val _createEventState = MutableStateFlow<CreateEventUIState>(CreateEventUIState.Idle)
    val createEventState = _createEventState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore = _isLoadingMore.asStateFlow()

    private val _navEvents = Channel<EventsNavEvent>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    init {
        loadEvents()
        viewModelScope.launch {
            EventsRefreshSignal.signal.collect {
                loadEvents()
            }
        }
    }

    private suspend fun fetchEvents() {
        service.getEvents(page = 1, perPage = perPage).fold(
            onSuccess = { response ->
                when (response) {
                    is GetEventsResponse.Success -> {
                        _events.value = response.events
                        hasReachedEnd = response.events.size < perPage
                        _uiState.value = EventsUIState.Success(response.events)
                    }

                    is GetEventsResponse.Failure -> _uiState.value =
                        EventsUIState.Error(response.error ?: "Failed to load events")
                }
            },
            onFailure = {
                _uiState.value = EventsUIState.Error(it.message ?: "Unexpected error")
            }
        )
    }

    fun loadEvents() {
        currentPage = 1
        hasReachedEnd = false
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = EventsUIState.Loading
            fetchEvents()
        }
    }

    fun loadMore() {
        if (hasReachedEnd || _isLoadingMore.value) return
        viewModelScope.launch(Dispatchers.IO) {
            _isLoadingMore.value = true
            currentPage++
            service.getEvents(page = currentPage, perPage = perPage).fold(
                onSuccess = { response ->
                    when (response) {
                        is GetEventsResponse.Success -> {
                            hasReachedEnd = response.events.size < perPage
                            _events.value += response.events
                            _uiState.value = EventsUIState.Success(_events.value)
                        }

                        is GetEventsResponse.Failure -> currentPage--
                    }
                },
                onFailure = { currentPage-- }
            )
            _isLoadingMore.value = false
        }
    }

    fun onRefresh() {
        currentPage = 1
        hasReachedEnd = false
        viewModelScope.launch(Dispatchers.IO) {
            _isRefreshing.value = true
            fetchEvents()
            _isRefreshing.value = false
        }
    }

    fun onEventClick(eventId: Uuid) {
        viewModelScope.launch { _navEvents.send(EventsNavEvent.GoToEvent(eventId)) }
    }

    fun onCreateClick() {
        _sheetVisible.value = true
    }

    fun onSheetDismiss() {
        _sheetVisible.value = false
        _formState.value = EventFormState()
        _createEventState.value = CreateEventUIState.Idle
    }

    fun onTitleChange(value: String) = _formState.update { it.copy(title = value) }
    fun onDescriptionChange(value: String) = _formState.update { it.copy(description = value) }
    fun onCapacityChange(value: String) = _formState.update { it.copy(capacity = value) }
    fun onLocationChange(value: String?) = _formState.update { it.copy(locationOrUrl = value) }
    fun onStartsAtChange(value: Instant) = _formState.update { it.copy(startsAt = value) }
    fun onEndAtChange(value: Instant) = _formState.update { it.copy(endAt = value) }

    fun onSaveDraft() {
        val currentFormState = _formState.value
        if (!currentFormState.isValid) return
        viewModelScope.launch(Dispatchers.IO) {
            _createEventState.value = CreateEventUIState.Saving
            service.createEvent(
                PostEventsRequest(
                    title = currentFormState.title!!,
                    description = currentFormState.description!!,
                    startsAt = currentFormState.startsAt,
                    endAt = currentFormState.endAt,
                    capacity = currentFormState.capacityUint!!,
                    locationOrUrl = currentFormState.locationOrUrl,
                )
            ).fold(
                onSuccess = { response ->
                    when (response) {
                        is PostEventsResponse.Failure -> _createEventState.value =
                            CreateEventUIState.Error(response.error ?: "Failed to save draft")

                        is PostEventsResponse.Success -> {
                            _createEventState.value = CreateEventUIState.Drafted(response.eventId)
                            loadEvents()
                        }
                    }
                },
                onFailure = {
                    _createEventState.value = CreateEventUIState.Error(
                        it.message ?: "Unexpected error"
                    )
                }
            )
        }
    }

    fun onPublish() {
        val currentCreateState = _createEventState.value
        if (currentCreateState !is CreateEventUIState.Drafted) return
        viewModelScope.launch(Dispatchers.IO) {
            _createEventState.value = CreateEventUIState.Publishing
            service.publishEvent(currentCreateState.eventId).fold(
                onSuccess = { response ->
                    when (response) {
                        is EventActionResponse.Failure -> _createEventState.value =
                            CreateEventUIState.Error(response.error ?: "Failed to publish")

                        is EventActionResponse.Success -> {
                            onSheetDismiss()
                            loadEvents()
                        }
                    }
                },
                onFailure = {
                    _createEventState.value = CreateEventUIState.Error(
                        it.message ?: "Unexpected error"
                    )
                }
            )
        }
    }
}