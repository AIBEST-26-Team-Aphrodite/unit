@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.events.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.api.models.EventSummary
import fs.cty.aphrodite.core.ui.elements.AphroditeButton
import fs.cty.aphrodite.core.ui.elements.AphroditeEventCard
import fs.cty.aphrodite.core.ui.elements.LoadingMoreFooter
import fs.cty.aphrodite.features.events.data.CreateEventUIState
import fs.cty.aphrodite.features.events.data.EventFormState
import fs.cty.aphrodite.features.events.data.EventsUIState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    uiState: EventsUIState,
    isOrganizer: Boolean,
    sheetVisible: Boolean,
    formState: EventFormState,
    createEventState: CreateEventUIState,
    isRefreshing: Boolean,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit,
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
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    EventsList(
                        events = uiState.events,
                        isOrganizer = isOrganizer,
                        isLoadingMore = isLoadingMore,
                        onEventClick = onEventClick,
                        onLoadMore = onLoadMore
                    )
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

@Composable
private fun EventsList(
    events: List<EventSummary>,
    isOrganizer: Boolean,
    isLoadingMore: Boolean,
    onEventClick: (Uuid) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            val lastVisible =
                listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
            val total = listState.layoutInfo.totalItemsCount
            lastVisible != null && total > 0 && lastVisible >= total - 3
        }
            .distinctUntilChanged()
            .filter { it }
            .collect { onLoadMore() }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(events, key = { event -> event.id }) { event ->
            AphroditeEventCard(
                event = event,
                isOrganizer = isOrganizer,
                onClick = { onEventClick(event.id) }
            )
        }

        if (isLoadingMore) item { LoadingMoreFooter() }
    }
}