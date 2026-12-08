package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.detail

import com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.common.TaskUi

sealed interface TaskDetailUiState {
    data object Loading : TaskDetailUiState

    /** The task was deleted elsewhere while this screen was open (FMVVM-N5: we observe). */
    data object NotFound : TaskDetailUiState

    data class Content(val task: TaskUi) : TaskDetailUiState
}
