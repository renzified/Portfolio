package com.rsalanga.knowledgebase.fragment.mvvm.di

import androidx.lifecycle.SavedStateHandle
import androidx.navigation.toRoute
import com.rsalanga.knowledgebase.fragment.mvvm.catalog.chapter.ChapterViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.account.AccountViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkout.CheckoutViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.CheckoutFlowViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.payment.PaymentViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.editor.NoteEditorViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.feed.FeedViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.game.snapshot.LiveGameViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.game.stateflow.GameViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.labels.LabelPickerViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.orders.OrdersViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.profile.ProfileViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.report.ReportViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.search.SearchViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.section.cartbadge.CartBadgeViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.signin.SignInViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.signup.SignUpViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.store.StoreViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.detail.TaskDetailViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.edit.EditTaskViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.list.TaskListViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.rename.RenameTaskViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.volume.VolumeViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.ChapterKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.EditTaskKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.LabelPickerKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.RenameTaskKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.TaskDetailKey
import com.rsalanga.knowledgebase.fragment.mvvm.shell.AppViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.scope.Scope
import org.koin.dsl.module

/**
 * FMVVM-P5 / N2: VMs that need a nav argument take it as the first constructor parameter, as a
 * plain value. The definition decodes the destination's key with `navArgs<XKey>()`, so the VM
 * never sees Navigation and its tests construct it with the value directly (FMVVM-T1).
 * `SavedStateHandle` itself is passed only for user input.
 *
 * FMVVM-L9: the definitions don't decide the scope; the Fragment's delegate does
 * (`viewModel()` = this destination, `viewModel(ownerProducer = graphOwner<…>())` = a nested
 * graph, `viewModel()` in MainActivity = the Activity).
 */
val viewModelModule = module {
    viewModel { AppViewModel(get(), get()) }

    viewModel { ChapterViewModel(navArgs<ChapterKey>().number) }

    viewModel { TaskListViewModel(get(), get(), get()) }
    viewModel { TaskDetailViewModel(navArgs<TaskDetailKey>().taskId, get(), get(), get()) }
    viewModel {
        EditTaskViewModel(navArgs<EditTaskKey>().taskId, get(), get(), get(), get(), get())
    }
    viewModel { RenameTaskViewModel(navArgs<RenameTaskKey>().taskId, get(), get()) }
    viewModel { LabelPickerViewModel(navArgs<LabelPickerKey>().selectedLabelId, get()) }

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

/**
 * FMVVM-N2 / P5: the destination's nav key, decoded from the ViewModel's own SavedStateHandle.
 * A Fragment's default SavedStateHandle starts with the Fragment's arguments, which are exactly
 * the key's fields, so this is the documented `SavedStateHandle.toRoute()` and never the topmost
 * entry of that type (wrong when a destination is on the back stack twice).
 */
private inline fun <reified K : Any> Scope.navArgs(): K = get<SavedStateHandle>().toRoute<K>()
