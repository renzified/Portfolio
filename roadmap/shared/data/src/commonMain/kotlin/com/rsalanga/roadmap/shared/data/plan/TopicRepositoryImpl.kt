package com.rsalanga.roadmap.shared.data.plan

import com.rsalanga.roadmap.shared.data.common.DataDispatchers
import com.rsalanga.roadmap.shared.data.common.safeCall
import com.rsalanga.roadmap.shared.data.plan.local.TopicDao
import com.rsalanga.roadmap.shared.data.plan.mapper.toDomain
import com.rsalanga.roadmap.shared.data.plan.mapper.toEntity
import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.common.map
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import com.rsalanga.roadmap.shared.domain.plan.model.Topic
import com.rsalanga.roadmap.shared.domain.plan.model.TopicDraft
import com.rsalanga.roadmap.shared.domain.plan.model.TopicId
import com.rsalanga.roadmap.shared.domain.plan.model.TopicStatus
import com.rsalanga.roadmap.shared.domain.plan.repository.TopicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal class TopicRepositoryImpl(
    private val dao: TopicDao,
    private val dispatchers: DataDispatchers
) : TopicRepository {

    override fun observeTopics(planId: PlanId): Flow<List<Topic>> =
        dao.getWithTasksByPlanId(planId.value).map { rows -> rows.map { it.toDomain() } }
            .flowOn(dispatchers.default)

    override suspend fun save(draft: TopicDraft): AppResult<TopicId, DataError> =
        safeCall { dao.insert(draft.toEntity()) }.map(::TopicId)

    override suspend fun updateStatus(
        id: TopicId,
        status: TopicStatus
    ): AppResult<Unit, PlanError> =
        safeCall { dao.updateStatus(id.value, status.toEntity()) }.toAffectedRowResult()

    override suspend fun delete(id: TopicId): AppResult<Unit, PlanError> =
        safeCall { dao.deleteById(id.value) }.toAffectedRowResult()
}
