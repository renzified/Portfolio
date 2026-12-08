package com.rsalanga.roadmap.shared.data.plan

import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError

/**
 * Turns the row count of an update or delete into a result: no row touched means the row
 * doesn't exist ([PlanError.NotFound]).
 */
internal fun AppResult<Int, DataError>.toAffectedRowResult(): AppResult<Unit, PlanError> =
    when (this) {
        is AppResult.Success -> if (data >
            0
        ) {
            AppResult.Success(Unit)
        } else {
            AppResult.Failure(PlanError.NotFound)
        }

        is AppResult.Failure -> AppResult.Failure(PlanError.Data(error))
    }
