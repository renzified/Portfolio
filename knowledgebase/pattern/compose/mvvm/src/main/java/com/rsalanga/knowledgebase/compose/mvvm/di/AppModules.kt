package com.rsalanga.knowledgebase.compose.mvvm.di

import com.rsalanga.knowledgebase.compose.mvvm.core.AppDispatchers
import com.rsalanga.knowledgebase.compose.mvvm.core.ApplicationScope
import com.rsalanga.knowledgebase.compose.mvvm.core.messages.UserMessages
import com.rsalanga.knowledgebase.compose.mvvm.data.InMemoryAuthRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.InMemoryOrdersRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.InMemoryReportRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.InMemorySearchRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.InMemorySettingsRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.feed.InMemoryFeedRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.label.InMemoryLabelRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.profile.InMemoryProfileRemoteDataSource
import com.rsalanga.knowledgebase.compose.mvvm.data.profile.ProfileRemoteDataSource
import com.rsalanga.knowledgebase.compose.mvvm.data.profile.ProfileRepositoryImpl
import com.rsalanga.knowledgebase.compose.mvvm.data.session.InMemorySessionRepository
import com.rsalanga.knowledgebase.compose.mvvm.data.session.SyncServiceImpl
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
import com.rsalanga.knowledgebase.compose.mvvm.domain.auth.AuthRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.feed.FeedRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.label.LabelRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.orders.OrdersRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.profile.ProfileRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.report.ReportRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.search.SearchRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.session.SessionRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.session.SyncService
import com.rsalanga.knowledgebase.compose.mvvm.domain.settings.SettingsRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.store.CartRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.store.ProductRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.store.PromoRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.RenameTaskUseCase
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.SaveTaskUseCase
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.TaskRepository
import com.rsalanga.knowledgebase.compose.mvvm.feature.account.AccountViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkout.CheckoutViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.CheckoutFlowViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.payment.PaymentViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.editor.NoteEditorViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.feed.FeedViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.game.snapshot.LiveGameViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.game.stateflow.GameViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.labels.LabelPickerViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.orders.OrdersViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.profile.ProfileViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.report.ReportViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.search.SearchViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.section.cartbadge.CartBadgeViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.signin.SignInViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.signup.SignUpViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.store.StoreViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.detail.TaskDetailViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.edit.EditTaskViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.list.TaskListViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.rename.RenameTaskViewModel
import com.rsalanga.knowledgebase.compose.mvvm.feature.volume.VolumeViewModel
import com.rsalanga.knowledgebase.compose.mvvm.shell.AppViewModel
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * MVVM-A1: the only package that sees both `domain/` interfaces and `data/` implementations.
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

/** MVVM-D7: use cases are stateless, so `factory`: a new, cheap instance per injection. */
val domainModule = module {
    factory { SaveTaskUseCase(get()) }
    factory { RenameTaskUseCase(get()) }
}

/**
 * MVVM-P5 / N2: VMs that need a nav argument take it as the first constructor parameter, passed
 * with `koinViewModel { parametersOf(key.x) }` in the entry block. `SavedStateHandle` comes from
 * `get()`, for user input only.
 */
val viewModelModule = module {
    viewModel { AppViewModel(get(), get()) }

    viewModel { TaskListViewModel(get(), get(), get()) }
    viewModel { (taskId: Long) -> TaskDetailViewModel(taskId, get(), get(), get()) }
    viewModel { params ->
        EditTaskViewModel(params.getOrNull<Long>(), get(), get(), get(), get(), get())
    }
    viewModel { (taskId: Long) -> RenameTaskViewModel(taskId, get(), get()) }
    viewModel { LabelPickerViewModel(get()) }

    viewModel { GameViewModel() }
    viewModel { LiveGameViewModel() }
    viewModel { OrdersViewModel(get(), get()) }

    viewModel { StoreViewModel(get(), get()) }
    viewModel { CartBadgeViewModel(get()) }
    viewModel { CheckoutViewModel(get(), get()) }
    viewModel { CheckoutFlowViewModel(get(), get()) }
    viewModel { PaymentViewModel() }

    viewModel { ProfileViewModel(get()) }
    viewModel { FeedViewModel(get()) }
    viewModel { ReportViewModel(get(), get()) }

    viewModel { NoteEditorViewModel(get()) }
    viewModel { SignUpViewModel(get()) }
    viewModel { SearchViewModel(get()) }
    viewModel { VolumeViewModel(get()) }

    viewModel { AccountViewModel(get(), get()) }
    viewModel { SignInViewModel(get()) }
}
