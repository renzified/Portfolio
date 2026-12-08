package com.rsalanga.roadmap.shared.data.plan

import com.rsalanga.roadmap.shared.data.plan.local.TaskDao
import com.rsalanga.roadmap.shared.data.plan.local.TaskEntity
import com.rsalanga.roadmap.shared.data.testing.testDataDispatchers
import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.Task
import com.rsalanga.roadmap.shared.domain.plan.model.TaskDraft
import com.rsalanga.roadmap.shared.domain.plan.model.TaskId
import com.rsalanga.roadmap.shared.domain.plan.model.TaskStatus
import com.rsalanga.roadmap.shared.domain.plan.model.TopicId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest

/** MVVM-T5: the repository is tested on the JVM against a fake DAO, one layer down. */
class TaskRepositoryImplTest {

    private val dao = FakeTaskDao()

    @Test
    fun observesOnlyTheTopicsTasks() = runTest {
        val repository = TaskRepositoryImpl(dao, testDataDispatchers(testScheduler))
        repository.save(TaskDraft(TopicId(1), "Drill verbs"))
        repository.save(TaskDraft(TopicId(2), "Read chapter 1"))

        assertEquals(
            listOf(Task(TaskId(1), TaskStatus.PENDING, "Drill verbs")),
            repository.observeTasks(TopicId(1)).first()
        )
    }

    @Test
    fun updatesTheStatusOfAnExistingTask() = runTest {
        val repository = TaskRepositoryImpl(dao, testDataDispatchers(testScheduler))
        repository.save(TaskDraft(TopicId(1), "Drill verbs"))

        assertEquals(AppResult.Success(Unit), repository.updateStatus(TaskId(1), TaskStatus.DONE))
        assertEquals(TaskStatus.DONE, repository.observeTasks(TopicId(1)).first().single().status)
    }

    @Test
    fun updatingOrDeletingAMissingTaskIsNotFound() = runTest {
        val repository = TaskRepositoryImpl(dao, testDataDispatchers(testScheduler))

        assertEquals(
            AppResult.Failure(PlanError.NotFound),
            repository.updateStatus(TaskId(9), TaskStatus.DONE)
        )
        assertEquals(AppResult.Failure(PlanError.NotFound), repository.delete(TaskId(9)))
    }

    private class FakeTaskDao : TaskDao {
        private val rows = MutableStateFlow<List<TaskEntity>>(emptyList())

        override suspend fun insert(item: TaskEntity): Long {
            val id = (rows.value.maxOfOrNull { it.id } ?: 0) + 1
            rows.update { it + item.copy(id = id) }
            return id
        }

        override fun getByTopicId(topicId: Long): Flow<List<TaskEntity>> =
            rows.map { all -> all.filter { it.topicId == topicId } }

        override suspend fun updateStatus(id: Long, status: TaskEntity.Status): Int {
            var changed = 0
            rows.update { all ->
                all.map { if (it.id == id) it.copy(status = status).also { changed++ } else it }
            }
            return changed
        }

        override suspend fun deleteById(id: Long): Int {
            val before = rows.value.size
            rows.update { all -> all.filterNot { it.id == id } }
            return before - rows.value.size
        }
    }
}
