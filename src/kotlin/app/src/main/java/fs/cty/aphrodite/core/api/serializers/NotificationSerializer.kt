package fs.cty.aphrodite.core.api.serializers

import fs.cty.aphrodite.core.api.models.NotificationDTO
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject

object NotificationSerializer : JsonContentPolymorphicSerializer<NotificationDTO>(
    NotificationDTO::class
) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<NotificationDTO> {
        return when {
            element.jsonObject.containsKey("RegistrationConfirmed") -> NotificationDTO.RegistrationConfirmed.serializer()
            element.jsonObject.containsKey("EventCancelled") -> NotificationDTO.EventCancelled.serializer()
            else -> throw SerializationException("Unknown notification type: $element")
        }
    }
}