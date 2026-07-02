@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.registrations.ui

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
import fs.cty.aphrodite.core.api.models.MyRegistrationEntry
import fs.cty.aphrodite.core.ui.elements.AphroditeButton
import fs.cty.aphrodite.core.ui.elements.AphroditeMyRegistrationCard
import fs.cty.aphrodite.core.ui.elements.LoadingMoreFooter
import fs.cty.aphrodite.features.registrations.data.RegistrationsUIState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Composable
fun RegistrationsScreen(
    uiState: RegistrationsUIState,
    isRefreshing: Boolean,
    isLoadingMore: Boolean,
    onRegistrationClick: (Uuid) -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize()
    ) {
        when (uiState) {
            is RegistrationsUIState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is RegistrationsUIState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    AphroditeButton(
                        onClick = onRetry,
                        enabled = true,
                        isLoading = false,
                        label = stringResource(R.string.retry)
                    )
                }
            }

            is RegistrationsUIState.Success -> {
                if (uiState.registrations.isEmpty()) {
                    Text(
                        text = stringResource(R.string.registrations_empty),
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    RegistrationsList(
                        registrations = uiState.registrations,
                        isLoadingMore = isLoadingMore,
                        onRegistrationClick = onRegistrationClick,
                        onLoadMore = onLoadMore
                    )
                }
            }
        }
    }
}

@Composable
private fun RegistrationsList(
    registrations: List<MyRegistrationEntry>,
    isLoadingMore: Boolean,
    onRegistrationClick: (Uuid) -> Unit,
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
        items(registrations, key = { registration -> registration.id }) { entry ->
            AphroditeMyRegistrationCard(
                entry = entry,
                onClick = { onRegistrationClick(entry.eventId) }
            )
        }

        if (isLoadingMore) item { LoadingMoreFooter() }
    }
}