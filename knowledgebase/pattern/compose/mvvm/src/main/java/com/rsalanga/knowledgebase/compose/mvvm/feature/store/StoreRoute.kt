package com.rsalanga.knowledgebase.compose.mvvm.feature.store

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.compose.mvvm.feature.section.cartbadge.CartBadgeViewModel
import org.koin.compose.viewmodel.koinViewModel

/** MVVM-V3: two ViewModels, both obtained here in the Route — never below it (MVVM-L3). */
@Composable
fun StoreRoute(
    onOpenCheckout: () -> Unit,
    onBack: () -> Unit,
    viewModel: StoreViewModel = koinViewModel(),
    cartBadgeViewModel: CartBadgeViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val cartCount by cartBadgeViewModel.count.collectAsStateWithLifecycle()
    StoreScreen(
        state = state,
        cartCount = cartCount,
        onAddClick = viewModel::addToCart,
        onCartClick = onOpenCheckout,
        onBack = onBack
    )
}
