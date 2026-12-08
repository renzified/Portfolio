package com.rsalanga.roadmap.shared.domain.plan.repository

import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import com.rsalanga.roadmap.shared.domain.plan.model.Topic
import com.rsalanga.roadmap.shared.domain.plan.model.TopicDraft
import com.rsalanga.roadmap.shared.domain.plan.model.TopicId
import com.rsalanga.roadmap.shared.domain.plan.model.TopicStatus
import kotlinx.coroutines.flow.Flow

interface TopicRepository {

    /** Emits the plan's topics, each with its tasks. */
    fun observeTopics(planId: PlanId): Flow<List<Topic>>

    suspend fun save(draft: TopicDraft): AppResult<TopicId, DataError>

    suspend fun updateStatus(id: TopicId, status: TopicStatus): AppResult<Unit, PlanError>

    suspend fun delete(id: TopicId): AppResult<Unit, PlanError>
}
