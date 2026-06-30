package fs.cty.aphrodite.core.ui.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fs.cty.aphrodite.R

@Composable
fun PasswordRequirement(
    text: String,
    satisfied: Boolean
) {
    val (icon, color) = if (satisfied) Pair(painterResource(R.drawable.ic_round_checkmark), Color.White)
    else Pair(painterResource(R.drawable.ic_round_x), Color(0xFF666666)) // TODO: extract color into a reusable XML/Compose value
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Text(text = text, color = color, fontSize = 13.sp)
    }
}
