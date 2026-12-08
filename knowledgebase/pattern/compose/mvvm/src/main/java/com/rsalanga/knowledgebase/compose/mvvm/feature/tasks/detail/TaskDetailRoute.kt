package com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TaskDetailRoute(onEdit: () -> Unit, onBack: () -> Unit, viewModel: TaskDetailViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TaskDetailScreen(
        state = state,
        onToggleDone = viewModel::toggleDone,
        onEditClick = onEdit,
        onBack = onBack
    )
}
