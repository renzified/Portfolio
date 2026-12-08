package com.rsalanga.roadmap.shared.data.common

import androidx.sqlite.SQLiteException
import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import kotlinx.coroutines.CancellationException

/**
 * MVVM-R4: the one place exceptions from a data source become domain errors. Repositories wrap
 * every DAO call in it, so nothing above the data layer sees a `SQLiteException`.
 *
 * Cancellation is rethrown, never turned into an error. Inline, so the block may call suspend
 * functions.
 */
@Suppress("TooGenericExceptionCaught", "SwallowedException")
internal inline fun <T> safeCall(block: () -> T): AppResult<T, DataError> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: SQLiteException) {
    AppResult.Failure(DataError.Database)
} catch (e: Exception) {
    AppResult.Failure(DataError.Unknown)
}
