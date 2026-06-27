package fs.cty.aphrodite.features.events.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fs.cty.aphrodite.core.navigation.LocalNavigator
import fs.cty.aphrodite.core.navigation.LocalSession
import fs.cty.aphrodite.core.navigation.Screen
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
    val session = LocalSession.current
    val navigator = LocalNavigator.current
    val uiState by eventsViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        eventsViewModel.navEvents.collect { event ->
            when (event) {
                is EventsNavEvent.GoToEvent -> navigator.goTo(Screen.Registrations)//navigator.goTo(EventDetail(event.eventId))
                is EventsNavEvent.GoToCreate -> navigator.goTo(Screen.Account)//navigator.goTo(CreateEvent)
            }
        }
    }

    EventsScreen(
        uiState = uiState,
        isOrganizer = session.isOrganizer,
        onEventClick = eventsViewModel::onEventClick,
        onCreateClick = eventsViewModel::onCreateClick,
        onRetry = eventsViewModel::loadEvents,
        modifier = modifier,
    )
}