package fs.cty.aphrodite.core.ui.elements

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.api.models.MyRegistrationEntry
import fs.cty.aphrodite.core.api.models.RegistrationStatus
import fs.cty.aphrodite.core.utils.formatDateTime

@Composable
fun AphroditeMyRegistrationCard(
    entry: MyRegistrationEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AphroditeBaseRegistrationCard(
        modifier = if (entry.isActive) modifier.clickable(onClick = onClick) else modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(Modifier.width(8.dp))

            AphroditeRegistrationChip(status = entry.status)
        }

        Text(
            text = stringResource(R.string.event_starts, entry.startsAt.formatDateTime()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (entry.status == RegistrationStatus.Waitlisted.name.uppercase() && entry.waitlistPosition != null) {
            Text(
                text = stringResource(R.string.waitlist_position, entry.waitlistPosition),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}