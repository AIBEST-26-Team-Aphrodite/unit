package fs.cty.aphrodite.core.api.services

import fs.cty.aphrodite.core.api.models.DeleteRegistrationResponse
import fs.cty.aphrodite.core.api.models.EventActionResponse
import fs.cty.aphrodite.core.api.models.GetEventDetailResponse
import fs.cty.aphrodite.core.api.models.GetEventsResponse
import fs.cty.aphrodite.core.api.models.GetMyRegistrationsResponse
import fs.cty.aphrodite.core.api.models.GetRegistrationsResponse
import fs.cty.aphrodite.core.api.models.GetUserResponse
import fs.cty.aphrodite.core.api.models.PostEventsRequest
import fs.cty.aphrodite.core.api.models.PostEventsResponse
import fs.cty.aphrodite.core.api.models.PostRegistrationResponse
import fs.cty.aphrodite.core.api.models.PutEventRequest
import fs.cty.aphrodite.core.api.models.PutEventResponse
import fs.cty.aphrodite.core.api.models.PutUserRequest
import fs.cty.aphrodite.core.api.models.PutUserResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.parameter
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.util.reflect.TypeInfo
import io.ktor.util.reflect.typeInfo
import org.koin.core.annotation.Single
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Single
class CRUDService(
    private val client: HttpClient
) {
    companion object {
        private const val CRUD_BASE_URL = "https://unit.ate6.org/crud"
    }

    // #region Events
    suspend fun getEvents(page: Int = 1, perPage: Int = 20): Result<GetEventsResponse> =
        execute(
            "$CRUD_BASE_URL/events",
            HttpMethod.Get
        ) {
            parameter("page", page)
            parameter("per_page", perPage)
        }

    suspend fun createEvent(request: PostEventsRequest): Result<PostEventsResponse> =
        execute("$CRUD_BASE_URL/events", HttpMethod.Post, request)

    suspend fun getEvent(eventId: Uuid): Result<GetEventDetailResponse> =
        execute("$CRUD_BASE_URL/events/$eventId", HttpMethod.Get)

    suspend fun updateEvent(eventId: Uuid, request: PutEventRequest): Result<PutEventResponse> =
        execute("$CRUD_BASE_URL/events/$eventId", HttpMethod.Put, request)

    suspend fun publishEvent(eventId: Uuid): Result<EventActionResponse> =
        execute("$CRUD_BASE_URL/events/$eventId/publish", HttpMethod.Post)

    suspend fun cancelEvent(eventId: Uuid): Result<EventActionResponse> =
        execute("$CRUD_BASE_URL/events/$eventId/cancel", HttpMethod.Post)
    // #endregion

    // #region Registrations
    suspend fun registerForEvent(eventId: Uuid): Result<PostRegistrationResponse> =
        execute("$CRUD_BASE_URL/events/$eventId/registrations", HttpMethod.Post)

    suspend fun getEventRegistrations(
        eventId: Uuid,
        page: Int = 1,
        perPage: Int = 20
    ): Result<GetRegistrationsResponse> =
        execute(
            "$CRUD_BASE_URL/events/$eventId/registrations",
            HttpMethod.Get
        ) {
            parameter("page", page)
            parameter("per_page", perPage)
        }

    suspend fun getEventWaitlist(
        eventId: Uuid,
        page: Int = 1,
        perPage: Int = 20
    ): Result<GetRegistrationsResponse> =
        execute(
            "$CRUD_BASE_URL/events/$eventId/waitlist",
            HttpMethod.Get
        ) {
            parameter("page", page)
            parameter("per_page", perPage)
        }

    suspend fun getMyRegistrations(
        page: Int = 1,
        perPage: Int = 20
    ): Result<GetMyRegistrationsResponse> =
        execute(
            "$CRUD_BASE_URL/registrations/me",
            HttpMethod.Get
        ) {
            parameter("page", page)
            parameter("per_page", perPage)
        }

    suspend fun cancelRegistration(registrationId: Uuid): Result<DeleteRegistrationResponse> =
        execute("$CRUD_BASE_URL/registrations/$registrationId", HttpMethod.Delete)
    // #endregion

    // #region Users
    suspend fun getMe(): Result<GetUserResponse> =
        execute("$CRUD_BASE_URL/users/me", HttpMethod.Get)

    suspend fun updateMe(request: PutUserRequest): Result<PutUserResponse> =
        execute("$CRUD_BASE_URL/users/me", HttpMethod.Put, request)
    // #endregion

    // #region Polymorphic Core Engine
    private suspend inline fun <reified Response : Any> execute(
        url: String,
        httpMethod: HttpMethod,
        bodyRequest: Any? = null,
        block: HttpRequestBuilder.() -> Unit = {}
    ): Result<Response> = runCatching {
        val response = client.request(url) {
            method = httpMethod
            if (bodyRequest != null) {
                contentType(ContentType.Application.Json)
                setBody(bodyRequest)
            }
            block()
        }

        val targetTypeInfo = resolveTargetType<Response>(response.status.isSuccess())

        response.call.body(targetTypeInfo) as Response
    }

    /**
     * Maps the parent sealed class generic token to its exact structural Success/Failure child type.
     */
    private inline fun <reified T : Any> resolveTargetType(isSuccess: Boolean): TypeInfo {
        return if (isSuccess) {
            when (T::class) {
                GetEventsResponse::class -> typeInfo<GetEventsResponse.Success>()
                PostEventsResponse::class -> typeInfo<PostEventsResponse.Success>()
                GetEventDetailResponse::class -> typeInfo<GetEventDetailResponse.Success>()
                PutEventResponse::class -> typeInfo<PutEventResponse.Success>()
                EventActionResponse::class -> typeInfo<EventActionResponse.Success>()
                PostRegistrationResponse::class -> typeInfo<PostRegistrationResponse.Success>()
                GetRegistrationsResponse::class -> typeInfo<GetRegistrationsResponse.Success>()
                GetMyRegistrationsResponse::class -> typeInfo<GetMyRegistrationsResponse.Success>()
                DeleteRegistrationResponse::class -> typeInfo<DeleteRegistrationResponse.Success>()
                GetUserResponse::class -> typeInfo<GetUserResponse.Success>()
                PutUserResponse::class -> typeInfo<PutUserResponse.Success>()
                else -> typeInfo<T>()
            }
        } else {
            when (T::class) {
                GetEventsResponse::class -> typeInfo<GetEventsResponse.Failure>()
                PostEventsResponse::class -> typeInfo<PostEventsResponse.Failure>()
                GetEventDetailResponse::class -> typeInfo<GetEventDetailResponse.Failure>()
                PutEventResponse::class -> typeInfo<PutEventResponse.Failure>()
                EventActionResponse::class -> typeInfo<EventActionResponse.Failure>()
                PostRegistrationResponse::class -> typeInfo<PostRegistrationResponse.Failure>()
                GetRegistrationsResponse::class -> typeInfo<GetRegistrationsResponse.Failure>()
                GetMyRegistrationsResponse::class -> typeInfo<GetMyRegistrationsResponse.Failure>()
                DeleteRegistrationResponse::class -> typeInfo<DeleteRegistrationResponse.Failure>()
                GetUserResponse::class -> typeInfo<GetUserResponse.Failure>()
                PutUserResponse::class -> typeInfo<PutUserResponse.Failure>()
                else -> throw IllegalArgumentException("Unsupported failure mapping path for type: ${T::class.simpleName}")
            }
        }
    }
    // #endregion
}