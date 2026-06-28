package fs.cty.aphrodite.features.events.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.ui.elements.AphroditeAnimatedButton
import fs.cty.aphrodite.core.ui.elements.AphroditeGenericActionButton
import fs.cty.aphrodite.core.ui.elements.AphroditeMultilineTextField
import fs.cty.aphrodite.core.ui.elements.AphroditeTextField
import fs.cty.aphrodite.core.ui.elements.DateTimeField
import fs.cty.aphrodite.features.events.data.CreateEventUIState
import fs.cty.aphrodite.features.events.data.EventFormState
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventSheet(
    formState: EventFormState,
    createEventState: CreateEventUIState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onLocationChange: (String?) -> Unit,
    onStartsAtChange: (Instant) -> Unit,
    onEndAtChange: (Instant) -> Unit,
    onSaveDraft: () -> Unit,
    onPublish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        CreateEventSheetContent(
            formState = formState,
            createEventState = createEventState,
            onDismiss = onDismiss,
            onTitleChange = onTitleChange,
            onDescriptionChange = onDescriptionChange,
            onCapacityChange = onCapacityChange,
            onLocationChange = onLocationChange,
            onStartsAtChange = onStartsAtChange,
            onEndAtChange = onEndAtChange,
            onSaveDraft = onSaveDraft,
            onPublish = onPublish
        )
    }
}

