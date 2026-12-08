package com.rsalanga.knowledgebase.compose.mvvm.di

import com.rsalanga.knowledgebase.compose.mvvm.core.AppDispatchers
import com.rsalanga.knowledgebase.compose.mvvm.core.ApplicationScope
import com.rsalanga.knowledgebase.compose.mvvm.core.messages.UserMessages
import com.rsalanga.knowledgebase.compose.mvvm.data.auth.InMemoryAuthRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.feed.InMemoryFeedRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.label.InMemoryLabelRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.orders.InMemoryOrdersRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.profile.ProfileRepositoryImpl
import com.rsalanga.knowledgebase.compose.mvvm.data.profile.remote.InMemoryProfileRemoteDataSource
import com.rsalanga.knowledgebase.compose.mvvm.data.profile.remote.ProfileRemoteDataSource
import com.rsalanga.knowledgebase.compose.mvvm.data.report.InMemoryReportRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.search.InMemorySearchRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.session.InMemorySessionRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.session.SyncServiceImpl
import com.rsalanga.knowledgebase.compose.mvvm.data.settings.InMemorySettingsRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.store.InMemoryCartRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.store.InMemoryProductRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.store.InMemoryPromoRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.task.TaskRepositoryImpl
import com.rsalanga.knowledgebase.compose.mvvm.data.task.local.InMemoryTaskDao
import com.rsalanga.knowledgebase.compose.mvvm.data.task.local.TaskDao
import com.rsalanga.knowledgebase.compose.mvvm.data.task.mapper.toEntity
import com.rsalanga.knowledgebase.compose.mvvm.data.task.remote.InMemoryTaskRemoteDataSource
import com.rsalanga.knowledgebase.compose.mvvm.data.task.remote.SeedTaskDtos
import com.rsalanga.knowledgebase.compose.mvvm.data.task.remote.TaskRemoteDataSource
import com.rsalanga.knowledgebase.compose.mvvm.domain.auth.repository.AuthRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.feed.repository.FeedRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.label.repository.LabelRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.orders.repository.OrdersRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.profile.repository.ProfileRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.report.repository.ReportRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.search.repository.SearchRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.session.repository.SessionRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.session.repository.SyncService
import com.rsalanga.knowledgebase.compose.mvvm.domain.settings.repository.SettingsRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.store.repository.CartRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.store.repository.ProductRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.store.repository.PromoRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import org.koin.dsl.module

/**
 * MVVM-A1: the only package that sees both `domain/` interfaces and `data/` implementations.
 * MVVM-O7: one Koin module per layer, each in its own file (`DomainModule.kt`,
 * `ViewModelModule.kt`).
 * Everything else depends on the interfaces.
 *
 * MVVM-R1: repositories are singletons: they are the shared source of truth (MVVM-V4). Data
 * sources are singletons too, and are bound to their interfaces so only repositories get them.
 */
val dataModule = module {
    // MVVM-P8: the only place in the app that names real dispatchers.
    single { AppDispatchers(default = Dispatchers.Default, io = Dispatchers.IO) }
    single { ApplicationScope(get()) }
    single { UserMessages() }
    single<SyncService> { SyncServiceImpl(get(), get()) }

    // MVVM-R2 / R3: tasks have a remote and a local source behind one repository.
    single<TaskRemoteDataSource> { InMemoryTaskRemoteDataSource(get()) }
    single<TaskDao> { InMemoryTaskDao(initial = SeedTaskDtos.map { it.toEntity() }) }
    single<TaskRepository> { TaskRepositoryImpl(get(), get()) }

    single<ProfileRemoteDataSource> { InMemoryProfileRemoteDataSource() }
    single<ProfileRepository> { ProfileRepositoryImpl(get()) }

    single<LabelRepository> { InMemoryLabelRepository() }
    single<ProductRepository> { InMemoryProductRepository() }
    single<CartRepository> { InMemoryCartRepository(get()) }
    single<PromoRepository> { InMemoryPromoRepository() }
    single<FeedRepository> { InMemoryFeedRepository() }
    single<OrdersRepository> { InMemoryOrdersRepository() }
    single<SearchRepository> { InMemorySearchRepository() }
    single<AuthRepository> { InMemoryAuthRepository() }
    single<ReportRepository> { InMemoryReportRepository() }
    single<SettingsRepository> { InMemorySettingsRepository() }
    single<SessionRepository> { InMemorySessionRepository(get()) }
}
