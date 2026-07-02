package fs.cty.aphrodite.features.eventregistrations.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fs.cty.aphrodite.features.eventregistrations.data.EventRegistrationsViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Composable
fun EventRegistrationsScreenRoute(
    eventId: Uuid,
    modifier: Modifier = Modifier
) {
    val eventRegistrationsViewModel: EventRegistrationsViewModel =
        koinViewModel { parametersOf(eventId) }

    val uiState by eventRegistrationsViewModel.uiState.collectAsStateWithLifecycle()

    EventRegistrationsScreen(
        uiState = uiState,
        onLoadMoreConfirmed = eventRegistrationsViewModel::loadMoreConfirmed,
        onLoadMoreWaitlisted = eventRegistrationsViewModel::loadMoreWaitlisted,
        onRefresh = eventRegistrationsViewModel::onRefresh,
        modifier = modifier
    )
}