package fs.cty.aphrodite.features.events.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.ui.elements.AphroditeButton
import fs.cty.aphrodite.core.ui.elements.AphroditeEventCard
import fs.cty.aphrodite.features.events.data.EventsUIState
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    uiState: EventsUIState,
    isOrganizer: Boolean,
    onEventClick: (Uuid) -> Unit,
    onCreateClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            if (isOrganizer) {
                FloatingActionButton(onClick = onCreateClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_round_event_add),
                        contentDescription = stringResource(R.string.create_event)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState) {
                is EventsUIState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is EventsUIState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(uiState.message, style = MaterialTheme.typography.bodyMedium)
                        AphroditeButton(
                            onClick = onRetry,
                            enabled = true,
                            isLoading = false,
                            label = stringResource(R.string.retry)
                        )
                    }
                }

                is EventsUIState.Success -> {
                    if (uiState.events.isEmpty()) {
                        Text(
                            text = stringResource(if (isOrganizer) R.string.no_events_yet_create_one else R.string.no_events_available),
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.events, key = { it.id }) { event ->
                                AphroditeEventCard(
                                    event = event,
                                    isOrganizer = isOrganizer,
                                    onClick = { onEventClick(event.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}