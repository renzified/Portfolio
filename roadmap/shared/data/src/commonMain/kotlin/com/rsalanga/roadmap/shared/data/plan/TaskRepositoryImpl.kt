package com.rsalanga.roadmap.shared.data.plan

import com.rsalanga.roadmap.shared.data.common.DataDispatchers
import com.rsalanga.roadmap.shared.data.common.safeCall
import com.rsalanga.roadmap.shared.data.plan.local.TaskDao
import com.rsalanga.roadmap.shared.data.plan.mapper.toDomain
import com.rsalanga.roadmap.shared.data.plan.mapper.toEntity
import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.common.map
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.Task
import com.rsalanga.roadmap.shared.domain.plan.model.TaskDraft
import com.rsalanga.roadmap.shared.domain.plan.model.TaskId
import com.rsalanga.roadmap.shared.domain.plan.model.TaskStatus
import com.rsalanga.roadmap.shared.domain.plan.model.TopicId
import com.rsalanga.roadmap.shared.domain.plan.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal class TaskRepositoryImpl(
    private val dao: TaskDao,
    private val dispatchers: DataDispatchers
) : TaskRepository {

    override fun observeTasks(topicId: TopicId): Flow<List<Task>> =
        dao.getByTopicId(topicId.value).map { rows -> rows.map { it.toDomain() } }
            .flowOn(dispatchers.default)

    override suspend fun save(draft: TaskDraft): AppResult<TaskId, DataError> =
        safeCall { dao.insert(draft.toEntity()) }.map(::TaskId)

    override suspend fun updateStatus(id: TaskId, status: TaskStatus): AppResult<Unit, PlanError> =
        safeCall { dao.updateStatus(id.value, status.toEntity()) }.toAffectedRowResult()

    override suspend fun delete(id: TaskId): AppResult<Unit, PlanError> =
        safeCall { dao.deleteById(id.value) }.toAffectedRowResult()
}
