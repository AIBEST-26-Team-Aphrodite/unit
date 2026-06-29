@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.eventdetail.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fs.cty.aphrodite.core.api.models.DeleteRegistrationResponse
import fs.cty.aphrodite.core.api.models.EventActionResponse
import fs.cty.aphrodite.core.api.models.GetEventDetailResponse
import fs.cty.aphrodite.core.api.models.GetMyRegistrationsResponse
import fs.cty.aphrodite.core.api.models.PostRegistrationResponse
import fs.cty.aphrodite.core.api.models.PutEventRequest
import fs.cty.aphrodite.core.api.models.PutEventResponse
import fs.cty.aphrodite.core.api.models.RegistrationStatus
import fs.cty.aphrodite.core.api.services.CRUDService
import fs.cty.aphrodite.core.utils.EventsRefreshSignal
import fs.cty.aphrodite.core.utils.SnackbarMessage
import fs.cty.aphrodite.features.events.data.EventFormState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed interface EventDetailNavEvent {
    data object GoBack : EventDetailNavEvent
    data class GoToRegistrations(val eventId: Uuid) : EventDetailNavEvent
    data class ShowSnackbar(val message: SnackbarMessage) : EventDetailNavEvent
}

@KoinViewModel
class EventDetailViewModel(
    private val service: CRUDService,
    @InjectedParam private val eventId: Uuid
) : ViewModel() {
    private val _uiState = MutableStateFlow<EventDetailUIState>(EventDetailUIState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _editSheetVisible = MutableStateFlow(false)
    val editSheetVisible = _editSheetVisible.asStateFlow()

    private val _editFormState = MutableStateFlow(EventFormState())
    val editFormState = _editFormState.asStateFlow()

    private val _editState = MutableStateFlow<EditEventUIState>(EditEventUIState.Idle)
    val editState = _editState.asStateFlow()

    private val _showCancelConfirm = MutableStateFlow(false)
    val showCancelConfirm = _showCancelConfirm.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _navEvents = Channel<EventDetailNavEvent>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = EventDetailUIState.Loading

            val eventDeferred = async { service.getEvent(eventId) }
            val registrationsDeferred = async { service.getMyRegistrations() }

            val eventResult = eventDeferred.await()
            val registrationsResult = registrationsDeferred.await()

            eventResult.fold(onSuccess = { eventResponse ->
                when (eventResponse) {
                    is GetEventDetailResponse.Success -> {
                        val myRegistrations = registrationsResult.getOrNull()?.let { response ->
                            when (response) {
                                is GetMyRegistrationsResponse.Success -> {
                                    response.registrations.filter { it.eventId == eventId }
                                }
                                // If the registration request failed, treat it as an empty list for the UI
                                is GetMyRegistrationsResponse.Failure -> emptyList()
                            }
                        } ?: emptyList()
                        _uiState.value = EventDetailUIState.Success(
                            event = eventResponse, myRegistrations = myRegistrations
                        )
                    }

                    is GetEventDetailResponse.Failure -> _uiState.value = EventDetailUIState.Error(
                        eventResponse.error ?: "Failed to load event"
                    )
                }
            }, onFailure = {
                _uiState.value = EventDetailUIState.Error(it.message ?: "Unexpected error")
            })
        }
    }

    fun onRefresh() {
        viewModelScope.launch(Dispatchers.IO) {
            _isRefreshing.value = true
            loadDetail()
            _isRefreshing.value = false
        }
    }

    //#region Student Actions
    fun onRegister() {
        viewModelScope.launch(Dispatchers.IO) {
            service.registerForEvent(eventId).fold(onSuccess = { response ->
                when (response) {
                    is PostRegistrationResponse.Success -> {
                        val message = when (response.status) {
                            RegistrationStatus.Confirmed -> SnackbarMessage.RegistrationConfirmed
                            RegistrationStatus.Waitlisted -> SnackbarMessage.RegistrationWaitlisted
                            else -> SnackbarMessage.RegistrationCancelled
                        }
                        _navEvents.send(EventDetailNavEvent.ShowSnackbar(message))
                        loadDetail()
                    }

                    is PostRegistrationResponse.Failure -> _navEvents.send(
                        EventDetailNavEvent.ShowSnackbar(
                            SnackbarMessage.APIError(response.error)
                        )
                    )
                }
            }, onFailure = {
                _navEvents.send(
                    EventDetailNavEvent.ShowSnackbar(SnackbarMessage.APIError(it.message))
                )
            })
        }
    }

    fun onCancelRegistration() {
        val state = _uiState.value as? EventDetailUIState.Success ?: return

        val confirmedRegistration =
            state.myRegistrations.find { it.status == RegistrationStatus.Confirmed.name.uppercase() }

        val registrationId = confirmedRegistration?.id ?: return

        viewModelScope.launch(Dispatchers.IO) {
            service.cancelRegistration(registrationId).fold(
                onSuccess = { response ->
                    val message = when (response) {
                        is DeleteRegistrationResponse.Success -> {
                            SnackbarMessage.RegistrationCancelled
                        }

                        is DeleteRegistrationResponse.Failure -> {
                            SnackbarMessage.APIError(response.error)
                        }
                    }
                    _navEvents.send(EventDetailNavEvent.ShowSnackbar(message))

                    // Refresh to update the registration list statuses
                    loadDetail()
                },
                onFailure = {
                    _navEvents.send(
                        EventDetailNavEvent.ShowSnackbar(SnackbarMessage.APIError(it.message))
                    )
                }
            )
        }
    }
    //#endregion

    //#region Organizer Actions
    fun onEditClick() {
        val state = _uiState.value as? EventDetailUIState.Success ?: return
        val event = state.event
        _editFormState.value = EventFormState(
            title = event.title,
            description = event.description,
            startsAt = event.startsAt,
            endAt = event.endsAt,
            capacity = event.capacity.toString(),
            locationOrUrl = event.locationOrUrl,
        )
        _editSheetVisible.value = true
    }

    fun onEditSheetDismiss() {
        _editSheetVisible.value = false
        _editFormState.value = EventFormState()
        _editState.value = EditEventUIState.Idle
    }

    fun onTitleChange(value: String) = _editFormState.update { it.copy(title = value) }
    fun onDescriptionChange(value: String) = _editFormState.update { it.copy(description = value) }
    fun onCapacityChange(value: String) = _editFormState.update { it.copy(capacity = value) }
    fun onLocationChange(value: String?) = _editFormState.update { it.copy(locationOrUrl = value) }
    fun onStartsAtChange(value: Instant) = _editFormState.update { it.copy(startsAt = value) }
    fun onEndAtChange(value: Instant) = _editFormState.update { it.copy(endAt = value) }

    fun onSaveEdit() {
        val currentFormState = _editFormState.value
        if (!currentFormState.isValid) return
        viewModelScope.launch(Dispatchers.IO) {
            _editState.value = EditEventUIState.Saving
            service.updateEvent(
                eventId = eventId, request = PutEventRequest(
                    title = currentFormState.title!!,
                    description = currentFormState.description!!,
                    startsAt = currentFormState.startsAt,
                    endsAt = currentFormState.endAt,
                    capacity = currentFormState.capacityUint!!,
                    locationOrUrl = currentFormState.locationOrUrl,
                )
            ).fold(onSuccess = { response ->
                when (response) {
                    is PutEventResponse.Success -> {
                        _editState.value = EditEventUIState.Success
                        _navEvents.send(EventDetailNavEvent.ShowSnackbar(SnackbarMessage.EventSaved))
                        onEditSheetDismiss()
                        loadDetail()
                        EventsRefreshSignal.emit()
                    }

                    is PutEventResponse.Failure -> _editState.value =
                        EditEventUIState.Error(response.error ?: "Failed to save changes")
                }
            }, onFailure = {
                _editState.value = EditEventUIState.Error(
                    it.message ?: "Unexpected error"
                )
            })
        }
    }

    fun onPublish() {
        viewModelScope.launch(Dispatchers.IO) {
            service.publishEvent(eventId).fold(onSuccess = { response ->
                when (response) {
                    is EventActionResponse.Success -> {
                        _navEvents.send(EventDetailNavEvent.ShowSnackbar(SnackbarMessage.EventPublished))
                        loadDetail()
                        EventsRefreshSignal.emit()
                    }

                    is EventActionResponse.Failure -> _navEvents.send(
                        EventDetailNavEvent.ShowSnackbar(
                            SnackbarMessage.APIError(response.error)
                        )
                    )
                }
            }, onFailure = {
                _navEvents.send(
                    EventDetailNavEvent.ShowSnackbar(
                        SnackbarMessage.APIError(
                            it.message ?: "Unexpected error"
                        )
                    )
                )
            })
        }
    }

    fun onCancelEventClick() {
        _showCancelConfirm.value = true
    }

    fun onCancelEventDismiss() {
        _showCancelConfirm.value = false
    }

    fun onCancelEventConfirm() {
        _showCancelConfirm.value = false
        viewModelScope.launch(Dispatchers.IO) {
            service.cancelEvent(eventId).fold(onSuccess = { response ->
                when (response) {
                    is EventActionResponse.Success -> {
                        EventsRefreshSignal.emit()
                        _navEvents.send(EventDetailNavEvent.ShowSnackbar(SnackbarMessage.EventCancelled))
                        _navEvents.send(EventDetailNavEvent.GoBack)
                    }

                    is EventActionResponse.Failure -> _navEvents.send(
                        EventDetailNavEvent.ShowSnackbar(
                            SnackbarMessage.APIError(response.error)
                        )
                    )
                }
            }, onFailure = {
                _navEvents.send(
                    EventDetailNavEvent.ShowSnackbar(
                        SnackbarMessage.APIError(
                            it.message
                        )
                    )
                )
            })
        }
    }

    fun onViewRegistrations() {
        viewModelScope.launch {
            _navEvents.send(EventDetailNavEvent.GoToRegistrations(eventId))
        }
    }
    //#endregion
}