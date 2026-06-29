package fs.cty.aphrodite.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object Auth : Screen

    @Serializable
    data object Events : Screen

    @Serializable
    data object Registrations : Screen

    @Serializable
    data object Account : Screen

    @Serializable
    data class EventDetail(val eventId: Uuid) : Screen

    @Serializable
    data class EventRegistrations(val eventId: Uuid) : Screen
}