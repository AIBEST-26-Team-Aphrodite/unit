package fs.cty.aphrodite.features.events.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.ui.elements.AphroditeButton
import fs.cty.aphrodite.core.ui.elements.AphroditeEventCard
import fs.cty.aphrodite.features.events.data.CreateEventUIState
import fs.cty.aphrodite.features.events.data.EventFormState
import fs.cty.aphrodite.features.events.data.EventsUIState
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class, ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    uiState: EventsUIState,
    isOrganizer: Boolean,
    sheetVisible: Boolean,
    formState: EventFormState,
    createEventState: CreateEventUIState,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onEventClick: (Uuid) -> Unit,
    onSheetDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onLocationChange: (String?) -> Unit,
    onStartsAtChange: (Instant) -> Unit,
    onEndsAtChange: (Instant) -> Unit,
    onSaveDraft: () -> Unit,
    onPublish: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PullToRefreshBox(
        modifier = modifier.fillMaxSize(),
        isRefreshing = isRefreshing,
        onRefresh = onRefresh
    ) {
        when (uiState) {
            is EventsUIState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is EventsUIState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center),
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
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(uiState.events, key = { event -> event.id }) { event ->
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

        if (sheetVisible) {
            CreateEventSheet(
                formState = formState,
                createEventState = createEventState,
                onDismiss = onSheetDismiss,
                onTitleChange = onTitleChange,
                onDescriptionChange = onDescriptionChange,
                onCapacityChange = onCapacityChange,
                onLocationChange = onLocationChange,
                onStartsAtChange = onStartsAtChange,
                onEndAtChange = onEndsAtChange,
                onSaveDraft = onSaveDraft,
                onPublish = onPublish,
            )
        }
    }
}