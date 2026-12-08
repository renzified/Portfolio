package com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.list

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.compose.mvvm.core.ui.asString
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskId
import org.koin.compose.viewmodel.koinViewModel

/**
 * MVVM-L2: the stateful half. Obtains the VM, collects state, wires lambdas and runs effects.
 * Navigation is passed IN as lambdas (MVVM-E5); the Route never touches the back stack.
 */
@Composable
fun TaskListRoute(
    selectedTaskId: Long?,
    onOpenTask: (Long) -> Unit,
    onAddTask: () -> Unit,
    onRenameTask: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: TaskListViewModel = koinViewModel()
) {
    // MVVM-L6
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val actions = remember(viewModel, onOpenTask, onAddTask, onRenameTask) {
        TaskListActions(
            onTaskClick = { id -> onOpenTask(id.value) }, // MVVM-E1: UI-only, VM not involved
            onAddClick = onAddTask,
            onToggleDone = viewModel::toggleDone, // MVVM-E2: method references to intents
            onDelete = viewModel::delete,
            onRename = { id -> onRenameTask(id.value) },
            onFilterSelect = viewModel::selectFilter,
            onRefreshClick = viewModel::refresh,
            onRetryClick = viewModel::retry
        )
    }

    // MVVM-E3 / E6: show the message, keyed on the outcome, then report it handled.
    val message = (state as? TaskListUiState.Content)?.userMessage
    if (message != null) {
        val text = message.asString()
        LaunchedEffect(message) {
            snackbarHostState.showSnackbar(text)
            viewModel.messageShown()
        }
    }

    TaskListScreen(
        state = state,
        selectedTaskId = selectedTaskId?.let { TaskId(it) },
        actions = actions,
        snackbarHostState = snackbarHostState,
        onBack = onBack
    )
}
