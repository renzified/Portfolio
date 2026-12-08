package com.rsalanga.roadmap.shared.domain.plan.model

import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.common.DomainError

/**
 * MVVM-D4 / O3: what changing an existing row of the plan area can report. Data failures are
 * wrapped, not flattened.
 */
sealed interface PlanError : DomainError {
    /** The row to update or delete doesn't exist, or was already deleted. */
    data object NotFound : PlanError

    data class Data(val cause: DataError) : PlanError
}
