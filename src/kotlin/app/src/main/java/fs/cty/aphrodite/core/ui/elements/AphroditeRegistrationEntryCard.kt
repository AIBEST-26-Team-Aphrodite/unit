package fs.cty.aphrodite.core.ui.elements

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.api.models.RegistrationEntry
import fs.cty.aphrodite.core.utils.formatDateTime

@Composable
fun AphroditeRegistrationEntryCard(
    entry: RegistrationEntry,
    modifier: Modifier = Modifier
) {
    AphroditeBaseRegistrationCard(modifier = modifier) {
        Text(
            text = entry.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = entry.email,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = stringResource(R.string.registered_at, entry.createdAt.formatDateTime()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}