package com.rsalanga.knowledgebase.fragment.mvvm.data.common

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import java.io.IOException
import kotlinx.coroutines.CancellationException

/**
 * FMVVM-R4: the one place exceptions from a data source become domain errors. Repositories wrap
 * every call to a data source in it, so nothing above the data layer ever sees an `IOException`,
 * an `HttpException` or a `SQLiteException`.
 *
 * Cancellation is rethrown, never turned into an error (FMVVM-P7).
 * Inline, so the block may call suspend functions when used inside a coroutine.
 */
@Suppress("TooGenericExceptionCaught", "SwallowedException")
inline fun <T> safeCall(block: () -> T): AppResult<T, DataError> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: IOException) {
    AppResult.Failure(DataError.Network)
} catch (e: Exception) {
    AppResult.Failure(DataError.Unknown)
}
