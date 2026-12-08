package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkout

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import com.rsalanga.knowledgebase.fragment.mvvm.feature.section.cartbadge.CartBadgeViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.CheckoutFlowKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.navigateUp
import org.koin.androidx.viewmodel.ext.android.viewModel

class CheckoutFragment : Fragment() {
    private val viewModel: CheckoutViewModel by viewModel()

    // FMVVM-V3: the same badge VM, reused on a second screen.
    private val cartBadgeViewModel: CartBadgeViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen { Content() }

    @Composable
    private fun Content() {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val cartCount by cartBadgeViewModel.count.collectAsStateWithLifecycle()
        CheckoutScreen(
            state = state,
            cartCount = cartCount,
            promoCode = viewModel.promoCode,
            onApplyPromoClick = viewModel::applyPromo,
            onContinueClick = { findNavController().navigate(CheckoutFlowKey) },
            onBack = { navigateUp() }
        )
    }
}
