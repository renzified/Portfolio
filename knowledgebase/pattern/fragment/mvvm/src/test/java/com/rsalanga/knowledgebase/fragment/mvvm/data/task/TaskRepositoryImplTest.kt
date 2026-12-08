package com.rsalanga.knowledgebase.fragment.mvvm.data.task

import com.rsalanga.knowledgebase.fragment.mvvm.data.task.local.InMemoryTaskDao
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.remote.TaskDto
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.remote.TaskRemoteDataSource
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Priority
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskDraft
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskFilter
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskId
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * FMVVM-R1 – R4: a repository is tested against fake *data sources*, with domain types in and
 * domain types out. The test never sees a DTO leave the repository.
 */
class TaskRepositoryImplTest {

    private val remote = FakeTaskRemoteDataSource()
    private val dao = InMemoryTaskDao(initial = emptyList())
    private val repository = TaskRepositoryImpl(remote, dao)

    @Test
    fun `refresh stores remote tasks locally and reads emit domain models`() = runTest {
        remote.tasks = listOf(TaskDto(id = 1, title = "From server", priority = "high"))

        assertEquals(AppResult.Success(Unit), repository.refresh())

        val task = repository.observeTasks(TaskFilter.All).first().single()
        assertEquals(TaskId(1), task.id)
        assertEquals(Priority.High, task.priority)
    }

    @Test
    fun `a thrown IOException comes out as DataError Network`() = runTest {
        remote.failWith = IOException("offline")

        assertEquals(AppResult.Failure(DataError.Network), repository.refresh())
    }

    @Test
    fun `a write goes to the remote and the cache`() = runTest {
        val result = repository.save(TaskDraft(null, "New", Priority.Low, labelId = null))

        val id = (result as AppResult.Success).data
        assertEquals("New", remote.tasks.single { it.id == id.value }.title)
        assertEquals("New", repository.observeTask(id).first()?.title)
    }
}

private class FakeTaskRemoteDataSource : TaskRemoteDataSource {
    var tasks: List<TaskDto> = emptyList()
    var failWith: Exception? = null

    override suspend fun fetchTasks(): List<TaskDto> {
        failWith?.let { throw it }
        return tasks
    }

    override suspend fun upsert(task: TaskDto) {
        tasks = tasks.filterNot { it.id == task.id } + task
    }

    override suspend fun delete(id: Long) {
        tasks = tasks.filterNot { it.id == id }
    }
}
