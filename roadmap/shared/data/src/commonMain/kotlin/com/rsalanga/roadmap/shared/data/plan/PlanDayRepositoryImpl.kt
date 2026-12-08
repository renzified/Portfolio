package com.rsalanga.roadmap.shared.data.plan

import com.rsalanga.roadmap.shared.data.common.DataDispatchers
import com.rsalanga.roadmap.shared.data.common.safeCall
import com.rsalanga.roadmap.shared.data.plan.local.PlanDayDao
import com.rsalanga.roadmap.shared.data.plan.mapper.toDomain
import com.rsalanga.roadmap.shared.data.plan.mapper.toEntity
import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.common.map
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDay
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDayDraft
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDayId
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import com.rsalanga.roadmap.shared.domain.plan.repository.PlanDayRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

internal class PlanDayRepositoryImpl(
    private val dao: PlanDayDao,
    private val dispatchers: DataDispatchers
) : PlanDayRepository {

    override fun observePlanDays(planId: PlanId): Flow<List<PlanDay>> =
        dao.getByPlanId(planId.value).map { rows -> rows.map { it.toDomain() } }
            .flowOn(dispatchers.default)

    override suspend fun save(draft: PlanDayDraft): AppResult<PlanDayId, DataError> =
        safeCall { dao.insert(draft.toEntity()) }.map(::PlanDayId)

    override suspend fun delete(id: PlanDayId): AppResult<Unit, PlanError> =
        safeCall { dao.deleteById(id.value) }.toAffectedRowResult()

    override suspend fun deleteForPlan(planId: PlanId): AppResult<Unit, DataError> =
        safeCall { dao.deleteByPlanId(planId.value) }.map { }
}
