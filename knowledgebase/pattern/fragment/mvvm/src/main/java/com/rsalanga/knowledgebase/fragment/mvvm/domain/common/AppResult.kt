package com.rsalanga.knowledgebase.fragment.mvvm.domain.common

/**
 * FMVVM-D4: every operation that can fail returns an [AppResult] with a *typed* error. Callers
 * see every failure in the signature and handle it with an exhaustive `when`; no exception
 * crosses a layer boundary.
 *
 * Same shape as `:roadmap:shared:domain`.
 */
sealed interface AppResult<out D, out E : DomainError> {
    data class Success<out D>(val data: D) : AppResult<D, Nothing>

    data class Failure<out E : DomainError>(val error: E) : AppResult<Nothing, E>
}

inline fun <D, E : DomainError, R> AppResult<D, E>.map(transform: (D) -> R): AppResult<R, E> =
    when (this) {
        is AppResult.Success -> AppResult.Success(transform(data))
        is AppResult.Failure -> this
    }

inline fun <D, E : DomainError, F : DomainError> AppResult<D, E>.mapError(
    transform: (E) -> F
): AppResult<D, F> = when (this) {
    is AppResult.Success -> this
    is AppResult.Failure -> AppResult.Failure(transform(error))
}

inline fun <D, E : DomainError> AppResult<D, E>.onSuccess(action: (D) -> Unit): AppResult<D, E> {
    if (this is AppResult.Success) action(data)
    return this
}

inline fun <D, E : DomainError> AppResult<D, E>.onFailure(action: (E) -> Unit): AppResult<D, E> {
    if (this is AppResult.Failure) action(error)
    return this
}

inline fun <D, E : DomainError, R> AppResult<D, E>.fold(
    onSuccess: (D) -> R,
    onFailure: (E) -> R
): R = when (this) {
    is AppResult.Success -> onSuccess(data)
    is AppResult.Failure -> onFailure(error)
}
