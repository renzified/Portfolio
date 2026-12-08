package com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.compose.mvvm.R
import com.rsalanga.knowledgebase.compose.mvvm.core.UiText
import com.rsalanga.knowledgebase.compose.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.compose.mvvm.core.messages.UserMessages
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.onFailure
import com.rsalanga.knowledgebase.compose.mvvm.domain.label.repository.LabelRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskId
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.repository.TaskRepository
import com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.common.toUi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * MVVM-P5 / N2: [taskId] comes from `TaskDetailKey` through the constructor (`parametersOf`).
 * It is fixed for the VM's lifetime; there is no `load(id)` call after creation (MVVM-E5).
 *
 * MVVM-N1: the key carries only the id. This VM observes the repository, so it always shows
 * the current task, including edits made on other screens.
 */
class TaskDetailViewModel(
    private val taskId: Long,
    private val repository: TaskRepository,
    labelRepository: LabelRepository,
    private val userMessages: UserMessages
) : ViewModel() {

    val uiState: StateFlow<TaskDetailUiState> = combine(
        repository.observeTask(TaskId(taskId)),
        labelRepository.observeLabels()
    ) { task, labels ->
        if (task == null) {
            TaskDetailUiState.NotFound
        } else {
            TaskDetailUiState.Content(task.toUi(labels.associate { it.id to it.name }))
        }
    }.stateIn(viewModelScope, WhileUiSubscribed, TaskDetailUiState.Loading)

    fun toggleDone() {
        viewModelScope.launch {
            // MVVM-D4: a failed write is a value. This screen has no message slot, so it uses
            // the app queue (MVVM-N6).
            repository.toggleDone(TaskId(taskId))
                .onFailure { userMessages.post(UiText.Res(R.string.error_generic)) }
        }
    }
}
