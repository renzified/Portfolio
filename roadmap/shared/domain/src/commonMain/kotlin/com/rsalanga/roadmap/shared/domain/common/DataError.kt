package com.rsalanga.roadmap.shared.domain.common

/**
 * MVVM-D4: failures of a data source itself, shared by every area. An area with business
 * outcomes declares its own sealed error that wraps this one (see `PlanError`).
 */
sealed interface DataError : DomainError {
    /** The local database failed to read or write. */
    data object Database : DataError

    /** Anything else: a corrupt row, a bug. */
    data object Unknown : DataError
}
