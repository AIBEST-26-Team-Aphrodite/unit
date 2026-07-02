package fs.cty.aphrodite.features.eventregistrations.data

import fs.cty.aphrodite.core.api.models.RegistrationEntry

sealed interface RegistrationListUIState {
    data object Loading : RegistrationListUIState
    data class Success(val entries: List<RegistrationEntry>) : RegistrationListUIState
    data class Error(val message: String) : RegistrationListUIState
}

data class EventRegistrationsUIState(
    val confirmed: RegistrationListUIState = RegistrationListUIState.Loading,
    val waitlisted: RegistrationListUIState = RegistrationListUIState.Loading,
    val isRefreshing: Boolean = false,
    val isLoadingMoreConfirmed: Boolean = false,
    val isLoadingMoreWaitlisted: Boolean = false
)