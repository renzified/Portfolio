package com.rsalanga.roadmap.shared.data.plan.local

import androidx.room.Embedded
import androidx.room.Relation

internal data class TopicWithTasks(
    @Embedded val topic: TopicEntity,
    @Relation(parentColumn = TopicEntity.ID, entityColumn = TaskEntity.TOPIC_ID)
    val tasks: List<TaskEntity>
)
