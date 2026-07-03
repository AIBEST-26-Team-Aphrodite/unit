@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.registrations.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fs.cty.aphrodite.core.api.services.RegistrationsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

sealed interface RegistrationsNavEvent {
    data class GoToEvent(val eventId: Uuid) : RegistrationsNavEvent
}

@KoinViewModel
class RegistrationsViewModel(
    private val repository: RegistrationsRepository
) : ViewModel() {
    val uiState = repository.myRegistrations
        .map { registrations ->
            if (registrations.isEmpty()) RegistrationsUIState.Empty
            else RegistrationsUIState.Success(registrations)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RegistrationsUIState.Loading
        )

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _navEvents = Channel<RegistrationsNavEvent>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    fun onRefresh() {
        viewModelScope.launch(Dispatchers.IO) {
            _isRefreshing.value = true
            repository.refresh()
            _isRefreshing.value = false
        }
    }

    fun onRegistrationClick(eventId: Uuid) {
        viewModelScope.launch { _navEvents.send(RegistrationsNavEvent.GoToEvent(eventId)) }
    }
}