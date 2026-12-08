package com.rsalanga.roadmap.shared.domain.plan.model

import kotlin.jvm.JvmInline

/** MVVM-D2: a typed id, so one kind of id can never be passed where another is expected. */
@JvmInline
value class PlanDayId(val value: Long)
