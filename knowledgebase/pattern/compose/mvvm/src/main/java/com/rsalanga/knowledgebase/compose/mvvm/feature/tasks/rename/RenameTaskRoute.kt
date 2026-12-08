package com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.rename

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun RenameTaskRoute(onDismiss: () -> Unit, viewModel: RenameTaskViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnDismiss by rememberUpdatedState(onDismiss)
    LaunchedEffect(state.dismissed) {
        if (state.dismissed) {
            viewModel.dismissHandled()
            currentOnDismiss()
        }
    }
    RenameTaskScreen(
        state = state,
        name = viewModel.name,
        onSaveClick = viewModel::save,
        onCancelClick = onDismiss
    )
}
