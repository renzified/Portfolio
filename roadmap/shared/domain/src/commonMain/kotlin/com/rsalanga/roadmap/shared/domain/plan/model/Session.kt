package com.rsalanga.roadmap.shared.domain.plan.model

import kotlin.time.Duration
import kotlinx.datetime.LocalTime

data class Session(
    val id: SessionId,
    val planId: PlanId,
    val preferredTime: LocalTime?,
    val sessionLength: Duration
)
