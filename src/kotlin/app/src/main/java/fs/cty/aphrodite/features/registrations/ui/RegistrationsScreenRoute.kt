package fs.cty.aphrodite.features.registrations.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import fs.cty.aphrodite.core.navigation.LocalNavigator
import fs.cty.aphrodite.core.navigation.Screen
import fs.cty.aphrodite.features.registrations.data.RegistrationsNavEvent
import fs.cty.aphrodite.features.registrations.data.RegistrationsViewModel
import org.koin.androidx.compose.koinViewModel
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
@Composable
fun RegistrationsScreenRoute(
    modifier: Modifier = Modifier,
    registrationsViewModel: RegistrationsViewModel = koinViewModel()
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val navigator = LocalNavigator.current

    val uiState by registrationsViewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by registrationsViewModel.isRefreshing.collectAsStateWithLifecycle()
    val isLoadingMore by registrationsViewModel.isLoadingMore.collectAsStateWithLifecycle()

    LaunchedEffect(registrationsViewModel.navEvents, lifecycleOwner) {
        registrationsViewModel.navEvents
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .collect { event ->
                when (event) {
                    is RegistrationsNavEvent.GoToEvent -> navigator.goTo(Screen.EventDetail(event.eventId))
                }
            }
    }

    RegistrationsScreen(
        uiState = uiState,
        isRefreshing = isRefreshing,
        isLoadingMore = isLoadingMore,
        onRegistrationClick = registrationsViewModel::onRegistrationClick,
        onLoadMore = registrationsViewModel::loadMore,
        onRefresh = registrationsViewModel::onRefresh,
        onRetry = registrationsViewModel::loadRegistrations,
        modifier = modifier,
    )
}