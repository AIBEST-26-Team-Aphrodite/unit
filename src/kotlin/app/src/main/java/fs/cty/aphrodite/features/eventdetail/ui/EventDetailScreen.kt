@file:OptIn(ExperimentalUuidApi::class)

package fs.cty.aphrodite.features.eventdetail.ui

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.api.models.GetEventDetailResponse
import fs.cty.aphrodite.core.api.models.MyRegistrationEntry
import fs.cty.aphrodite.core.api.models.RegistrationStatus
import fs.cty.aphrodite.core.ui.elements.AphroditeAnimatedButton
import fs.cty.aphrodite.core.ui.elements.AphroditeButton
import fs.cty.aphrodite.core.ui.elements.AphroditeGenericActionButton
import fs.cty.aphrodite.core.ui.elements.EventMetaRow
import fs.cty.aphrodite.core.ui.elements.EventStatusChip
import fs.cty.aphrodite.core.utils.formatDateTime
import fs.cty.aphrodite.features.eventdetail.data.EditEventUIState
import fs.cty.aphrodite.features.eventdetail.data.EventDetailUIState
import fs.cty.aphrodite.features.events.data.EventFormState
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Composable
fun EventDetailScreen(
    uiState: EventDetailUIState,
    isOrganizer: Boolean,
    userId: Uuid,
    editSheetVisible: Boolean,
    editFormState: EventFormState,
    editEventState: EditEventUIState,
    showCancelConfirm: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onRegister: () -> Unit,
    onCancelRegistration: () -> Unit,
    onEditClick: () -> Unit,
    onPublish: () -> Unit,
    onCancelEventClick: () -> Unit,
    onViewRegistrations: () -> Unit,
    onEditSheetDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onLocationChange: (String?) -> Unit,
    onStartsAtChange: (Instant) -> Unit,
    onEndAtChange: (Instant) -> Unit,
    onSaveEdit: () -> Unit,
    onCancelEventConfirm: () -> Unit,
    onCancelEventDismiss: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PullToRefreshBox(
        modifier = modifier.fillMaxSize(),
        isRefreshing = isRefreshing,
        onRefresh = onRefresh
    ) {
        when (uiState) {
            is EventDetailUIState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is EventDetailUIState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    AphroditeGenericActionButton(
                        onClick = onRetry,
                        label = stringResource(R.string.retry)
                    )
                }
            }

            is EventDetailUIState.Success -> {
                val event = uiState.event
                EventDetailContent(
                    event = event,
                    myRegistrations = uiState.myRegistrations,
                    userId = userId,
                    isOrganizer = isOrganizer,
                    onRegister = onRegister,
                    onCancelRegistration = onCancelRegistration,
                    onEditClick = onEditClick,
                    onPublish = onPublish,
                    onCancelEventClick = onCancelEventClick,
                    onViewRegistrations = onViewRegistrations,
                    modifier = modifier
                )
            }
        }
    }

    if (editSheetVisible) {
        EditEventSheet(
            formState = editFormState,
            editEventState = editEventState,
            onDismiss = onEditSheetDismiss,
            onTitleChange = onTitleChange,
            onDescriptionChange = onDescriptionChange,
            onCapacityChange = onCapacityChange,
            onLocationChange = onLocationChange,
            onStartsAtChange = onStartsAtChange,
            onEndAtChange = onEndAtChange,
            onSave = onSaveEdit,
        )
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = onCancelEventDismiss,
            title = { Text(stringResource(R.string.confirm_cancel_event_title)) },
            text = { Text(stringResource(R.string.confirm_cancel_event_body)) },
            confirmButton = {
                TextButton(onClick = onCancelEventConfirm) {
                    Text(
                        text = stringResource(R.string.ok),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelEventDismiss) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun EventDetailContent(
    event: GetEventDetailResponse.Success,
    myRegistrations: List<MyRegistrationEntry>,
    userId: Uuid,
    isOrganizer: Boolean,
    onRegister: () -> Unit,
    onCancelRegistration: () -> Unit,
    onEditClick: () -> Unit,
    onPublish: () -> Unit,
    onCancelEventClick: () -> Unit,
    onViewRegistrations: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDraft = event.status.uppercase() == "DRAFT"
    val isPublished = event.status.uppercase() == "PUBLISHED"
    val isCancelled = event.status.uppercase() == "CANCELLED"

    val isOwnEvent = event.organizerId == userId

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isOrganizer) {
            EventStatusChip(status = event.status)
        }

        Text(
            text = event.title,
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = event.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        // Meta
        EventMetaRow(
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_round_calendar),
                    contentDescription = stringResource(R.string.date_and_time),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            label = stringResource(R.string.date_and_time),
            value = stringResource(
                R.string.date_range,
                event.startsAt.formatDateTime(),
                event.endsAt.formatDateTime()
            )
        )

        EventMetaRow(
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_round_people),
                    contentDescription = stringResource(R.string.capacity),
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            label = stringResource(R.string.capacity),
            value = if (isOrganizer) {
                Log.d("EventDetailScreen", "confirmed count: ${event.confirmedCount}")
                stringResource(
                    R.string.seats_taken_out_of,
                    event.confirmedCount ?: 0,
                    event.capacity.toLong()
                )
            } else {
                val spotsLeft = event.capacity - (event.confirmedCount ?: 0).toUInt()
                Log.d(
                    "EventDetailScreen",
                    "spotsLeft: $spotsLeft, confirmed count: ${event.confirmedCount}"
                )
                if (spotsLeft <= 0u) stringResource(R.string.no_seats_left)
                else stringResource(R.string.seats_remaining, spotsLeft.toLong())
            }
        )

        if (!event.locationOrUrl.isNullOrBlank()) {
            EventMetaRow(
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_round_location),
                        contentDescription = stringResource(R.string.location),
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                label = stringResource(R.string.location),
                value = event.locationOrUrl
            )
        }

        // Organizer counts
        if (isOrganizer && event.waitlistCount != null && event.waitlistCount > 0) {
            Text(
                text = stringResource(R.string.waitlist_count, event.waitlistCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(8.dp))

        // Student actions
        if (!isOwnEvent && isPublished) {
            val confirmedString = RegistrationStatus.Confirmed.name.uppercase()
            val waitlistedString = RegistrationStatus.Waitlisted.name.uppercase()
            val cancelledString = RegistrationStatus.Cancelled.name.uppercase()

            val hasConfirmed = myRegistrations.any { it.status == confirmedString }
            val waitlistedRegistration = myRegistrations.find { it.status == waitlistedString }

            val canRegister =
                myRegistrations.isEmpty() || myRegistrations.all { it.status == cancelledString }

            when {
                canRegister -> {
                    AphroditeAnimatedButton(
                        onClick = onRegister,
                        modifier = Modifier.fillMaxWidth(),
                        label = stringResource(R.string.register),
                        isLoading = false,
                        enabled = true
                    )
                }

                hasConfirmed -> {
                    AphroditeGenericActionButton(
                        onClick = onCancelRegistration,
                        modifier = Modifier.fillMaxWidth(),
                        label = stringResource(R.string.cancel_registration)
                    )
                }

                waitlistedRegistration != null -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.waitlist_position,
                                    waitlistedRegistration.waitlistPosition ?: 0
                                ),
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        AphroditeGenericActionButton(
                            onClick = onCancelRegistration,
                            modifier = Modifier.fillMaxWidth(),
                            label = stringResource(R.string.leave_waitlist)
                        )
                    }
                }
            }
        }

        // Organizer actions
        if (isOrganizer && isOwnEvent) {
            if (isDraft) {
                AphroditeGenericActionButton(
                    onClick = onEditClick,
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.edit_event)
                )
                AphroditeAnimatedButton(
                    onClick = onPublish,
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.publish_the_event),
                    isLoading = false,
                    enabled = true
                )
            }
            if (isPublished) {
                AphroditeButton(
                    onClick = onViewRegistrations,
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.view_registrations),
                    enabled = true,
                    isLoading = false
                )
            }
            if (!isCancelled) {
                AphroditeGenericActionButton(
                    onClick = onCancelEventClick,
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.cancel_event)
                )
            }
        }
    }
}