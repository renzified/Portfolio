package com.rsalanga.knowledgebase.compose.mvvm.feature.checkout

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.compose.mvvm.feature.section.cartbadge.CartBadgeViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CheckoutRoute(
    onContinue: () -> Unit,
    onBack: () -> Unit,
    viewModel: CheckoutViewModel = koinViewModel(),
    cartBadgeViewModel: CartBadgeViewModel = koinViewModel() // MVVM-V3: same badge, reused
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val cartCount by cartBadgeViewModel.count.collectAsStateWithLifecycle()
    CheckoutScreen(
        state = state,
        cartCount = cartCount,
        promoCode = viewModel.promoCode,
        onApplyPromoClick = viewModel::applyPromo,
        onContinueClick = onContinue,
        onBack = onBack
    )
}
