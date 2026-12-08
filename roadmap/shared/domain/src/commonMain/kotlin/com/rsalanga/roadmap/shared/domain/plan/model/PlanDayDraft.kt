package com.rsalanga.roadmap.shared.domain.plan.model

import kotlinx.datetime.DayOfWeek

/** MVVM-A3: a write model. A plan day that doesn't exist yet has no id. */
data class PlanDayDraft(val planId: PlanId, val dayOfWeek: DayOfWeek)
