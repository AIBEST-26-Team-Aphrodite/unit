package fs.cty.aphrodite.features.eventdetail.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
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
import fs.cty.aphrodite.features.eventdetail.data.EditEventUIState
import fs.cty.aphrodite.features.events.data.EventFormState
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEventSheet(
    formState: EventFormState,
    editEventState: EditEventUIState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onLocationChange: (String?) -> Unit,
    onStartsAtChange: (Instant) -> Unit,
    onEndAtChange: (Instant) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        EditEventSheetContent(
            formState = formState,
            editEventState = editEventState,
            onDismiss = onDismiss,
            onTitleChange = onTitleChange,
            onDescriptionChange = onDescriptionChange,
            onCapacityChange = onCapacityChange,
            onLocationChange = onLocationChange,
            onStartsAtChange = onStartsAtChange,
            onEndAtChange = onEndAtChange,
            onSave = onSave
        )
    }
}

@Composable
private fun EditEventSheetContent(
    formState: EventFormState,
    editEventState: EditEventUIState,
    onDismiss: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCapacityChange: (String) -> Unit,
    onLocationChange: (String?) -> Unit,
    onStartsAtChange: (Instant) -> Unit,
    onEndAtChange: (Instant) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isBusy = editEventState is EditEventUIState.Saving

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
            .navigationBarsPadding()
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.edit_event),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterStart)
            )
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider()

        // Form
        Column(
            modifier = Modifier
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
                    enabled = !isBusy,
                    isError = false,
                    onValueChange = onStartsAtChange,
                    modifier = Modifier.weight(1f)
                )
                DateTimeField(
                    label = stringResource(R.string.ends_at),
                    value = formState.endAt,
                    enabled = !isBusy,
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

            if (editEventState is EditEventUIState.Error) {
                Text(
                    text = editEventState.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(Modifier.height(4.dp))
        }

        // Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AphroditeGenericActionButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
                enabled = !isBusy,
                label = stringResource(R.string.cancel)
            )

            AphroditeAnimatedButton(
                onClick = onSave,
                modifier = Modifier.weight(1f),
                enabled = formState.isValid && !isBusy,
                isLoading = isBusy,
                label = stringResource(R.string.save)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditEventScreenPreview() {
    EditEventSheetContent(
        formState = EventFormState(),
        editEventState = EditEventUIState.Idle,
        onDismiss = {},
        onTitleChange = {},//{value -> sheetState.value = sheetState.value.copy(title = value)},
        onDescriptionChange = {},//{value -> sheetState.value = sheetState.value.copy(description = value)},
        onCapacityChange = {},
        onLocationChange = {},
        onStartsAtChange = {},
        onEndAtChange = {},
        onSave = {},
        modifier = Modifier.fillMaxSize()
    )
}