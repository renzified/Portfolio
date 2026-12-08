package com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import com.rsalanga.knowledgebase.compose.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.compose.mvvm.core.designsystem.component.ErrorState
import com.rsalanga.knowledgebase.compose.mvvm.core.designsystem.component.FullScreenLoading
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskFilter
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskId
import com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.list.components.TaskListContent

/**
 * MVVM-E2: more than six actions → one stable holder instead of a long lambda list (and
 * instead of an MVI-style Action sealed class).
 */
@Suppress("LongParameterList") // A holder of lambdas is the point of this class.
@Immutable
data class TaskListActions(
    val onTaskClick: (TaskId) -> Unit,
    val onAddClick: () -> Unit,
    val onToggleDone: (TaskId) -> Unit,
    val onDelete: (TaskId) -> Unit,
    val onRename: (TaskId) -> Unit,
    val onFilterSelect: (TaskFilter) -> Unit,
    val onRefreshClick: () -> Unit,
    val onRetryClick: () -> Unit
)

/**
 * MVVM-L2 / L3: the stateless half. State + lambdas only — no ViewModel, no Flow, no
 * repository. Previewable (TaskListPreviews.kt) and testable without a VM (MVVM-T4).
 */
@Composable
fun TaskListScreen(
    state: TaskListUiState,
    selectedTaskId: TaskId?,
    actions: TaskListActions,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(
        title = "Tasks",
        onBack = onBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = actions.onAddClick) { Text("New task") }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (state) {
                TaskListUiState.Loading -> FullScreenLoading()
                is TaskListUiState.Error -> ErrorState(state.message, actions.onRetryClick)
                is TaskListUiState.Content -> TaskListContent(state, selectedTaskId, actions)
            }
        }
    }
}
