package com.rsalanga.roadmap.shared.domain.plan.model

data class Topic(val id: TopicId, val status: TopicStatus, val name: String, val tasks: List<Task>)
