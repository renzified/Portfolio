package com.rsalanga.roadmap.shared.data.testing

import com.rsalanga.roadmap.shared.data.common.DataDispatchers
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher

/** MVVM-P8: repositories under test run on the test scheduler, never on real dispatchers. */
internal fun testDataDispatchers(scheduler: TestCoroutineScheduler): DataDispatchers {
    val dispatcher = UnconfinedTestDispatcher(scheduler)
    return DataDispatchers(default = dispatcher, io = dispatcher)
}
