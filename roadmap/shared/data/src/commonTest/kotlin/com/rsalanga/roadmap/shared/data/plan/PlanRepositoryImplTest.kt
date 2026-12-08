package com.rsalanga.roadmap.shared.data.plan

import com.rsalanga.roadmap.shared.data.plan.local.PlanDao
import com.rsalanga.roadmap.shared.data.plan.local.PlanEntity
import com.rsalanga.roadmap.shared.data.testing.testDataDispatchers
import com.rsalanga.roadmap.shared.domain.common.AppResult
import com.rsalanga.roadmap.shared.domain.common.DataError
import com.rsalanga.roadmap.shared.domain.plan.model.Occurrence
import com.rsalanga.roadmap.shared.domain.plan.model.Plan
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDraft
import com.rsalanga.roadmap.shared.domain.plan.model.PlanError
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.hours
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest

/** MVVM-T5: the repository is tested on the JVM against a fake DAO, one layer down. */
class PlanRepositoryImplTest {

    private val dao = FakePlanDao()

    @Test
    fun observesSavedPlansAsDomainModels() = runTest {
        val repository = PlanRepositoryImpl(dao, testDataDispatchers(testScheduler))

        val saved = repository.save(PlanDraft("Spanish", Occurrence.WEEK, 2.hours))

        assertEquals(AppResult.Success(PlanId(1)), saved)
        assertEquals(
            listOf(Plan(PlanId(1), "Spanish", Occurrence.WEEK, 2.hours)),
            repository.observePlans().first()
        )
        assertEquals("Spanish", repository.observePlan(PlanId(1)).first()?.name)
    }

    @Test
    fun deletingAMissingPlanIsNotFound() = runTest {
        val repository = PlanRepositoryImpl(dao, testDataDispatchers(testScheduler))

        assertEquals(AppResult.Failure(PlanError.NotFound), repository.delete(PlanId(7)))
    }

    @Test
    fun deletedPlanIsNoLongerObserved() = runTest {
        val repository = PlanRepositoryImpl(dao, testDataDispatchers(testScheduler))
        repository.save(PlanDraft("Spanish", Occurrence.WEEK, 2.hours))

        assertEquals(AppResult.Success(Unit), repository.delete(PlanId(1)))
        assertNull(repository.observePlan(PlanId(1)).first())
    }

    @Test
    fun aFailingDaoBecomesATypedError() = runTest {
        dao.failWith = IllegalStateException("disk full")
        val repository = PlanRepositoryImpl(dao, testDataDispatchers(testScheduler))

        assertEquals(
            AppResult.Failure(DataError.Unknown),
            repository.save(PlanDraft("Spanish", Occurrence.WEEK, 2.hours))
        )
        assertEquals(
            AppResult.Failure(PlanError.Data(DataError.Unknown)),
            repository.delete(PlanId(1))
        )
    }

    private class FakePlanDao : PlanDao {
        private val rows = MutableStateFlow<List<PlanEntity>>(emptyList())
        var failWith: Exception? = null

        override suspend fun insert(item: PlanEntity): Long {
            failWith?.let { throw it }
            val id = (rows.value.maxOfOrNull { it.id } ?: 0) + 1
            rows.update { it + item.copy(id = id) }
            return id
        }

        override fun getAll(): Flow<List<PlanEntity>> = rows

        override fun getById(id: Long): Flow<PlanEntity?> =
            rows.map { all -> all.firstOrNull { it.id == id } }

        override suspend fun deleteById(id: Long): Int {
            failWith?.let { throw it }
            val before = rows.value.size
            rows.update { all -> all.filterNot { it.id == id } }
            return before - rows.value.size
        }
    }
}
