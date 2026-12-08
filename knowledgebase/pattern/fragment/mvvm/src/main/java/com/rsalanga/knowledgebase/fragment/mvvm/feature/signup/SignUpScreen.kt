package com.rsalanga.knowledgebase.fragment.mvvm.feature.signup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.asString

private const val MAX_EMAIL_LENGTH = 64

@Composable
fun SignUpScreen(
    state: SignUpUiState,
    email: TextFieldState,
    password: TextFieldState,
    onSubmitClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState? = null
) {
    val emailError = state.emailError
    DemoScaffold(
        title = "Sign up",
        onBack = onBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                state = email,
                label = { Text("Email") },
                isError = emailError != null,
                supportingText = if (emailError != null) {
                    { Text(emailError.asString()) }
                } else {
                    null
                },
                // Input rules are an InputTransformation, not the VM rewriting text.
                inputTransformation = InputTransformation.maxLength(MAX_EMAIL_LENGTH),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedSecureTextField(
                state = password,
                label = { Text("Password (8+ characters)") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = onSubmitClick, enabled = state.canSubmit) {
                Text(if (state.isSubmitting) "Signing up…" else "Sign up")
            }
            RuleNote("I1: both fields are VM-owned TextFieldState. Try taken@example.com.")
        }
    }
}
