@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.registrations.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fs.cty.aphrodite.core.api.models.GetMyRegistrationsResponse
import fs.cty.aphrodite.core.api.models.MyRegistrationEntry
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

sealed interface RegistrationsNavEvent {
    data class GoToEvent(val eventId: Uuid) : RegistrationsNavEvent
}

@KoinViewModel
class RegistrationsViewModel(
    private val service: CRUDService
) : ViewModel() {
    private val perPage = 20
    private var currentPage = 1
    private var hasReachedEnd = false
    private val _registrations = MutableStateFlow<List<MyRegistrationEntry>>(emptyList())

    private val _uiState = MutableStateFlow<RegistrationsUIState>(RegistrationsUIState.Loading)
    val uiState = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore = _isLoadingMore.asStateFlow()

    private val _navEvents = Channel<RegistrationsNavEvent>(Channel.BUFFERED)
    val navEvents = _navEvents.receiveAsFlow()

    init {
        loadRegistrations()
    }

    private suspend fun fetchRegistrations() {
        service.getMyRegistrations(page = 1, perPage = perPage).fold(
            onSuccess = { response ->
                when (response) {
                    is GetMyRegistrationsResponse.Success -> {
                        _registrations.value = response.registrations
                        hasReachedEnd = response.registrations.size < perPage
                        _uiState.value = RegistrationsUIState.Success(response.registrations)
                    }

                    is GetMyRegistrationsResponse.Failure -> _uiState.value =
                        RegistrationsUIState.Error(
                            response.error ?: "Failed to load registrations"
                        )
                }
            },
            onFailure = {
                _uiState.value = RegistrationsUIState.Error(it.message ?: "Unexpected error")
            }
        )
    }

    fun loadRegistrations() {
        currentPage = 1
        hasReachedEnd = false
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.value = RegistrationsUIState.Loading
            fetchRegistrations()
        }
    }

    fun loadMore() {
        if (hasReachedEnd || _isLoadingMore.value) return
        viewModelScope.launch(Dispatchers.IO) {
            _isLoadingMore.value = true
            currentPage++
            service.getMyRegistrations(page = currentPage, perPage = perPage).fold(
                onSuccess = { response ->
                    when (response) {
                        is GetMyRegistrationsResponse.Success -> {
                            hasReachedEnd = response.registrations.size < perPage
                            _registrations.value += response.registrations
                            _uiState.value = RegistrationsUIState.Success(_registrations.value)
                        }

                        is GetMyRegistrationsResponse.Failure -> currentPage--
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
            fetchRegistrations()
            _isRefreshing.value = false
        }
    }

    fun onRegistrationClick(eventId: Uuid) {
        viewModelScope.launch { _navEvents.send(RegistrationsNavEvent.GoToEvent(eventId)) }
    }
}