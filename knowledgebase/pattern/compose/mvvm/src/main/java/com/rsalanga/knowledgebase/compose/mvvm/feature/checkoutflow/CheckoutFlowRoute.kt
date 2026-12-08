package com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.address.AddressStepRoute
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.payment.PaymentStepRoute
import com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.review.ReviewStepRoute
import org.koin.compose.viewmodel.koinViewModel

/**
 * MVVM-V5: the whole wizard is ONE entry on the app back stack (`CheckoutFlowKey`). Its Route
 * owns the flow VM and hosts an inner back stack of steps in a nested NavDisplay.
 */
@Composable
fun CheckoutFlowRoute(onExit: () -> Unit, flowViewModel: CheckoutFlowViewModel = koinViewModel()) {
    val steps = rememberNavBackStack(AddressStep)
    val state by flowViewModel.uiState.collectAsStateWithLifecycle()
    val currentOnExit by rememberUpdatedState(onExit)

    LaunchedEffect(state.finished) {
        if (state.finished) {
            flowViewModel.finishHandled()
            currentOnExit()
        }
    }

    NavDisplay(
        backStack = steps,
        onBack = { if (steps.size > 1) steps.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator() // step VMs scoped per step (MVVM-L9)
        ),
        entryProvider = entryProvider {
            entry<AddressStep> {
                // Passing the flow VM into a step *Route* is allowed (it is a Route, MVVM-L3).
                AddressStepRoute(
                    flowViewModel = flowViewModel,
                    onNext = { steps.add(PaymentStep) },
                    onBack = onExit
                )
            }
            entry<PaymentStep> {
                PaymentStepRoute(
                    flowViewModel = flowViewModel,
                    onNext = { steps.add(ReviewStep) },
                    onBack = { steps.removeLastOrNull() }
                )
            }
            entry<ReviewStep> {
                ReviewStepRoute(
                    flowViewModel = flowViewModel,
                    onBack = { steps.removeLastOrNull() }
                )
            }
        }
    )
}
