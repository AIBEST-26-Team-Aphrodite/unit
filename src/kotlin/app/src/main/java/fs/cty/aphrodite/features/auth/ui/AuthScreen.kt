package fs.cty.aphrodite.features.auth.ui

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import fs.cty.aphrodite.R
import fs.cty.aphrodite.core.ui.elements.PasswordRequirement
import fs.cty.aphrodite.features.auth.data.AuthMode
import fs.cty.aphrodite.features.auth.data.AuthState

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

    val isNameValid = nameText.isNotEmpty()

    val isEmailValid = Patterns.EMAIL_ADDRESS.matcher(emailText).matches()
    val shouldShowEmailError = emailText.isNotEmpty() && !isEmailValid

    val hasMinLength = passwordText.length >= 10
    val hasUppercase = passwordText.any { it.isUpperCase() }
    val hasLowercase = passwordText.any { it.isLowerCase() }
    val hasDigit = passwordText.any { it.isDigit() }

    val isPasswordValid = hasMinLength && hasUppercase && hasLowercase && hasDigit
    val isConfirmPasswordValid = passwordText == confirmPasswordText

    val isRegister = state.authMode == AuthMode.Register

    val isFormValid = when (state.authMode) {
        AuthMode.Login -> emailText.isNotEmpty() && passwordText.isNotEmpty()
        AuthMode.Register -> isNameValid && isEmailValid && isPasswordValid && confirmPasswordText.isNotEmpty() && isConfirmPasswordValid
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(if (isRegister) R.string.sign_up else R.string.sign_in),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        AnimatedVisibility(
            visible = isRegister,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
        ) {
            OutlinedTextField(
                value = nameText,
                onValueChange = onNameChanged,
                label = { Text(stringResource(R.string.name)) },
                isError = !isNameValid,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        OutlinedTextField(
            value = emailText,
            onValueChange = onEmailChanged,
            label = { Text(stringResource(R.string.email)) },
            isError = shouldShowEmailError,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            supportingText = if (shouldShowEmailError) {
                { Text(stringResource(R.string.invalid_email)) }
            } else null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        OutlinedTextField(
            value = passwordText,
            onValueChange = onPasswordChanged,
            label = { Text(stringResource(R.string.password)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        AnimatedVisibility(
            visible = isRegister && passwordText.isNotEmpty(),
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant) // was hard-coded hex
                    .padding(12.dp)
                    .padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PasswordRequirement(stringResource(R.string.min_length), hasMinLength)
                PasswordRequirement(stringResource(R.string.uppercase), hasUppercase)
                PasswordRequirement(stringResource(R.string.lowercase), hasLowercase)
                PasswordRequirement(stringResource(R.string.digit), hasDigit)
            }
        }

        AnimatedVisibility(
            visible = isRegister,
            enter = fadeIn() + expandVertically(expandFrom = Alignment.Top),
            exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Top)
        ) {
            OutlinedTextField(
                value = confirmPasswordText,
                onValueChange = onConfirmPasswordChanged,
                label = { Text(stringResource(R.string.confirm_password)) },
                visualTransformation = PasswordVisualTransformation(),
                isError = confirmPasswordText.isNotEmpty() && !isConfirmPasswordValid,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                supportingText = if (confirmPasswordText.isNotEmpty() && !isConfirmPasswordValid) {
                    { Text(stringResource(R.string.passwords_do_not_match)) }
                } else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        AnimatedVisibility(visible = state.backendError != null) {
            Text(
                text = state.backendError.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSubmit,
            enabled = isFormValid && !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(stringResource(if (isRegister) R.string.sign_up else R.string.sign_in))
            }
        }

        TextButton(onClick = onToggleMode) {
            Text(
                text = stringResource(
                    if (isRegister) R.string.already_have_an_account else R.string.no_account
                )
            )
        }
    }
}