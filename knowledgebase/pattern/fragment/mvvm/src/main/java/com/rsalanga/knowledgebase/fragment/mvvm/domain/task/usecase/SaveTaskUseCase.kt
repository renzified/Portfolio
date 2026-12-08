package com.rsalanga.knowledgebase.fragment.mvvm.domain.task.usecase

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.mapError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskDraft
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskId
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.normalizeTaskTitle
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.repository.TaskRepository

/**
 * FMVVM-D5: a use case exists because it **adds logic**: it applies the title rule
 * ([normalizeTaskTitle]) before anything is stored. A use case that only forwarded to
 * `repository.save()` would not be written.
 *
 * FMVVM-D7: named `VerbNounUseCase`, one public `operator fun invoke`, stateless, built by Koin
 * with `factory`. It depends on repository *interfaces* only.
 */
class SaveTaskUseCase(private val repository: TaskRepository) {
    suspend operator fun invoke(draft: TaskDraft): AppResult<TaskId, TaskError> {
        val title = normalizeTaskTitle(draft.title)
            ?: return AppResult.Failure(TaskError.EmptyTitle)
        return repository.save(draft.copy(title = title)).mapError(TaskError::Data)
    }
}
