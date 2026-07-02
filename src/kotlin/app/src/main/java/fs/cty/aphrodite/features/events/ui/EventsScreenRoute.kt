package fs.cty.aphrodite.features.events.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.navigation.LocalFABController
import fs.cty.aphrodite.core.navigation.LocalNavigator
import fs.cty.aphrodite.core.navigation.LocalSession
import fs.cty.aphrodite.core.navigation.Screen
import fs.cty.aphrodite.core.utils.FABConfig
import fs.cty.aphrodite.features.events.data.EventsNavEvent
import fs.cty.aphrodite.features.events.data.EventsViewModel
import org.koin.compose.viewmodel.koinViewModel
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
@Composable
fun EventsScreenRoute(
    modifier: Modifier = Modifier,
    eventsViewModel: EventsViewModel = koinViewModel(),
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val session = LocalSession.current
    val navigator = LocalNavigator.current
    val fabController = LocalFABController.current

    val uiState by eventsViewModel.uiState.collectAsStateWithLifecycle()
    val sheetVisible by eventsViewModel.sheetVisible.collectAsStateWithLifecycle()
    val formState by eventsViewModel.formState.collectAsStateWithLifecycle()
    val createEventState by eventsViewModel.createEventState.collectAsStateWithLifecycle()

    val isRefreshing by eventsViewModel.isRefreshing.collectAsStateWithLifecycle()
    val isLoadingMore by eventsViewModel.isLoadingMore.collectAsStateWithLifecycle()
    val isOrganizer = session.isOrganizer

    LaunchedEffect(eventsViewModel.navEvents, lifecycleOwner) {
        eventsViewModel.navEvents
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .collect { event ->
                when (event) {
                    is EventsNavEvent.GoToEvent -> navigator.goTo(Screen.EventDetail(event.eventId))
                }
            }
    }

    DisposableEffect(isOrganizer) {
        if (isOrganizer) {
            fabController.show(
                FABConfig(
                    icon = R.drawable.ic_round_event_add,
                    contentDescription = R.string.create_event,
                    onClick = eventsViewModel::onCreateClick
                )
            )
        }

        onDispose {
            fabController.hide()
        }
    }

    EventsScreen(
        uiState = uiState,
        isOrganizer = session.isOrganizer,
        sheetVisible = sheetVisible,
        formState = formState,
        createEventState = createEventState,
        isRefreshing = isRefreshing,
        isLoadingMore = isLoadingMore,
        onLoadMore = eventsViewModel::loadMore,
        onRefresh = eventsViewModel::onRefresh,
        onEventClick = eventsViewModel::onEventClick,
        onSheetDismiss = eventsViewModel::onSheetDismiss,
        onTitleChange = eventsViewModel::onTitleChange,
        onDescriptionChange = eventsViewModel::onDescriptionChange,
        onCapacityChange = eventsViewModel::onCapacityChange,
        onLocationChange = eventsViewModel::onLocationChange,
        onStartsAtChange = eventsViewModel::onStartsAtChange,
        onEndsAtChange = eventsViewModel::onEndAtChange,
        onSaveDraft = eventsViewModel::onSaveDraft,
        onPublish = eventsViewModel::onPublish,
        onRetry = eventsViewModel::loadEvents,
        modifier = modifier,
    )
}