@Composable
private fun CreateEventSheetContent(
    formState: EventFormState,
    createEventState: CreateEventUIState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onLocationChange: (String?) -> Unit,
    onStartsAtChange: (Instant) -> Unit,
    onEndAtChange: (Instant) -> Unit,
    onSaveDraft: () -> Unit,
    onPublish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDrafted = createEventState is CreateEventUIState.Drafted
    val isBusy = createEventState is CreateEventUIState.Saving ||
            createEventState is CreateEventUIState.Publishing

    var previewMode by remember { mutableStateOf(false) }

    LaunchedEffect(isDrafted) { if (!isDrafted) previewMode = false }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    if (isDrafted) R.string.publish_the_event
                    else R.string.draft_an_event
                ),
                style = MaterialTheme.typography.titleLarge
            )
            if (isDrafted) {
                Button(
                    onClick = { previewMode = !previewMode },
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent
                    )
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(if (previewMode) R.drawable.ic_round_preview else R.drawable.ic_round_preview_off),
                            contentDescription = stringResource(if (previewMode) R.string.switch_to_regular_view else R.string.preview_as_student),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(if (previewMode) R.string.switch_to_regular_view else R.string.preview_as_student),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider()

        AnimatedContent(
            targetState = previewMode,
            label = "sheet_content"
        ) { showPreview ->
            if (showPreview) {
                EventPreview(
                    title = formState.title,
                    description = formState.description,
                    startsAt = formState.startsAt,
                    endsAt = formState.endAt,
                    capacity = formState.capacityUint ?: 0u,
                    locationOrUrl = formState.locationOrUrl,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            } else {
                CreateEventForm(
                    formState = formState,
                    enabled = !isBusy && !isDrafted,
                    onTitleChange = onTitleChange,
                    onDescriptionChange = onDescriptionChange,
                    onCapacityChange = onCapacityChange,
                    onLocationChange = onLocationChange,
                    onStartsAtChange = onStartsAtChange,
                    onEndAtChange = onEndAtChange,
                )
            }
        }

        if (createEventState is CreateEventUIState.Error) {
            Text(
                text = createEventState.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(4.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isDrafted) {
                AphroditeGenericActionButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    enabled = !isBusy,
                    label = stringResource(R.string.cancel)
                )
                AphroditeAnimatedButton(
                    onClick = onSaveDraft,
                    modifier = Modifier.weight(1f),
                    enabled = formState.isValid && !isBusy,
                    isLoading = createEventState is CreateEventUIState.Saving,
                    label = stringResource(R.string.save_draft)
                )
            } else {
                AphroditeGenericActionButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.close)
                )
                AphroditeAnimatedButton(
                    onClick = onPublish,
                    modifier = Modifier.weight(1f),
                    enabled = formState.isValid,
                    isLoading = createEventState is CreateEventUIState.Publishing,
                    label = stringResource(R.string.publish_the_event)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateEventForm(
    formState: EventFormState,
    enabled: Boolean,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onLocationChange: (String?) -> Unit,
    onStartsAtChange: (Instant) -> Unit,
    onEndAtChange: (Instant) -> Unit,
    modifier: Modifier = Modifier,
) {
    var titleTouched by remember { mutableStateOf(false) }
    var descriptionTouched by remember { mutableStateOf(false) }
    var capacityTouched by remember { mutableStateOf(false) }

    val titleFocus = remember { FocusRequester() }
    val descriptionFocus = remember { FocusRequester() }
    val capacityFocus = remember { FocusRequester() }
    val locationFocus = remember { FocusRequester() }

    val titleBIVR = remember { BringIntoViewRequester() }
    val descriptionBIVR = remember { BringIntoViewRequester() }
    val capacityBIVR = remember { BringIntoViewRequester() }
    val locationBIVR = remember { BringIntoViewRequester() }

    val titleError = if (titleTouched && formState.isTitleMissing)
        stringResource(R.string.field_is_required) else null
    val descriptionError = if (descriptionTouched && formState.isDescriptionMissing)
        stringResource(R.string.field_is_required) else null
    val capacityError = when {
        !capacityTouched -> null
        formState.isCapacityMissing -> stringResource(R.string.field_is_required)
        formState.isCapacityInvalid -> stringResource(R.string.capacity_must_be_a_number)
        formState.isCapacityTooLow -> stringResource(R.string.capacity_must_be_more_than_1)
        else -> null
    }
    val dateError = if (formState.isDateRangeInvalid)
        stringResource(R.string.end_must_not_be_before_start) else null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AphroditeTextField(
            modifier = Modifier.fillMaxWidth(),
            value = formState.title ?: "",
            onValueChange = onTitleChange,
            label = stringResource(R.string.title),
            isError = titleError != null,
            supportingText = { titleError?.let { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { descriptionFocus.requestFocus() }
            ),
            bringIntoViewRequester = titleBIVR,
            focusRequester = titleFocus,
            onFocusLost = { titleTouched = true }
        )

        AphroditeMultilineTextField(
            modifier = Modifier.fillMaxWidth(),
            value = formState.description ?: "",
            onValueChange = onDescriptionChange,
            label = stringResource(R.string.description),
            isError = descriptionError != null,
            supportingText = { descriptionError?.let { Text(it) } },
            minLines = 3,
            maxLines = 5,
            bringIntoViewRequester = descriptionBIVR,
            focusRequester = descriptionFocus,
            onFocusLost = { descriptionTouched = true },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DateTimeField(
                label = stringResource(R.string.starts_at),
                value = formState.startsAt,
                enabled = enabled,
                isError = false,
                onValueChange = onStartsAtChange,
                modifier = Modifier.weight(1f)
            )
            DateTimeField(
                label = stringResource(R.string.ends_at),
                value = formState.endAt,
                enabled = enabled,
                isError = dateError != null,
                supportingText = dateError,
                onValueChange = onEndAtChange,
                modifier = Modifier.weight(1f)
            )
        }

        AphroditeTextField(
            modifier = Modifier.fillMaxWidth(),
            value = formState.capacity ?: "",
            onValueChange = onCapacityChange,
            label = stringResource(R.string.capacity),
            isError = capacityError != null,
            supportingText = { capacityError?.let { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { locationFocus.requestFocus() }
            ),
            bringIntoViewRequester = capacityBIVR,
            focusRequester = capacityFocus,
            onFocusLost = { capacityTouched = true }
        )

        AphroditeTextField(
            modifier = Modifier.fillMaxWidth(),
            value = formState.locationOrUrl ?: "",
            onValueChange = { onLocationChange(it.ifBlank { null }) },
            label = stringResource(R.string.location),
            singleLine = true,
            bringIntoViewRequester = locationBIVR,
            focusRequester = locationFocus
        )

        Spacer(Modifier.height(4.dp))
    }
}

@OptIn(ExperimentalUuidApi::class)
@Preview(showBackground = true)
@Composable
private fun CreateEventSheetPreview() {
    CreateEventSheetContent(
        formState = EventFormState(
            title = "Basic Event",
            description = "A description for the preview event",
            capacity = "10",
            locationOrUrl = "Somewhere",
            startsAt = Instant.fromEpochMilliseconds(System.currentTimeMillis()),
            endAt = Instant.fromEpochMilliseconds(System.currentTimeMillis() - 3600000)
        ),
        //createEventState = CreateEventUIState.Drafted(Uuid.generateV4()),
        createEventState = CreateEventUIState.Idle,
        onDismiss = {},
        onTitleChange = {},
        onDescriptionChange = {},
        onCapacityChange = {},
        onLocationChange = {},
        onStartsAtChange = {},
        onEndAtChange = {},
        onSaveDraft = {},
        onPublish = {},
        modifier = Modifier.fillMaxSize()
    )
}