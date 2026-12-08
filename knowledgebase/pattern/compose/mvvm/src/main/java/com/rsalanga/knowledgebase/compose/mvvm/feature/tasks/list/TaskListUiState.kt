package com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.list

import com.rsalanga.knowledgebase.compose.mvvm.core.UiText
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskFilter
import com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.common.TaskUi

/**
 * MVVM-M1: exclusive phases are sealed; things shown on top of the content (refreshing,
 * snackbar) are flags inside [Content].
 * MVVM-M7: the VM starts from [Loading], never from `null`.
 */
sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    data class Error(val message: UiText) : TaskListUiState

    data class Content(
        // MVVM-M3: read-only List, never mutated after it is placed here.
        val tasks: List<TaskUi>,
        val filter: TaskFilter,
        val isRefreshing: Boolean = false,
        // MVVM-E3: one-off outcome, cleared by messageShown().
        val userMessage: UiText? = null
    ) : TaskListUiState {
        // MVVM-M2: derived, not stored.
        val isEmpty: Boolean get() = tasks.isEmpty()
    }
}
