package com.rsalanga.roadmap.shared.domain.plan.model

/** MVVM-A3: a write model. A topic that doesn't exist yet has no id. */
data class TopicDraft(
    val planId: PlanId,
    val name: String,
    val status: TopicStatus = TopicStatus.PENDING
)
