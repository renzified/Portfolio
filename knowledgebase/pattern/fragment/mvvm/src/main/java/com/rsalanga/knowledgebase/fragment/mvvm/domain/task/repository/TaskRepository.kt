package com.rsalanga.knowledgebase.fragment.mvvm.domain.task.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Task
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskDraft
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskFilter
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskId
import kotlinx.coroutines.flow.Flow

/**
 * FMVVM-D3: the interface lives in the **domain**; the implementation lives in data
 * (`TaskRepositoryImpl`). It speaks only domain types: no `TaskDto`, no `TaskEntity`.
 *
 * - Reads are `Flow`s (`observeX`) so every screen sees every change (FMVVM-V4 / N5).
 * - Writes are `suspend`, main-safe (FMVVM-P4 / R5) and return a typed result (FMVVM-D4).
 * - It stores what it is given. Business rules (a title can't be blank) are not its job:
 *   see [SaveTaskUseCase] (FMVVM-D6).
 */
interface TaskRepository {
    fun observeTasks(filter: TaskFilter): Flow<List<Task>>

    fun observeTask(id: TaskId): Flow<Task?>

    suspend fun refresh(): AppResult<Unit, DataError>

    suspend fun toggleDone(id: TaskId): AppResult<Unit, DataError>

    suspend fun save(draft: TaskDraft): AppResult<TaskId, DataError>

    suspend fun rename(id: TaskId, title: String): AppResult<Unit, DataError>

    suspend fun delete(id: TaskId): AppResult<Unit, DataError>
}
