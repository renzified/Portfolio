package com.rsalanga.roadmap.shared.domain.plan.repository

import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.Task
import com.rsalanga.roadmap.shared.domain.plan.model.TaskDraft
import com.rsalanga.roadmap.shared.domain.plan.model.TaskId
import com.rsalanga.roadmap.shared.domain.plan.model.TaskStatus
import com.rsalanga.roadmap.shared.domain.plan.model.TopicId
import kotlinx.coroutines.flow.Flow

interface TaskRepository {

    fun observeTasks(topicId: TopicId): Flow<List<Task>>

    suspend fun save(draft: TaskDraft): AppResult<TaskId, DataError>

    suspend fun updateStatus(id: TaskId, status: TaskStatus): AppResult<Unit, PlanError>

    suspend fun delete(id: TaskId): AppResult<Unit, PlanError>
}
