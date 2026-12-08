package com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.rename

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.compose.mvvm.R
import com.rsalanga.knowledgebase.compose.mvvm.core.UiText
import com.rsalanga.knowledgebase.compose.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.fold
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskError
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskId
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.repository.TaskRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.usecase.RenameTaskUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVVM-V7: "Rename" is a dialog *destination* (`RenameTaskKey`, shown by DialogSceneStrategy)
 * with its own data and logic (it saves), so it gets its own ViewModel — unlike the confirm
 * delete dialog in the list, which is just UI state.
 */
class RenameTaskViewModel(
    private val taskId: Long,
    private val repository: TaskRepository,
    private val renameTask: RenameTaskUseCase
) : ViewModel() {

    val name = TextFieldState()
    private val outcome = MutableStateFlow(RenameTaskUiState())
    private var prefilled = false

    private val prefill = flow {
        if (!prefilled) {
            repository.observeTask(TaskId(taskId)).first()?.let { task ->
                name.setTextAndPlaceCursorAtEnd(task.title)
            }
            prefilled = true
        }
        emit(Unit)
    }

    val uiState: StateFlow<RenameTaskUiState> = combine(
        prefill,
        snapshotFlow { name.text.isNotBlank() },
        outcome
    ) { _, hasName, current -> current.copy(canSave = hasName && !current.isSaving) }
        .stateIn(viewModelScope, WhileUiSubscribed, RenameTaskUiState())

    fun save() {
        val newName = name.text.toString()
        outcome.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            // MVVM-D5: the title rule runs in the use case, not here.
            val result = renameTask(TaskId(taskId), newName)
            outcome.update {
                result.fold(
                    onSuccess = { _ -> it.copy(isSaving = false, dismissed = true) },
                    onFailure = { error ->
                        val message = when (error) {
                            TaskError.EmptyTitle -> R.string.rename_failed
                            is TaskError.Data -> R.string.save_failed
                        }
                        it.copy(isSaving = false, error = UiText.Res(message))
                    }
                )
            }
        }
    }

    fun dismissHandled() = outcome.update { it.copy(dismissed = false) }
}
