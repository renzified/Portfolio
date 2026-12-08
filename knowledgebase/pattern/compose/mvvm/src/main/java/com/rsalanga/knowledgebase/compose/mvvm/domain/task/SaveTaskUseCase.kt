package com.rsalanga.knowledgebase.compose.mvvm.domain.task

import com.rsalanga.knowledgebase.compose.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.mapError

/**
 * MVVM-D5: a use case exists because it **adds logic**: it applies the title rule
 * ([normalizeTaskTitle]) before anything is stored. A use case that only forwarded to
 * `repository.save()` would not be written.
 *
 * MVVM-D7: named `VerbNounUseCase`, one public `operator fun invoke`, stateless, built by Koin
 * with `factory`. It depends on repository *interfaces* only.
 */
class SaveTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(draft: TaskDraft): AppResult<TaskId, TaskError> {
        val title = normalizeTaskTitle(draft.title)
            ?: return AppResult.Failure(TaskError.EmptyTitle)
        return repository.save(draft.copy(title = title)).mapError(TaskError::Data)
    }
}
