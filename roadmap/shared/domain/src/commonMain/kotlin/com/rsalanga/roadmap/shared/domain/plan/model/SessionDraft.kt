package com.rsalanga.roadmap.shared.domain.plan.model

import kotlin.time.Duration
import kotlinx.datetime.LocalTime

/** MVVM-A3: a write model. A session that doesn't exist yet has no id. */
data class SessionDraft(
    val planId: PlanId,
    val preferredTime: LocalTime?,
    val sessionLength: Duration
)
