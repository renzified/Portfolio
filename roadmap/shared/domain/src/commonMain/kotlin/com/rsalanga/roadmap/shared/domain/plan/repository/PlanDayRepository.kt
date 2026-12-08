package com.rsalanga.roadmap.shared.domain.plan.repository

import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDay
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDayDraft
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDayId
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import kotlinx.coroutines.flow.Flow

interface PlanDayRepository {

    fun observePlanDays(planId: PlanId): Flow<List<PlanDay>>

    suspend fun save(draft: PlanDayDraft): AppResult<PlanDayId, DataError>

    suspend fun delete(id: PlanDayId): AppResult<Unit, PlanError>

    /** Removes every day of the plan; succeeds even when the plan has no days. */
    suspend fun deleteForPlan(planId: PlanId): AppResult<Unit, DataError>
}
