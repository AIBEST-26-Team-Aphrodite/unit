package fs.cty.aphrodite.features.auth.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.ui.elements.AphroditeAnimatedButton
import fs.cty.aphrodite.core.ui.elements.AphroditeHeader
import fs.cty.aphrodite.core.ui.elements.AphroditePasswordTextField
import fs.cty.aphrodite.core.ui.elements.AphroditeTextField
import fs.cty.aphrodite.core.ui.theme.Gold
import fs.cty.aphrodite.core.ui.theme.Mist
import fs.cty.aphrodite.core.ui.theme.PlumSecondary
import fs.cty.aphrodite.core.ui.theme.RosePrimary
import fs.cty.aphrodite.features.auth.data.AuthMode
import fs.cty.aphrodite.features.auth.data.AuthState

@Composable
private fun PasswordRequirementRow(
    label: String,
    isMet: Boolean,
    modifier: Modifier = Modifier
) {
    val tint = if (isMet) Gold else Mist

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            painter = painterResource(if (isMet) R.drawable.ic_round_checkmark else R.drawable.ic_round_x),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = tint
        )
    }
}

@Composable
fun AuthScreen(
    modifier: Modifier = Modifier,
    state: AuthState,
    onNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onToggleMode: () -> Unit,
    onSubmit: () -> Unit
) {
    val nameText = state.name.orEmpty()
    val emailText = state.email.orEmpty()
    val passwordText = state.password.orEmpty()
    val confirmPasswordText = state.confirmPassword.orEmpty()

    var passwordVisible by remember { mutableStateOf(false) }

    val isNameValid = nameText.isNotEmpty()
    val isEmailValid = android.util.Patterns.EMAIL_ADDRESS.matcher(emailText).matches()
    val shouldShowEmailError = emailText.isNotEmpty() && !isEmailValid

    val minLength = 8
    val hasMinLength = passwordText.length >= minLength
    val hasUppercase = passwordText.any { it.isUpperCase() }
    val hasLowercase = passwordText.any { it.isLowerCase() }
    val hasDigit = passwordText.any { it.isDigit() }

    val isPasswordValid = hasMinLength && hasUppercase && hasLowercase && hasDigit
    val isConfirmPasswordValid = passwordText == confirmPasswordText

    val isRegister = state.authMode == AuthMode.Register

    val isFormValid = when (state.authMode) {
        AuthMode.Login -> emailText.isNotEmpty() && passwordText.isNotEmpty()
        AuthMode.Register -> isNameValid && isEmailValid && isPasswordValid
                && confirmPasswordText.isNotEmpty() && isConfirmPasswordValid
    }

    val emailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val confirmPasswordFocus = remember { FocusRequester() }

    val nameBIVR = remember { BringIntoViewRequester() }
    val emailBIVR = remember { BringIntoViewRequester() }
    val passwordBIVR = remember { BringIntoViewRequester() }
    val confirmPasswordBIVR = remember { BringIntoViewRequester() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                start = 24.dp,
                end = 24.dp,
                top = 48.dp,
                bottom = 24.dp
            )
            .imePadding()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // header
        AphroditeHeader(
            modifier = Modifier.padding(bottom = 32.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(if (isRegister) R.string.sign_up else R.string.sign_in),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Medium,
                        color = PlumSecondary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    textAlign = TextAlign.Center
                )

                // name (register only)
                AnimatedVisibility(
                    visible = isRegister,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
                ) {
                    AphroditeTextField(
                        value = nameText,
                        onValueChange = onNameChanged,
                        label = stringResource(R.string.name),
                        bringIntoViewRequester = nameBIVR,
                        isError = isRegister && nameText.isNotEmpty() && !isNameValid,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { emailFocus.requestFocus() }
                        )
                    )
                }

                // email
                AphroditeTextField(
                    value = emailText,
                    onValueChange = onEmailChanged,
                    label = stringResource(R.string.email),
                    focusRequester = emailFocus,
                    bringIntoViewRequester = emailBIVR,
                    isError = shouldShowEmailError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { passwordFocus.requestFocus() }
                    ),
                    supportingText = if (shouldShowEmailError) {
                        { Text(stringResource(R.string.invalid_email)) }
                    } else null
                )

                    // password field
                AphroditePasswordTextField(
                    value = passwordText,
                    onValueChange = onPasswordChanged,
                    label = stringResource(R.string.password),
                    focusRequester = passwordFocus,
                    bringIntoViewRequester = passwordBIVR,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = if (isRegister) ImeAction.Next else ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = { confirmPasswordFocus.requestFocus() },
                        onDone = { if (!isRegister) onSubmit() }
                    ),
                    passwordVisible = passwordVisible,
                    visibilityPainter = painterResource(
                        if (passwordVisible) R.drawable.ic_round_preview_off
                        else R.drawable.ic_round_preview
                    ),
                    visibilityDescription = if (passwordVisible) "Hide password" else "Show password",
                    onToggleVisibility = { passwordVisible = !passwordVisible }
                )

                // password requirements (this and the next are register-only)
                AnimatedVisibility(
                    visible = isRegister && passwordText.isNotEmpty(),
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PasswordRequirementRow(stringResource(R.string.min_length, minLength), hasMinLength)
                        PasswordRequirementRow(stringResource(R.string.uppercase), hasUppercase)
                        PasswordRequirementRow(stringResource(R.string.lowercase), hasLowercase)
                        PasswordRequirementRow(stringResource(R.string.digit), hasDigit)
                    }
                }

                // confirm password
                AnimatedVisibility(
                    visible = isRegister,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
                ) {
                    AphroditePasswordTextField(
                        value = confirmPasswordText,
                        onValueChange = onConfirmPasswordChanged,
                        label = stringResource(R.string.confirm_password),
                        focusRequester = confirmPasswordFocus,
                        bringIntoViewRequester = confirmPasswordBIVR,
                        isError = confirmPasswordText.isNotEmpty() && !isConfirmPasswordValid,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (isFormValid) onSubmit() }
                        ),
                        passwordVisible = passwordVisible,
                        visibilityPainter = painterResource(
                            if (passwordVisible) R.drawable.ic_round_preview_off
                            else R.drawable.ic_round_preview
                        ),
                        visibilityDescription = if (passwordVisible) "Hide password" else "Show password",
                        onToggleVisibility = { passwordVisible = !passwordVisible },
                        supportingText = if (confirmPasswordText.isNotEmpty() && !isConfirmPasswordValid) {
                            { Text(stringResource(R.string.passwords_do_not_match)) }
                        } else null
                    )
                }

                // backend error
                AnimatedVisibility(visible = state.backendError != null) {
                    Text(
                        text = state.backendError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(4.dp))

                // submit
                AphroditeAnimatedButton(
                    onClick = onSubmit,
                    enabled = isFormValid && !state.isLoading,
                    isLoading = state.isLoading,
                    label = stringResource(if (isRegister) R.string.sign_up else R.string.sign_in)
                )

                // mode toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            if (isRegister) R.string.already_have_an_account
                            else R.string.no_account
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Mist
                    )
                    TextButton(onClick = onToggleMode) {
                        Text(
                            text = stringResource(
                                if (isRegister) R.string.sign_in else R.string.sign_up
                            ),
                            color = RosePrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthScreenPreview() {
    AuthScreen(
        modifier = Modifier.fillMaxSize(),
        state = AuthState(
            email = "nomorenikdi@gmail.com",
            password = "notquitenikdi"
        ),
        onNameChanged = {},
        onEmailChanged = {},
        onPasswordChanged = {},
        onConfirmPasswordChanged = {},
        onToggleMode = {},
        onSubmit = {}
    )
}
