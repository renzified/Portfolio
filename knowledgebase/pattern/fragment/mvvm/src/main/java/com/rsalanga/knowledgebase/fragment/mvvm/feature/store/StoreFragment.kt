package com.rsalanga.knowledgebase.fragment.mvvm.feature.store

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
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.CheckoutKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.navigateUp
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * FMVVM-V3: two ViewModels, both obtained here in the Fragment — never below it (FMVVM-L3).
 * Each is scoped to this Fragment, so both are cleared when it is popped.
 */
class StoreFragment : Fragment() {
    private val viewModel: StoreViewModel by viewModel()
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
        StoreScreen(
            state = state,
            cartCount = cartCount,
            onAddClick = viewModel::addToCart,
            onCartClick = { findNavController().navigate(CheckoutKey) },
            onBack = { navigateUp() }
        )
    }
}
