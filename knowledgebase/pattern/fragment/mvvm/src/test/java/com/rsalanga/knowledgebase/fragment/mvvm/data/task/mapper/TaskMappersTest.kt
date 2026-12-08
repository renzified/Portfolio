package com.rsalanga.knowledgebase.fragment.mvvm.data.task.mapper

import com.rsalanga.knowledgebase.fragment.mvvm.data.task.local.TaskEntity
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.mapper.toDomain
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.mapper.toDto
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.mapper.toEntity
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.remote.TaskDto
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Priority
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Task
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskId
import org.junit.Assert.assertEquals
import org.junit.Test

/** FMVVM-R7: mappers are pure, so they are tested with plain asserts. */
class TaskMappersTest {

    @Test
    fun `dto to entity to domain keeps every field`() {
        val dto = TaskDto(id = 7, title = "Ship it", isDone = true, priority = "high", labelId = 2)

        assertEquals(
            Task(TaskId(7), "Ship it", done = true, priority = Priority.High, labelId = 2),
            dto.toEntity().toDomain()
        )
    }

    @Test
    fun `an unknown or missing wire priority becomes Normal instead of crashing`() {
        val unknown = TaskDto(id = 1, title = "a", priority = "urgent")
        val missing = TaskDto(id = 2, title = "b", priority = null)

        assertEquals(Priority.Normal, unknown.toEntity().toDomain().priority)
        assertEquals(Priority.Normal, missing.toEntity().toDomain().priority)
    }

    @Test
    fun `entity to dto writes the wire spelling`() {
        val entity = TaskEntity(id = 3, title = "c", done = false, priorityCode = 0, labelId = null)

        assertEquals("low", entity.toDto().priority)
    }
}
