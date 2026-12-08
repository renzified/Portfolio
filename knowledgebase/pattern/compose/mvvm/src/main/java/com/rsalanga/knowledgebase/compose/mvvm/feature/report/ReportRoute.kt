package com.rsalanga.knowledgebase.compose.mvvm.feature.report

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.compose.mvvm.core.ui.asString
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ReportRoute(onBack: () -> Unit, viewModel: ReportViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    state.userMessage?.let { message ->
        val text = message.asString()
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(text)
            viewModel.messageShown()
        }
    }
    ReportScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onExportClick = viewModel::export,
        onBack = onBack
    )
}
