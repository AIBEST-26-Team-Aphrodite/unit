package fs.cty.aphrodite.features.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    counter: Int,
    onIncrement: () -> Unit,
    onSendNotification: (Int) -> Unit,
    onDismissNotification: (Int) -> Unit,
    onNotificationIdChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val notificationIdState = remember { mutableStateOf("") }

    // Sync UI local state back to route if needed, or handle locally
    LaunchedEffect(notificationIdState.value) {
        onNotificationIdChanged(notificationIdState.value.toIntOrNull() ?: 0)
    }

    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Count: $counter", style = MaterialTheme.typography.headlineMedium)

            Button(onClick = onIncrement) { Text("Increment") }

            Button(onClick = {
                onSendNotification(notificationIdState.value.toIntOrNull() ?: 0)
            }) { Text("Send / Update Notification") }

            OutlinedButton(onClick = {
                onDismissNotification(notificationIdState.value.toIntOrNull() ?: 0)
            }) { Text("Dismiss Notification") }

            OutlinedTextField(
                value = notificationIdState.value,
                onValueChange = { notificationIdState.value = it },
                label = { Text("Notification ID") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        counter = 5,
        onIncrement = {},
        onSendNotification = {},
        onDismissNotification = {},
        onNotificationIdChanged = {}
    )
}