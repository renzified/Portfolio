package com.rsalanga.roadmap.shared.data.common

import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.CancellationException

// The SQLiteException -> DataError.Database case needs the Android runtime: see
// androidDeviceTest/.../common/SafeCallDeviceTest.
class SafeCallTest {

    @Test
    fun returnsTheValueOnSuccess() {
        assertEquals(AppResult.Success(42), safeCall { 42 })
    }

    @Test
    fun mapsAnyOtherExceptionToUnknown() {
        assertEquals(AppResult.Failure(DataError.Unknown), safeCall { error("corrupt row") })
    }

    @Test
    fun rethrowsCancellation() {
        assertFailsWith<CancellationException> {
            safeCall { throw CancellationException("cancelled") }
        }
    }
}
