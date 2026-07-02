package fs.cty.aphrodite.core.ui.elements

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.core.api.models.RegistrationStatus
import fs.cty.aphrodite.core.ui.theme.SuccessGreen

@Composable
fun AphroditeRegistrationChip(status: String) {
    val containerColor = when (status.uppercase()) {
        RegistrationStatus.Confirmed.name.uppercase() -> SuccessGreen
        RegistrationStatus.Waitlisted.name.uppercase() -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val labelColor = when (status.uppercase()) {
        RegistrationStatus.Confirmed.name.uppercase() -> MaterialTheme.colorScheme.onPrimaryContainer
        RegistrationStatus.Waitlisted.name.uppercase() -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = containerColor
    ) {
        Text(
            text = status.lowercase().replaceFirstChar { it.uppercase() },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = labelColor
        )
    }
}