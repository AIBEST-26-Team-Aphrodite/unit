package fs.cty.aphrodite.features.eventdetail.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.flowWithLifecycle
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.navigation.LocalNavigator
import fs.cty.aphrodite.core.navigation.LocalSession
import fs.cty.aphrodite.core.navigation.Screen
import fs.cty.aphrodite.core.utils.SnackbarManager
import fs.cty.aphrodite.core.utils.SnackbarMessage
import fs.cty.aphrodite.features.eventdetail.data.EventDetailNavEvent
import fs.cty.aphrodite.features.eventdetail.data.EventDetailViewModel
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
@Composable
fun EventDetailScreenRoute(
    eventId: Uuid,
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val session = LocalSession.current
    val navigator = LocalNavigator.current

    val eventDetailViewModel: EventDetailViewModel =
        koinViewModel { parametersOf(eventId) }

    val uiState by eventDetailViewModel.uiState.collectAsStateWithLifecycle()
    val editSheetVisible by eventDetailViewModel.editSheetVisible.collectAsStateWithLifecycle()
    val editFormState by eventDetailViewModel.editFormState.collectAsStateWithLifecycle()
    val editState by eventDetailViewModel.editState.collectAsStateWithLifecycle()
    val showCancelConfirm by eventDetailViewModel.showCancelConfirm.collectAsStateWithLifecycle()

    val isRefreshing by eventDetailViewModel.isRefreshing.collectAsStateWithLifecycle()

    val snackbarMessages = mapOf(
        SnackbarMessage.RegistrationConfirmed to stringResource(R.string.registration_confirmed),
        SnackbarMessage.RegistrationWaitlisted to stringResource(R.string.registration_waitlisted),
        SnackbarMessage.RegistrationCancelled to stringResource(R.string.registration_cancelled),
        SnackbarMessage.EventPublished to stringResource(R.string.event_published),
        SnackbarMessage.EventCancelled to stringResource(R.string.event_cancelled),
        SnackbarMessage.EventSaved to stringResource(R.string.event_saved),
    )
    val genericError = stringResource(R.string.error_generic)

    LaunchedEffect(eventDetailViewModel.navEvents, lifecycleOwner) {
        eventDetailViewModel.navEvents
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .collect { event ->
                when (event) {
                    is EventDetailNavEvent.GoBack -> navigator.goBack()

                    is EventDetailNavEvent.GoToRegistrations ->
                        navigator.goTo(Screen.EventRegistrations(event.eventId))

                    is EventDetailNavEvent.ShowSnackbar -> {
                        val text = when (val msg = event.message) {
                            is SnackbarMessage.APIError -> msg.raw ?: genericError
                            else -> snackbarMessages[msg] ?: genericError
                        }
                        SnackbarManager.showMessage(text)
                    }
                }
            }
    }

    EventDetailScreen(
        uiState = uiState,
        isOrganizer = session.isOrganizer,
        userId = session.userId,
        editSheetVisible = editSheetVisible,
        editFormState = editFormState,
        editEventState = editState,
        showCancelConfirm = showCancelConfirm,
        isRefreshing = isRefreshing,
        onRefresh = eventDetailViewModel::onRefresh,
        onRegister = eventDetailViewModel::onRegister,
        onCancelRegistration = eventDetailViewModel::onCancelRegistration,
        onEditClick = eventDetailViewModel::onEditClick,
        onPublish = eventDetailViewModel::onPublish,
        onCancelEventClick = eventDetailViewModel::onCancelEventClick,
        onViewRegistrations = eventDetailViewModel::onViewRegistrations,
        onEditSheetDismiss = eventDetailViewModel::onEditSheetDismiss,
        onTitleChange = eventDetailViewModel::onTitleChange,
        onDescriptionChange = eventDetailViewModel::onDescriptionChange,
        onCapacityChange = eventDetailViewModel::onCapacityChange,
        onLocationChange = eventDetailViewModel::onLocationChange,
        onStartsAtChange = eventDetailViewModel::onStartsAtChange,
        onEndAtChange = eventDetailViewModel::onEndAtChange,
        onSaveEdit = eventDetailViewModel::onSaveEdit,
        onCancelEventConfirm = eventDetailViewModel::onCancelEventConfirm,
        onCancelEventDismiss = eventDetailViewModel::onCancelEventDismiss,
        onRetry = eventDetailViewModel::loadDetail,
        modifier = modifier,
    )
}