package com.rsalanga.roadmap.shared.domain.plan.repository

import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import com.rsalanga.roadmap.shared.domain.plan.model.Session
import com.rsalanga.roadmap.shared.domain.plan.model.SessionDraft
import com.rsalanga.roadmap.shared.domain.plan.model.SessionId
import kotlinx.coroutines.flow.Flow

interface SessionRepository {

    /** A plan has at most one session; emits `null` when it has none. */
    fun observeSession(planId: PlanId): Flow<Session?>

    suspend fun save(draft: SessionDraft): AppResult<SessionId, DataError>

    suspend fun update(session: Session): AppResult<Unit, PlanError>

    suspend fun delete(id: SessionId): AppResult<Unit, PlanError>
}
