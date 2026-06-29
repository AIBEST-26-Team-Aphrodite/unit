package fs.cty.aphrodite.core.ui.elements

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.core.ui.theme.SuccessGreen

// TODO: ask the backend guys for proper enum status values

@Composable
fun EventStatusChip(status: String) {
    val containerColor = when (status.uppercase()) {
        "DRAFT" -> MaterialTheme.colorScheme.secondaryContainer
        "PUBLISHED" -> SuccessGreen
        "CANCELLED" -> MaterialTheme.colorScheme.errorContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val labelColor = when (status.uppercase()) {
        "DRAFT" -> MaterialTheme.colorScheme.onSecondaryContainer
        "PUBLISHED" -> MaterialTheme.colorScheme.onPrimaryContainer
        "CANCELLED" -> MaterialTheme.colorScheme.onErrorContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = containerColor,
    ) {
        Text(
            text = status.lowercase().replaceFirstChar { it.uppercase() },
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = labelColor
        )
    }
}