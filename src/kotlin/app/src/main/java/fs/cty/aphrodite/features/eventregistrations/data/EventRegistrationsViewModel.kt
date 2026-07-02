@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.eventregistrations.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fs.cty.aphrodite.core.api.models.GetRegistrationsResponse
import fs.cty.aphrodite.core.api.models.RegistrationEntry
import fs.cty.aphrodite.core.api.services.CRUDService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@KoinViewModel
class EventRegistrationsViewModel(
    private val service: CRUDService,
    @InjectedParam private val eventId: Uuid
) : ViewModel() {
    private val perPage = 20

    private var confirmedPage = 1
    private var confirmedEnd = false
    private val confirmedEntries = MutableStateFlow<List<RegistrationEntry>>(emptyList())

    private var waitlistedPage = 1
    private var waitlistedEnd = false
    private val waitlistedEntries = MutableStateFlow<List<RegistrationEntry>>(emptyList())

    private val _uiState = MutableStateFlow(EventRegistrationsUIState())
    val uiState = _uiState.asStateFlow()

    init {
        loadBoth()
    }

    private fun loadBoth() {
        confirmedPage = 1
        confirmedEnd = false
        waitlistedPage = 1
        waitlistedEnd = false
        viewModelScope.launch(Dispatchers.IO) {
            val confirmedDeferred = async {
                service.getEventRegistrations(eventId, page = 1, perPage = perPage)
            }
            val waitlistDeferred = async {
                service.getEventWaitlist(eventId, page = 1, perPage = perPage)
            }

            val confirmedResult = confirmedDeferred.await()
            val waitlistResult = waitlistDeferred.await()

            confirmedResult.fold(
                onSuccess = { response ->
                    when (response) {
                        is GetRegistrationsResponse.Success -> {
                            confirmedEntries.value = response.registrations
                            confirmedEnd = response.registrations.size < perPage
                            _uiState.update {
                                it.copy(
                                    confirmed = RegistrationListUIState.Success(
                                        confirmedEntries.value
                                    )
                                )
                            }
                        }

                        is GetRegistrationsResponse.Failure -> _uiState.update {
                            it.copy(
                                confirmed = RegistrationListUIState.Error(
                                    response.error ?: "Failed to load confirmed registrations"
                                )
                            )
                        }
                    }
                },
                onFailure = {
                    _uiState.update { state ->
                        state.copy(
                            confirmed = RegistrationListUIState.Error(
                                it.message ?: "Unexpected error while loading confirmed"
                            )
                        )
                    }
                }
            )

            waitlistResult.fold(
                onSuccess = { response ->
                    when (response) {
                        is GetRegistrationsResponse.Success -> {
                            waitlistedEntries.value = response.registrations
                            waitlistedEnd = response.registrations.size < perPage
                            _uiState.update {
                                it.copy(
                                    waitlisted = RegistrationListUIState.Success(
                                        waitlistedEntries.value
                                    )
                                )
                            }
                        }

                        is GetRegistrationsResponse.Failure -> _uiState.update {
                            it.copy(
                                waitlisted = RegistrationListUIState.Error(
                                    response.error ?: "Failed to load waitlisted registrations"
                                )
                            )
                        }
                    }
                },
                onFailure = {
                    _uiState.update { state ->
                        state.copy(
                            waitlisted = RegistrationListUIState.Error(
                                it.message ?: "Unexpected error while loading waitlisted"
                            )
                        )
                    }
                }
            )
        }
    }

    fun onRefresh() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isRefreshing = true) }
            loadBoth()
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun loadMoreConfirmed() {
        if (confirmedEnd || _uiState.value.isLoadingMoreConfirmed) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoadingMoreConfirmed = true) }
            confirmedPage++
            service.getEventRegistrations(eventId, page = confirmedPage, perPage = perPage).fold(
                onSuccess = { response ->
                    when (response) {
                        is GetRegistrationsResponse.Success -> {
                            confirmedEnd = response.registrations.size < perPage
                            confirmedEntries.value += response.registrations
                            _uiState.update {
                                it.copy(confirmed = RegistrationListUIState.Success(confirmedEntries.value))
                            }
                        }

                        is GetRegistrationsResponse.Failure -> confirmedPage--
                    }
                },
                onFailure = { confirmedPage-- }
            )
            _uiState.update { it.copy(isLoadingMoreConfirmed = false) }
        }
    }

    fun loadMoreWaitlisted() {
        if (waitlistedEnd || _uiState.value.isLoadingMoreWaitlisted) return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoadingMoreWaitlisted = true) }
            waitlistedPage++
            service.getEventWaitlist(eventId, page = waitlistedPage, perPage = perPage).fold(
                onSuccess = { response ->
                    when (response) {
                        is GetRegistrationsResponse.Success -> {
                            waitlistedEnd = response.registrations.size < perPage
                            waitlistedEntries.value += response.registrations
                            _uiState.update {
                                it.copy(
                                    waitlisted = RegistrationListUIState.Success(
                                        waitlistedEntries.value
                                    )
                                )
                            }
                        }

                        is GetRegistrationsResponse.Failure -> waitlistedPage--
                    }
                },
                onFailure = { waitlistedPage-- }
            )
            _uiState.update { it.copy(isLoadingMoreWaitlisted = false) }
        }
    }
}