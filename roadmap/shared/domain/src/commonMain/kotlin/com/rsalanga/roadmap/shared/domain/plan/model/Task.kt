package com.rsalanga.roadmap.shared.domain.plan.model

data class Task(val id: TaskId, val status: TaskStatus, val details: String)
