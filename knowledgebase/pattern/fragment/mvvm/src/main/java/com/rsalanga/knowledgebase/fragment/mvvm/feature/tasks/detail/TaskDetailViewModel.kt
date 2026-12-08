package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.detail

import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.core.messages.UserMessages
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.onFailure
import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.repository.LabelRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskId
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.repository.TaskRepository
import com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.common.toUi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * FMVVM-P5 / N2: [taskId] comes from `TaskDetailKey` through the constructor, decoded with
 * `SavedStateHandle.toRoute()` in the Koin definition (`di/ViewModelModule.kt`).
 * It is fixed for the VM's lifetime; there is no `load(id)` call after creation (FMVVM-E5).
 *
 * FMVVM-N1: the key carries only the id. This VM observes the repository, so it always shows
 * the current task, including edits made on other screens.
 */
class TaskDetailViewModel(
    /** Public: the Fragment needs it to open the editor for this task (FMVVM-N1). */
    val taskId: Long,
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
            // FMVVM-D4: a failed write is a value. This screen has no message slot, so it uses
            // the app queue (FMVVM-N6).
            repository.toggleDone(TaskId(taskId))
                .onFailure { userMessages.post(UiText.Res(R.string.error_generic)) }
        }
    }
}
