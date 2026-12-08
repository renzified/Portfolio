package com.rsalanga.knowledgebase.compose.mvvm.domain.task.repository

import com.rsalanga.knowledgebase.compose.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.Task
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskDraft
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskFilter
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskId
import kotlinx.coroutines.flow.Flow

/**
 * MVVM-D3: the interface lives in the **domain**; the implementation lives in data
 * (`TaskRepositoryImpl`). It speaks only domain types: no `TaskDto`, no `TaskEntity`.
 *
 * - Reads are `Flow`s (`observeX`) so every screen sees every change (MVVM-V4 / N5).
 * - Writes are `suspend`, main-safe (MVVM-P4 / R5) and return a typed result (MVVM-D4).
 * - It stores what it is given. Business rules (a title can't be blank) are not its job:
 *   see [SaveTaskUseCase] (MVVM-D6).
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
