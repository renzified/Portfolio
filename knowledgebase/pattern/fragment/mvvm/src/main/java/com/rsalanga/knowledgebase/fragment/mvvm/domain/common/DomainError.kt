package com.rsalanga.knowledgebase.fragment.mvvm.domain.common

/**
 * FMVVM-D4: the root of every error type. Errors are values (`data object` / `data class`), not
 * exceptions: they say *what went wrong for the user*, never *which library threw*.
 */
interface DomainError

/**
 * FMVVM-D4: failures of the data source itself, shared by every area. A repository returns this
 * when the only things that can go wrong are "couldn't reach it" and "it broke".
 *
 * An area with business outcomes (email taken, unknown promo code) declares its own sealed error
 * instead (see `SignUpError`, `PromoError`).
 */
sealed interface DataError : DomainError {
    /** No connection, timeout, server unreachable. Usually worth a "Retry". */
    data object Network : DataError

    /** Anything else: unexpected response, corrupt row, bug. */
    data object Unknown : DataError
}
