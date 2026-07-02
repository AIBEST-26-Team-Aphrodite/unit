package fs.cty.aphrodite.core.utils

import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

fun Instant.formatDateTime(): String {
    val local = toLocalDateTime(TimeZone.currentSystemDefault())
    return "%02d/%02d/%d, %02d:%02d".format(
        local.day, local.month.number, local.year,
        local.hour, local.minute
    )
}