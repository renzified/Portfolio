package com.rsalanga.roadmap.shared.domain.plan.model

import kotlin.time.Duration

/** MVVM-A3: a write model. A plan that doesn't exist yet has no id. */
data class PlanDraft(
    val name: String,
    val occurrence: Occurrence,
    val commitmentPerOccurrence: Duration
)
