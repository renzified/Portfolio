package com.rsalanga.roadmap.shared.domain.plan.model

/** MVVM-A3: a write model. A task that doesn't exist yet has no id. */
data class TaskDraft(
    val topicId: TopicId,
    val details: String,
    val status: TaskStatus = TaskStatus.PENDING
)
