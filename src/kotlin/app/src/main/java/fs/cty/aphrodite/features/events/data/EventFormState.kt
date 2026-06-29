package fs.cty.aphrodite.features.events.data

import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

data class EventFormState(
    val title: String? = null,
    val description: String? = null,
    val startsAt: Instant = Clock.System.now(),
    val endAt: Instant = Clock.System.now() + 24.hours,
    val capacity: String? = null,
    val locationOrUrl: String? = null
) {
    val capacityUint = capacity?.toUIntOrNull()

    val isTitleMissing = title.isNullOrBlank()
    val isDescriptionMissing = description.isNullOrBlank()
    val isCapacityMissing = capacity.isNullOrBlank()
    val isCapacityInvalid = !isCapacityMissing && capacityUint == null
    val isCapacityTooLow = capacityUint != null && capacityUint < 1u
    val isDateRangeInvalid = endAt <= startsAt

    val isValid: Boolean
        get() =
            !isTitleMissing && !isDescriptionMissing &&
                    !isCapacityMissing && !isCapacityInvalid &&
                    !isCapacityTooLow && !isDateRangeInvalid
}
