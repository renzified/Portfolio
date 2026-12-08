package com.rsalanga.knowledgebase.compose.mvvm.feature.signup

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.compose.mvvm.core.ui.asString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SignUpRoute(onBack: () -> Unit, viewModel: SignUpViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    state.userMessage?.let { message ->
        val text = message.asString()
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(text)
            viewModel.messageShown()
        }
    }
    SignUpScreen(
        state = state,
        email = viewModel.email, // TextFieldState passed down as-is
        password = viewModel.password,
        onSubmitClick = viewModel::submit,
        onBack = onBack,
        snackbarHostState = snackbarHostState
    )
}
