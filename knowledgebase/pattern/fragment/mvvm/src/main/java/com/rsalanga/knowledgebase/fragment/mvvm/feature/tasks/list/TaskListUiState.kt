package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.list

import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskFilter
import com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.common.TaskUi

/**
 * FMVVM-M1: exclusive phases are sealed; things shown on top of the content (refreshing,
 * snackbar) are flags inside [Content].
 * FMVVM-M7: the VM starts from [Loading], never from `null`.
 */
sealed interface TaskListUiState {
    data object Loading : TaskListUiState

    data class Error(val message: UiText) : TaskListUiState

    data class Content(
        // FMVVM-M3: read-only List, never mutated after it is placed here.
        val tasks: List<TaskUi>,
        val filter: TaskFilter,
        val isRefreshing: Boolean = false,
        // FMVVM-E3: one-off outcome, cleared by messageShown().
        val userMessage: UiText? = null
    ) : TaskListUiState {
        // FMVVM-M2: derived, not stored.
        val isEmpty: Boolean get() = tasks.isEmpty()
    }
}
