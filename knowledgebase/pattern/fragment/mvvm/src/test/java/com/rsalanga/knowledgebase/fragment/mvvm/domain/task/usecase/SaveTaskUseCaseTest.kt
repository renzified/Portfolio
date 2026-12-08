package com.rsalanga.knowledgebase.fragment.mvvm.domain.task.usecase

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Priority
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskDraft
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.usecase.SaveTaskUseCase
import com.rsalanga.knowledgebase.fragment.mvvm.testing.FakeTaskRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** FMVVM-D5 / D6: a use case is plain Kotlin, tested with a fake repository and no Android. */
class SaveTaskUseCaseTest {

    private val repository = FakeTaskRepository()
    private val saveTask = SaveTaskUseCase(repository)

    private fun draft(title: String) = TaskDraft(null, title, Priority.Normal, labelId = null)

    @Test
    fun `a blank title is rejected before the repository is called`() = runTest {
        val result = saveTask(draft("   "))

        assertEquals(AppResult.Failure(TaskError.EmptyTitle), result)
        assertTrue(repository.savedDrafts.isEmpty())
    }

    @Test
    fun `the title is normalized once, in the domain`() = runTest {
        saveTask(draft("  Buy milk  "))

        assertEquals("Buy milk", repository.savedDrafts.single().title)
    }

    @Test
    fun `a data failure is wrapped, not flattened`() = runTest {
        repository.saveResult = AppResult.Failure(DataError.Network)

        val result = saveTask(draft("Buy milk"))

        assertEquals(AppResult.Failure(TaskError.Data(DataError.Network)), result)
    }
}
