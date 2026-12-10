package br.com.sitioguaratingueta.sitiopro.feature.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import br.com.sitioguaratingueta.sitiopro.R
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun LoginScreen(
    state: LoginUiState,
    onLoginChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val loading = state.status is LoginStatus.Loading
    val passwordFieldState = rememberTextFieldState(state.password)

    LaunchedEffect(passwordFieldState) {
        snapshotFlow { passwordFieldState.text.toString() }
            .distinctUntilChanged()
            .collect(onPasswordChange)
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.login_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.login_description),
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedTextField(
                value = state.login,
                onValueChange = onLoginChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = !loading,
                singleLine = true,
                label = { Text(stringResource(R.string.login_field)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            OutlinedSecureTextField(
                state = passwordFieldState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                enabled = !loading,
                label = { Text(stringResource(R.string.password_field)) },
                textObfuscationMode = if (state.passwordVisible) {
                    TextObfuscationMode.Visible
                } else {
                    TextObfuscationMode.RevealLastTyped
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                onKeyboardAction = { onSubmit() },
                trailingIcon = {
                    TextButton(
                        onClick = onTogglePasswordVisibility,
                        enabled = !loading,
                    ) {
                        Text(
                            stringResource(
                                if (state.passwordVisible) R.string.hide_password else R.string.show_password,
                            ),
                        )
                    }
                },
            )

            (state.status as? LoginStatus.Error)?.let { error ->
                Text(
                    text = loginErrorMessage(error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Button(
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                enabled = !loading,
            ) {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(2.dp),
                        strokeWidth = 2.dp,
                    )
                } else {
                    Text(text = stringResource(R.string.login_submit))
                }
            }
        }
    }
}

@Composable
private fun loginErrorMessage(error: LoginStatus.Error): String = when (error.failure) {
    LoginFailure.INVALID_REQUEST -> stringResource(R.string.login_error_required)
    LoginFailure.INVALID_CREDENTIALS -> stringResource(R.string.login_error_credentials)
    LoginFailure.FORBIDDEN -> stringResource(R.string.login_error_forbidden)
    LoginFailure.RATE_LIMITED -> error.retryAfterSeconds?.let {
        val seconds = it.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        pluralStringResource(R.plurals.login_error_rate_limited_seconds, seconds, seconds)
    } ?: stringResource(R.string.login_error_rate_limited)
    LoginFailure.NETWORK_UNAVAILABLE -> stringResource(R.string.login_error_network)
    LoginFailure.TIMEOUT -> stringResource(R.string.login_error_timeout)
    LoginFailure.SERVER_UNAVAILABLE -> stringResource(R.string.login_error_server)
    LoginFailure.INVALID_RESPONSE -> stringResource(R.string.login_error_invalid_response)
}

