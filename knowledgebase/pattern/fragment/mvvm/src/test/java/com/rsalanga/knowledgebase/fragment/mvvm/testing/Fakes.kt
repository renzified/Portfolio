package com.rsalanga.knowledgebase.fragment.mvvm.testing

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.map
import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.Label
import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.LabelRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.Profile
import com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.ProfileRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.Task
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.TaskDraft
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.TaskFilter
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.TaskId
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * FMVVM-T1: hand-written fakes of the repository interfaces, not mocks, so tests drive real
 * flows. Each exposes knobs for the paths the test wants.
 *
 * FMVVM-D7: use cases are never faked. Tests build the real one around a fake repository
 * (`SaveTaskUseCase(FakeTaskRepository())`), so the business rule is exercised too.
 */
class FakeTaskRepository : TaskRepository {
    private val tasks = MutableStateFlow<List<Task>>(emptyList())

    var refreshResult: AppResult<Unit, DataError> = AppResult.Success(Unit)
    var saveResult: AppResult<Unit, DataError> = AppResult.Success(Unit)

    /** When set, observeTasks() fails with it — drives the Error phase. */
    var observeError: Throwable? = null
    val savedDrafts = mutableListOf<TaskDraft>()

    fun emit(list: List<Task>) {
        tasks.value = list
    }

    override fun observeTasks(filter: TaskFilter): Flow<List<Task>> {
        val error = observeError
        return if (error != null) {
            flow { throw error }
        } else {
            tasks.map { list -> list.filter(filter::matches) }
        }
    }

    override fun observeTask(id: TaskId): Flow<Task?> =
        tasks.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun refresh(): AppResult<Unit, DataError> = refreshResult

    override suspend fun toggleDone(id: TaskId): AppResult<Unit, DataError> {
        tasks.update { list -> list.map { if (it.id == id) it.copy(done = !it.done) else it } }
        return AppResult.Success(Unit)
    }

    override suspend fun save(draft: TaskDraft): AppResult<TaskId, DataError> {
        savedDrafts += draft
        return saveResult.map { draft.id ?: TaskId(NEW_ID) }
    }

    override suspend fun rename(id: TaskId, title: String): AppResult<Unit, DataError> =
        AppResult.Success(Unit)

    override suspend fun delete(id: TaskId): AppResult<Unit, DataError> {
        tasks.update { list -> list.filterNot { it.id == id } }
        return AppResult.Success(Unit)
    }

    companion object {
        const val NEW_ID = 99L
    }
}

class FakeLabelRepository(labels: List<Label> = listOf(Label(1, "Home"), Label(2, "Work"))) :
    LabelRepository {
    private val labels = MutableStateFlow(labels)

    override fun observeLabels(): Flow<List<Label>> = labels
}

class FakeProfileRepository : ProfileRepository {
    var nextResult: AppResult<Profile, DataError> = AppResult.Failure(DataError.Network)
    var calls = 0
        private set

    override suspend fun loadProfile(): AppResult<Profile, DataError> {
        calls++
        return nextResult
    }
}

fun task(id: Long, title: String = "Task $id", done: Boolean = false, labelId: Long? = null) =
    Task(id = TaskId(id), title = title, done = done, labelId = labelId)
