package fs.cty.aphrodite.features.events.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.ui.elements.EventMetaRow
import fs.cty.aphrodite.core.utils.formatDateTime
import kotlin.time.Instant

@Composable
fun EventPreview(
    title: String?,
    description: String?,
    startsAt: Instant,
    endsAt: Instant,
    capacity: UInt,
    locationOrUrl: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer,
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.student_preview_banner),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Text(
            text = title.takeUnless { it.isNullOrBlank() }
                ?: stringResource(R.string.untitled),
            style = MaterialTheme.typography.headlineSmall,
        )

        Text(
            text = description.takeUnless { it.isNullOrBlank() }
                ?: stringResource(R.string.no_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        EventMetaRow(
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_round_calendar),
                    contentDescription = stringResource(R.string.date_and_time),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            label = stringResource(R.string.date_and_time),
            value = stringResource(
                R.string.date_range,
                startsAt.formatDateTime(),
                endsAt.formatDateTime()
            )
        )

        EventMetaRow(
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_round_people),
                    contentDescription = stringResource(R.string.capacity),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            label = stringResource(R.string.capacity),
            value = stringResource(R.string.capacity_value, capacity.toLong())
        )

        if (!locationOrUrl.isNullOrBlank()) {
            EventMetaRow(
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_round_location),
                        contentDescription = stringResource(R.string.location),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                label = stringResource(R.string.location),
                value = locationOrUrl
            )
        }

        Button(
            onClick = {},
            enabled = false,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.register))
        }
    }
}