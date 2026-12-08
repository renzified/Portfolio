package com.rsalanga.roadmap.shared.data.plan

import com.rsalanga.roadmap.shared.data.common.DataDispatchers
import com.rsalanga.roadmap.shared.data.common.safeCall
import com.rsalanga.roadmap.shared.data.plan.local.SessionDao
import com.rsalanga.roadmap.shared.data.plan.mapper.toDomain
import com.rsalanga.roadmap.shared.data.plan.mapper.toEntity
import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.common.map
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import com.rsalanga.roadmap.shared.domain.plan.model.Session
import com.rsalanga.roadmap.shared.domain.plan.model.SessionDraft
import com.rsalanga.roadmap.shared.domain.plan.model.SessionId
import com.rsalanga.roadmap.shared.domain.plan.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal class SessionRepositoryImpl(
    private val dao: SessionDao,
    private val dispatchers: DataDispatchers
) : SessionRepository {

    override fun observeSession(planId: PlanId): Flow<Session?> =
        dao.getByPlanId(planId.value).map { it?.toDomain() }.flowOn(dispatchers.default)

    override suspend fun save(draft: SessionDraft): AppResult<SessionId, DataError> =
        safeCall { dao.insert(draft.toEntity()) }.map(::SessionId)

    override suspend fun update(session: Session): AppResult<Unit, PlanError> =
        safeCall { dao.update(session.toEntity()) }.toAffectedRowResult()

    override suspend fun delete(id: SessionId): AppResult<Unit, PlanError> =
        safeCall { dao.deleteById(id.value) }.toAffectedRowResult()
}
