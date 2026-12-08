package com.rsalanga.roadmap.shared.data.di

import androidx.room.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.rsalanga.roadmap.shared.data.common.DataDispatchers
import com.rsalanga.roadmap.shared.data.plan.PlanDayRepositoryImpl
import com.rsalanga.roadmap.shared.data.plan.PlanRepositoryImpl
import com.rsalanga.roadmap.shared.data.plan.SessionRepositoryImpl
import com.rsalanga.roadmap.shared.data.plan.TaskRepositoryImpl
import com.rsalanga.roadmap.shared.data.plan.TopicRepositoryImpl
import com.rsalanga.roadmap.shared.data.plan.local.AppDatabase
import com.rsalanga.roadmap.shared.domain.plan.repository.PlanDayRepository
import com.rsalanga.roadmap.shared.domain.plan.repository.PlanRepository
import com.rsalanga.roadmap.shared.domain.plan.repository.SessionRepository
import com.rsalanga.roadmap.shared.domain.plan.repository.TaskRepository
import com.rsalanga.roadmap.shared.domain.plan.repository.TopicRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal const val DATABASE_NAME = "roadmap.db"

/**
 * MVVM-O7: the data layer's Koin module, the only public entry point of this Gradle module. The
 * app combines it with the platform module that provides a [RoomDatabase.Builder] for
 * [AppDatabase] (e.g. `androidDataModule`).
 *
 * MVVM-R1: repositories are singletons bound to their domain interfaces; DAOs are only injected
 * into repositories (MVVM-R2).
 */
val dataModule = module {
    // MVVM-P8: the only place in this module that names real dispatchers.
    single { DataDispatchers(default = Dispatchers.Default, io = Dispatchers.IO) }

    single<AppDatabase> {
        get<RoomDatabase.Builder<AppDatabase>>()
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(get<DataDispatchers>().io)
            .build()
    }

    single { get<AppDatabase>().getPlanDao() }
    single { get<AppDatabase>().getPlanDayDao() }
    single { get<AppDatabase>().getSessionDao() }
    single { get<AppDatabase>().getTaskDao() }
    single { get<AppDatabase>().getTopicDao() }

    singleOf(::PlanRepositoryImpl) bind PlanRepository::class
    singleOf(::PlanDayRepositoryImpl) bind PlanDayRepository::class
    singleOf(::SessionRepositoryImpl) bind SessionRepository::class
    singleOf(::TaskRepositoryImpl) bind TaskRepository::class
    singleOf(::TopicRepositoryImpl) bind TopicRepository::class
}
