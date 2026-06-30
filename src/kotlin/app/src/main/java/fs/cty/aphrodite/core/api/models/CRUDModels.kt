@file:OptIn(ExperimentalUuidApi::class)
@file:UseContextualSerialization

package fs.cty.aphrodite.core.api.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseContextualSerialization
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface EmptyResponse

//#region POST /events
@Serializable
data class PostEventsRequest(
    val title: String,
    val description: String,
    @SerialName("starts_at") val startsAt: Instant,
    @SerialName("end_at") val endAt: Instant,
    val capacity: UInt,
    @SerialName("location_or_url") val locationOrUrl: String? = null
)

@Serializable
sealed class PostEventsResponse {
    @Serializable
    data class Success(@SerialName("event_id") val eventId: Uuid) : PostEventsResponse()

    @Serializable
    data class Failure(val error: String? = null) : PostEventsResponse()
}
//#endregion

//#region GET /events
@Serializable
sealed class GetEventsResponse {
    @Serializable
    data class Success(val events: List<EventSummary>) : GetEventsResponse()

    @Serializable
    data class Failure(val error: String? = null) : GetEventsResponse()
}

@Serializable
data class EventSummary(
    val id: Uuid,
    @SerialName("organizer_id") val organizerId: Uuid,
    val title: String,
    val description: String,
    @SerialName("starts_at") val startsAt: Instant,
    @SerialName("ends_at") val endsAt: Instant,
    val capacity: UInt,
    val status: String,
    @SerialName("location_or_url") val locationOrUrl: String? = null,
    @SerialName("created_at") val createdAt: Instant,
    @SerialName("updated_at") val updatedAt: Instant
)
//#endregion

//#region GET /events/{event_id}
@Serializable
sealed class GetEventDetailResponse {
    @Serializable
    data class Success(
        val id: Uuid,
        @SerialName("organizer_id") val organizerId: Uuid,
        val title: String,
        val description: String,
        @SerialName("starts_at") val startsAt: Instant,
        @SerialName("ends_at") val endsAt: Instant,
        val capacity: UInt,
        val status: String,
        @SerialName("location_or_url") val locationOrUrl: String? = null,
        @SerialName("confirmed_count") val confirmedCount: Long? = null,
        @SerialName("waitlist_count") val waitlistCount: Long? = null,
        @SerialName("created_at") val createdAt: Instant,
        @SerialName("updated_at") val updatedAt: Instant,
    ) : GetEventDetailResponse()

    @Serializable
    data class Failure(val error: String? = null) : GetEventDetailResponse()
}
//#endregion

//#region PUT /events/{event_id}
@Serializable
data class PutEventRequest(
    val title: String,
    val description: String,
    @SerialName("starts_at") val startsAt: Instant,
    @SerialName("ends_at") val endsAt: Instant,
    val capacity: UInt,
    @SerialName("location_or_url") val locationOrUrl: String? = null
)

@Serializable
sealed class PutEventResponse : EmptyResponse {
    @Serializable
    data object Success : PutEventResponse()

    @Serializable
    data class Failure(val error: String? = null) : PutEventResponse()
}
//#endregion

//#region POST /events/{event_id}/publish & /cancel
@Serializable
sealed class EventActionResponse : EmptyResponse {
    @Serializable
    data object Success : EventActionResponse()

    @Serializable
    data class Failure(val error: String? = null) : EventActionResponse()
}
//#endregion

//#region POST /events/{event_id}/registrations
@Serializable
sealed class PostRegistrationResponse {
    @Serializable
    data class Success(val status: RegistrationStatus) : PostRegistrationResponse()

    @Serializable
    data class Failure(val error: String? = null) : PostRegistrationResponse()
}

@Serializable
enum class RegistrationStatus { Confirmed, Waitlisted, Cancelled }
//#endregion

//#region GET /events/{event_id}/registrations & /waitlist
@Serializable
sealed class GetRegistrationsResponse {
    @Serializable
    data class Success(val registrations: List<RegistrationEntry>) : GetRegistrationsResponse()

    @Serializable
    data class Failure(val error: String? = null) : GetRegistrationsResponse()
}

@Serializable
data class RegistrationEntry(
    @SerialName("registration_id") val registrationId: Uuid,
    @SerialName("user_id") val userId: Uuid,
    val name: String,
    val email: String,
    @SerialName("created_at") val createdAt: Instant,
)
//#endregion

//#region GET /registrations/me
@Serializable
sealed class GetMyRegistrationsResponse {
    @Serializable
    data class Success(val registrations: List<MyRegistrationEntry>) : GetMyRegistrationsResponse()

    @Serializable
    data class Failure(val error: String? = null) : GetMyRegistrationsResponse()
}

@Serializable
data class MyRegistrationEntry(
    val id: Uuid,
    @SerialName("event_id") val eventId: Uuid,
    val title: String,
    @SerialName("starts_at") val startsAt: Instant,
    val status: String,
    @SerialName("waitlist_position") val waitlistPosition: Long? = null,
    @SerialName("created_at") val createdAt: Instant,
) {
    val isActive = status == RegistrationStatus.Confirmed.name.uppercase() ||
            status == RegistrationStatus.Waitlisted.name.uppercase()
}
//#endregion

//#region DELETE /registrations/{registration_id}
@Serializable
sealed class DeleteRegistrationResponse : EmptyResponse {
    @Serializable
    data object Success : DeleteRegistrationResponse()

    @Serializable
    data class Failure(val error: String? = null) : DeleteRegistrationResponse()
}
//#endregion

//#region GET /users/me
@Serializable
sealed class GetUserResponse {
    @Serializable
    data class Success(
        val id: Uuid,
        val email: String,
        val name: String,
        val roles: List<String>,
    ) : GetUserResponse()

    @Serializable
    data class Failure(val error: String? = null) : GetUserResponse()
}
//#endregion

//#region PUT /users/me
@Serializable
data class PutUserRequest(@SerialName("new_name") val newName: String)

@Serializable
sealed class PutUserResponse : EmptyResponse {
    @Serializable
    data object Success : PutUserResponse()

    @Serializable
    data class Failure(val error: String? = null) : PutUserResponse()
}
//#endregion