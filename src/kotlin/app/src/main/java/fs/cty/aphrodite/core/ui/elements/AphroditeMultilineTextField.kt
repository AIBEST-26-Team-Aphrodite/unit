package fs.cty.aphrodite.core.ui.elements

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.core.ui.theme.Mist
import fs.cty.aphrodite.core.ui.theme.RoseDark
import fs.cty.aphrodite.core.ui.theme.RosePrimary
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.launch

@Composable
fun AphroditeMultilineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    bringIntoViewRequester: BringIntoViewRequester = remember { BringIntoViewRequester() },
    focusRequester: FocusRequester = remember { FocusRequester() },
    isError: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    supportingText: @Composable (() -> Unit)? = null,
    onFocusLost: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    var wasFocused by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = isError,
        maxLines = maxLines,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        supportingText = supportingText,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RosePrimary,
            focusedLabelColor = RosePrimary,
            cursorColor = RosePrimary,

            unfocusedBorderColor = Mist.copy(alpha = 0.5f),
            unfocusedLabelColor = Mist,

            errorBorderColor = RoseDark,
            errorLabelColor = RoseDark,
            errorLeadingIconColor = RoseDark,
            errorTrailingIconColor = RoseDark,
            errorSupportingTextColor = RoseDark,
            errorCursorColor = RoseDark,
        ),
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .bringIntoViewRequester(bringIntoViewRequester)
            .onFocusChanged { focusState ->
                if (focusState.isFocused) {
                    wasFocused = true

                    scope.launch {
                        awaitFrame()
                        bringIntoViewRequester.bringIntoView()
                    }
                } else if (wasFocused) {
                    onFocusLost?.invoke()
                }
            }
    )
}