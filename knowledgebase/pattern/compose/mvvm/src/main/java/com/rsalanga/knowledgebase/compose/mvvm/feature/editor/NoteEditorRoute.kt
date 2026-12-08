package com.rsalanga.knowledgebase.compose.mvvm.feature.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NoteEditorRoute(onBack: () -> Unit, viewModel: NoteEditorViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentOnBack by rememberUpdatedState(onBack)
    val actions = remember(viewModel) {
        NoteEditorActions(
            onBold = viewModel::toggleBold,
            onItalic = viewModel::toggleItalic,
            onUnderline = viewModel::toggleUnderline,
            onUndo = viewModel::undo,
            onRedo = viewModel::redo,
            onClear = viewModel::clear,
            onSave = viewModel::save
        )
    }
    LaunchedEffect(state.closed) {
        if (state.closed) {
            viewModel.closeHandled()
            currentOnBack()
        }
    }
    NoteEditorScreen(state = state, body = viewModel.body, actions = actions, onBack = onBack)
}
