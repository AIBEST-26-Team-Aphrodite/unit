package fs.cty.aphrodite.features.registrations.data

import fs.cty.aphrodite.core.api.models.MyRegistrationEntry

sealed interface RegistrationsUIState {
    data object Loading : RegistrationsUIState
    data object Empty : RegistrationsUIState
    data class Success(val registrations: List<MyRegistrationEntry>) : RegistrationsUIState
    data class Error(val message: String) : RegistrationsUIState
}