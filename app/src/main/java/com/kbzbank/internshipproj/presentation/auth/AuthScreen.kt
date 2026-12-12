package com.kbzbank.internshipproj.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kbzbank.internshipproj.presentation.theme.InternShipProjTheme

private val AuthBackground = Color(0xFF1D1F2C)
private val SecondaryText = Color(0xFFB6B7C3)
private val ErrorText = Color(0xFFFF9292)

@Composable
fun AuthScreen(viewModel: AuthViewModel, mode: AuthMode, onModeSwitch: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(mode) { viewModel.onAction(AuthAction.ModeSelected(mode)) }
    AuthContent(state = state.copy(mode = mode), onAction = viewModel::onAction, onModeSwitch = onModeSwitch)
}

@Composable
private fun AuthContent(
    state: AuthUiState,
    onAction: (AuthAction) -> Unit,
    onModeSwitch: () -> Unit
) {
    val isRegistering = state.mode == AuthMode.Register

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        AuthHeader(isRegistering, state.isPreviewMode)
        Spacer(Modifier.height(32.dp))
        AuthFields(state = state, onAction = onAction)

        state.error?.let { error ->
            Spacer(Modifier.height(12.dp))
            Text(error, color = ErrorText)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onAction(AuthAction.Submit) },
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(if (isRegistering) "Register" else "Log in")
            }
        }

        Spacer(Modifier.height(8.dp))
        TextButton(
            onClick = onModeSwitch,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(if (isRegistering) "Already have an account? Log in" else "New here? Register")
        }
    }
}

@Composable
private fun AuthHeader(isRegistering: Boolean, isPreviewMode: Boolean) {
    Text(
        text = if (isRegistering) "Create account" else "Welcome back",
        color = Color.White,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = when {
            isRegistering -> "Register to explore movies"
            isPreviewMode -> "Preview mode: tap Log in to explore movies"
            else -> "Log in to explore movies"
        },
        color = SecondaryText
    )
}

@Composable
private fun AuthFields(state: AuthUiState, onAction: (AuthAction) -> Unit) {
    if (state.mode == AuthMode.Register) {
        OutlinedTextField(
            value = state.name,
            onValueChange = { onAction(AuthAction.NameChanged(it)) },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
    }

    OutlinedTextField(
        value = state.email,
        onValueChange = { onAction(AuthAction.EmailChanged(it)) },
        label = { Text("Email") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = state.password,
        onValueChange = { onAction(AuthAction.PasswordChanged(it)) },
        label = { Text("Password") },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true, widthDp = 393, heightDp = 760)
@Composable
private fun LoginPreview() {
    InternShipProjTheme(darkTheme = true, dynamicColor = false) {
        AuthContent(state = AuthUiState(mode = AuthMode.Login), onAction = {}, onModeSwitch = {})
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 760)
@Composable
private fun RegisterPreview() {
    InternShipProjTheme(darkTheme = true, dynamicColor = false) {
        AuthContent(state = AuthUiState(mode = AuthMode.Register), onAction = {}, onModeSwitch = {})
    }
}
