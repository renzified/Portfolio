package com.rsalanga.roadmap.shared.data.common

import androidx.sqlite.SQLiteException
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** On the JVM `SQLiteException` is an android.jar stub, so this case runs on a device. */
@RunWith(AndroidJUnit4::class)
class SafeCallDeviceTest {

    @Test
    fun mapsSQLiteExceptionToDatabase() {
        assertEquals(
            AppResult.Failure(DataError.Database),
            safeCall { throw SQLiteException("constraint failed") }
        )
    }
}
