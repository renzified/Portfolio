package com.rsalanga.knowledgebase.compose.mvvm.domain.task

import com.rsalanga.knowledgebase.compose.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.mapError

/** MVVM-D5 / D6: the same title rule as [SaveTaskUseCase], from the same function. */
class RenameTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(id: TaskId, title: String): AppResult<Unit, TaskError> {
        val normalized = normalizeTaskTitle(title)
            ?: return AppResult.Failure(TaskError.EmptyTitle)
        return repository.rename(id, normalized).mapError(TaskError::Data)
    }
}
