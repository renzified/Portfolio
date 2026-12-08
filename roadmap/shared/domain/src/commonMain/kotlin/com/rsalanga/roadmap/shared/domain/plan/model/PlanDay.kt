package com.rsalanga.roadmap.shared.domain.plan.model

import kotlinx.datetime.DayOfWeek

data class PlanDay(val id: PlanDayId, val planId: PlanId, val dayOfWeek: DayOfWeek)
