package fs.cty.aphrodite.core.api.models

import fs.cty.aphrodite.core.api.serializers.NotificationSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable(with = NotificationSerializer::class)
sealed class NotificationDTO {
    @Serializable
    data class RegistrationConfirmed(
        @SerialName("RegistrationConfirmed") val message: String
    ) : NotificationDTO()

    @Serializable
    data class EventCancelled(
        @SerialName("EventCancelled") val message: String
    ) : NotificationDTO()
}