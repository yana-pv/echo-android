package com.yana.echo.feature.auth.impl.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.yana.echo.feature.auth.api.AuthProblem
import com.yana.echo.feature.auth.impl.R

@Composable
fun AuthScreen(state: AuthState, onIntent: (AuthIntent) -> Unit, onBack: () -> Unit) {
    var register by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(state.confirmationRequired) {
        if (state.confirmationRequired) {
            register = false
            password = ""
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TextButton(onClick = onBack, enabled = !state.busy) { Text(stringResource(R.string.auth_back)) }
            Text(
                stringResource(if (register) R.string.auth_registration else R.string.auth_login),
                style = MaterialTheme.typography.headlineMedium
            )
            state.problem?.let { Text(stringResource(it.messageResource()), color = MaterialTheme.colorScheme.error) }
            if (state.confirmationRequired) Text(stringResource(R.string.auth_confirm_email))
            OutlinedTextField(
                value = email, onValueChange = { email = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.auth_email)) }, singleLine = true,
                enabled = !state.busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            OutlinedTextField(
                value = password, onValueChange = { password = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.auth_password)) }, singleLine = true,
                enabled = !state.busy, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = PasswordVisualTransformation()
            )
            SubmitButton(state.busy, register) { onIntent(AuthIntent.Submit(email, password, register)) }
            TextButton(
                onClick = {
                    register = !register
                    password = ""
                    onIntent(AuthIntent.ClearMessage)
                },
                enabled = !state.busy
            ) {
                Text(stringResource(if (register) R.string.auth_existing_account else R.string.auth_create_account))
            }
        }
    }
}

@Composable
private fun SubmitButton(busy: Boolean, register: Boolean, onSubmit: () -> Unit) {
    val label = when {
        busy -> R.string.auth_wait
        register -> R.string.auth_register
        else -> R.string.auth_enter
    }
    Button(onClick = onSubmit, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(label))
    }
}

fun AuthProblem.messageResource(): Int = when (this) {
    AuthProblem.InvalidEmail -> R.string.auth_invalid_email
    AuthProblem.MissingPassword -> R.string.auth_missing_password
    AuthProblem.WeakPassword -> R.string.auth_weak_password
    AuthProblem.InvalidCredentials -> R.string.auth_invalid_credentials
    AuthProblem.EmailNotConfirmed -> R.string.auth_email_not_confirmed
    AuthProblem.EmailInUse -> R.string.auth_email_in_use
    AuthProblem.RateLimited -> R.string.auth_rate_limited
    AuthProblem.MissingConfiguration -> R.string.auth_missing_configuration
    AuthProblem.Network -> R.string.auth_network
    AuthProblem.Storage -> R.string.auth_storage
    AuthProblem.Service -> R.string.auth_service
}
