@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.registrations.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.ui.elements.AphroditeMyRegistrationCard
import fs.cty.aphrodite.features.registrations.data.RegistrationsUIState
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Composable
fun RegistrationsScreen(
    uiState: RegistrationsUIState,
    isRefreshing: Boolean,
    onRegistrationClick: (Uuid) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        when (uiState) {
            is RegistrationsUIState.Loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            is RegistrationsUIState.Empty -> {
                Text(
                    text = stringResource(R.string.registrations_empty),
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            is RegistrationsUIState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        uiState.registrations,
                        key = { registration -> registration.id }) { entry ->
                        AphroditeMyRegistrationCard(
                            entry = entry,
                            onClick = { onRegistrationClick(entry.eventId) }
                        )
                    }
                }
            }

            is RegistrationsUIState.Error -> {
                Text(
                    text = uiState.message,
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}