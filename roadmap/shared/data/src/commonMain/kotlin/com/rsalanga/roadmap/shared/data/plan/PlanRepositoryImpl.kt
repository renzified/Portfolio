package com.rsalanga.roadmap.shared.data.plan

import com.rsalanga.roadmap.shared.data.common.DataDispatchers
import com.rsalanga.roadmap.shared.data.common.safeCall
import com.rsalanga.roadmap.shared.data.plan.local.PlanDao
import com.rsalanga.roadmap.shared.data.plan.mapper.toDomain
import com.rsalanga.roadmap.shared.data.plan.mapper.toEntity
import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.common.map
import com.rsalanga.roadmap.shared.domain.plan.model.Plan
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDraft
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import com.rsalanga.roadmap.shared.domain.plan.repository.PlanRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

/**
 * MVVM-R1: implements the domain interface and is the source of truth for plans. Entities stay
 * inside `data/` (MVVM-A4) and every DAO call goes through [safeCall] (MVVM-R4).
 */
internal class PlanRepositoryImpl(
    private val dao: PlanDao,
    private val dispatchers: DataDispatchers
) : PlanRepository {

    override fun observePlans(): Flow<List<Plan>> =
        dao.getAll().map { rows -> rows.map { it.toDomain() } }.flowOn(dispatchers.default)

    override fun observePlan(id: PlanId): Flow<Plan?> =
        dao.getById(id.value).map { it?.toDomain() }.flowOn(dispatchers.default)

    override suspend fun save(draft: PlanDraft): AppResult<PlanId, DataError> =
        safeCall { dao.insert(draft.toEntity()) }.map(::PlanId)

    override suspend fun delete(id: PlanId): AppResult<Unit, PlanError> =
        safeCall { dao.deleteById(id.value) }.toAffectedRowResult()
}
