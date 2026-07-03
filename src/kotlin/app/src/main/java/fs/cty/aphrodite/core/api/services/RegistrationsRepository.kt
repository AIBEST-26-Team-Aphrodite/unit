package fs.cty.aphrodite.core.api.services

import fs.cty.aphrodite.core.api.models.GetMyRegistrationsResponse
import fs.cty.aphrodite.core.api.models.MyRegistrationEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.annotation.Single
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Single
class RegistrationsRepository(private val service: CRUDService) {
    private val _myRegistrations = MutableStateFlow<List<MyRegistrationEntry>>(emptyList())
    val myRegistrations = _myRegistrations.asStateFlow()

    suspend fun refresh() {
        val all = mutableListOf<MyRegistrationEntry>()
        var page = 1
        while (true) {
            val result = service.getMyRegistrations(page = page, perPage = 20).getOrNull() ?: break
            if (result is GetMyRegistrationsResponse.Failure) return
            all += (result as GetMyRegistrationsResponse.Success).registrations
            if (result.registrations.size < 20) break
            page++
        }
        _myRegistrations.value = all
    }

    fun findActiveByEventId(eventId: Uuid): MyRegistrationEntry? =
        _myRegistrations.value.find { it.eventId == eventId && it.isActive }
}