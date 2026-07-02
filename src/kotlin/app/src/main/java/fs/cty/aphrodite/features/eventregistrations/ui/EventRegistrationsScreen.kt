@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.eventregistrations.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.api.models.RegistrationEntry
import fs.cty.aphrodite.core.ui.elements.AphroditeRegistrationEntryCard
import fs.cty.aphrodite.core.ui.elements.LoadingMoreFooter
import fs.cty.aphrodite.features.eventregistrations.data.EventRegistrationsUIState
import fs.cty.aphrodite.features.eventregistrations.data.RegistrationListUIState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlin.uuid.ExperimentalUuidApi

@Composable
fun EventRegistrationsScreen(
    uiState: EventRegistrationsUIState,
    onLoadMoreConfirmed: () -> Unit,
    onLoadMoreWaitlisted: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.confirmed),
        stringResource(R.string.waitlisted)
    )

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(text = title) }
                    )
                }
            }

            when (selectedTab) {
                0 -> RegistrationTabContent(
                    state = uiState.confirmed,
                    isLoadingMore = uiState.isLoadingMoreConfirmed,
                    emptyText = stringResource(R.string.confirmed_empty),
                    onLoadMore = onLoadMoreConfirmed
                )
                1 -> RegistrationTabContent(
                    state = uiState.waitlisted,
                    isLoadingMore = uiState.isLoadingMoreWaitlisted,
                    emptyText = stringResource(R.string.waitlisted_empty),
                    onLoadMore = onLoadMoreWaitlisted
                )
            }
        }
    }
}

@Composable
private fun RegistrationTabContent(
    state: RegistrationListUIState,
    isLoadingMore: Boolean,
    emptyText: String,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (state) {
            is RegistrationListUIState.Loading -> CircularProgressIndicator(
                modifier = Modifier.align(
                    Alignment.Center
                )
            )

            is RegistrationListUIState.Error -> {
                Text(
                    text = state.message,
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            is RegistrationListUIState.Success -> {
                if (state.entries.isEmpty()) {
                    Text(
                        text = emptyText,
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    RegistrationEntriesList(
                        registrations = state.entries,
                        isLoadingMore = isLoadingMore,
                        onLoadMore = onLoadMore,
                    )
                }
            }
        }
    }
}

@Composable
private fun RegistrationEntriesList(
    registrations: List<RegistrationEntry>,
    isLoadingMore: Boolean,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(registrations, key = { registration -> registration.registrationId }) { entry ->
            AphroditeRegistrationEntryCard(entry = entry)
        }
        if (isLoadingMore) item { LoadingMoreFooter() }
    }
}