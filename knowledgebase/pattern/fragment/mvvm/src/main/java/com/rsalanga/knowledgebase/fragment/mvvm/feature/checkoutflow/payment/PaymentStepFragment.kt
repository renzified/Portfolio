package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.payment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.CheckoutFlowViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.CheckoutFlowKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.ReviewStepKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.graphOwner
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.navigateUp
import org.koin.androidx.viewmodel.ext.android.viewModel

class PaymentStepFragment : Fragment() {
    private val flowViewModel: CheckoutFlowViewModel by viewModel(
        ownerProducer = graphOwner<CheckoutFlowKey>()
    )

    /** Step-local logic, scoped to this step's Fragment only. */
    private val stepViewModel: PaymentViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen {
        val state by stepViewModel.uiState.collectAsStateWithLifecycle()
        PaymentStepScreen(
            canContinue = state.canContinue,
            cardNumber = stepViewModel.cardNumber,
            // The step VM hands its result to the Fragment, which calls the flow VM. The two
            // VMs never reference each other (FMVVM-L7).
            onNextClick = {
                flowViewModel.setCard(state.last4)
                findNavController().navigate(ReviewStepKey)
            },
            onBack = { navigateUp() }
        )
    }
}
