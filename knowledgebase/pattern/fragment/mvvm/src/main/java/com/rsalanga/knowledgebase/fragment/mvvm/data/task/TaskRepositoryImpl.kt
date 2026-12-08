package com.rsalanga.knowledgebase.fragment.mvvm.data.task

import com.rsalanga.knowledgebase.fragment.mvvm.data.common.safeCall
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.local.TaskDao
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.mapper.toDomain
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.mapper.toDto
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.mapper.toEntity
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.remote.TaskRemoteDataSource
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Task
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskDraft
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskFilter
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskId
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * FMVVM-R1: implements the domain interface and is the single source of truth for tasks
 * (FMVVM-V4). Koin `single`.
 *
 * FMVVM-R3 (offline-first):
 * - **Reads** come from the local store only. The UI sees cached data at once and every change
 *   on any screen, because the DAO's flow emits (FMVVM-N5).
 * - **refresh()** pulls from the remote and replaces the cache; the read flows then emit.
 * - **Writes** go to the remote first, then to the cache, so a refresh never undoes them.
 *
 * FMVVM-A4: `TaskDto` and `TaskEntity` appear in this class and in `mapper/`, and nowhere
 * outside `data/`. Every public function takes and returns domain types.
 * FMVVM-R4: every data-source call is wrapped in [safeCall]; no exception escapes.
 */
class TaskRepositoryImpl(private val remote: TaskRemoteDataSource, private val dao: TaskDao) :
    TaskRepository {
    override fun observeTasks(filter: TaskFilter): Flow<List<Task>> =
        dao.observeAll().map { rows -> rows.map { it.toDomain() }.filter(filter::matches) }
    override fun observeTask(id: TaskId): Flow<Task?> =
        dao.observeById(id.value).map { row -> row?.toDomain() }
    override suspend fun refresh(): AppResult<Unit, DataError> = safeCall {
        val fresh = remote.fetchTasks()
        dao.replaceAll(fresh.map { it.toEntity() })
    }
    override suspend fun toggleDone(id: TaskId): AppResult<Unit, DataError> = safeCall {
        val row = dao.getById(id.value) ?: return@safeCall
        val updated = row.copy(done = !row.done)
        remote.upsert(updated.toDto())
        dao.upsert(updated)
    }
    override suspend fun save(draft: TaskDraft): AppResult<TaskId, DataError> = safeCall {
        val id = draft.id ?: TaskId(nextId())
        val done = dao.getById(id.value)?.done ?: false
        val row = draft.toEntity(id, done)
        remote.upsert(row.toDto())
        dao.upsert(row)
        id
    }
    override suspend fun rename(id: TaskId, title: String): AppResult<Unit, DataError> = safeCall {
        val row = dao.getById(id.value) ?: return@safeCall
        val updated = row.copy(title = title)
        remote.upsert(updated.toDto())
        dao.upsert(updated)
    }
    override suspend fun delete(id: TaskId): AppResult<Unit, DataError> = safeCall {
        remote.delete(id.value)
        dao.deleteById(id.value)
    }

    /** A real backend would assign the id; the in-memory one lets the client pick it. */
    private suspend fun nextId(): Long = (dao.observeAll().first().maxOfOrNull { it.id } ?: 0) + 1
}
