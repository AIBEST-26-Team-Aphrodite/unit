package fs.cty.aphrodite.features.eventdetail.data

import fs.cty.aphrodite.core.api.models.GetEventDetailResponse
import fs.cty.aphrodite.core.api.models.MyRegistrationEntry

sealed interface EventDetailUIState {
    data object Loading : EventDetailUIState
    data class Success(
        val event: GetEventDetailResponse.Success,
        val myRegistration: MyRegistrationEntry?
    ) : EventDetailUIState

    data class Error(val message: String) : EventDetailUIState
}