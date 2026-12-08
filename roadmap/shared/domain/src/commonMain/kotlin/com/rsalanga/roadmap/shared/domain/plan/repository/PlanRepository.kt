package com.rsalanga.roadmap.shared.domain.plan.repository

import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.plan.model.Plan
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDraft
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import kotlinx.coroutines.flow.Flow

/**
 * MVVM-D3: reads are `observeX(): Flow`, writes are `suspend` and return a typed [AppResult].
 * The implementation lives in `:roadmap:shared:data`.
 */
interface PlanRepository {

    fun observePlans(): Flow<List<Plan>>

    /** Emits `null` when the plan does not exist or has been deleted. */
    fun observePlan(id: PlanId): Flow<Plan?>

    suspend fun save(draft: PlanDraft): AppResult<PlanId, DataError>

    suspend fun delete(id: PlanId): AppResult<Unit, PlanError>
}
