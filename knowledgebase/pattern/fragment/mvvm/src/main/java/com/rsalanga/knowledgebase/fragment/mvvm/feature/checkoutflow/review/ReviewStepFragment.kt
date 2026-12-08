package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.review

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.CheckoutFlowViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.exitCheckoutFlow
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.CheckoutFlowKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.graphOwner
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.navigateUp
import org.koin.androidx.viewmodel.ext.android.viewModel

class ReviewStepFragment : Fragment() {
    private val flowViewModel: CheckoutFlowViewModel by viewModel(
        ownerProducer = graphOwner<CheckoutFlowKey>()
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen {
        val state by flowViewModel.uiState.collectAsStateWithLifecycle()

        // FMVVM-E3 / E5: "finished" is an outcome; this Fragment leaves the flow.
        LaunchedEffect(state.finished) {
            if (state.finished) {
                flowViewModel.finishHandled()
                exitCheckoutFlow()
            }
        }

        ReviewStepScreen(
            state = state,
            onPlaceOrderClick = flowViewModel::placeOrder,
            onBack = { navigateUp() }
        )
    }
}
