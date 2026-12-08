package com.rsalanga.knowledgebase.compose.mvvm.di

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
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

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
