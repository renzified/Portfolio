package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.address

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
import com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow.exitCheckoutFlow
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.CheckoutFlowKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.PaymentStepKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.graphOwner
import org.koin.androidx.viewmodel.ext.android.viewModel

class AddressStepFragment : Fragment() {
    private val flowViewModel: CheckoutFlowViewModel by viewModel(
        ownerProducer = graphOwner<CheckoutFlowKey>()
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen {
        val state by flowViewModel.uiState.collectAsStateWithLifecycle()
        AddressStepScreen(
            hasAddress = state.hasAddress,
            address = flowViewModel.address,
            onNextClick = { findNavController().navigate(PaymentStepKey) },
            onBack = { exitCheckoutFlow() }
        )
    }
}
