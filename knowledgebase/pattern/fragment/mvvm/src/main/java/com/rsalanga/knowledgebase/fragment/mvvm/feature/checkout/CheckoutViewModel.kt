package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkout

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository.CartRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository.PromoRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * FMVVM-V2: one VM for the screen, one `uiState` (FMVVM-C3); the promo concern lives in the
 * [PromoCodeController] delegate it owns.
 */
class CheckoutViewModel(cartRepository: CartRepository, promoRepository: PromoRepository) :
    ViewModel() {
    /** FMVVM-I1: text the VM submits. */
    val promoCode = TextFieldState()
    private val promo = PromoCodeController(promoRepository, viewModelScope)
    val uiState: StateFlow<CheckoutUiState> =
        combine(cartRepository.observeCart(), promo.state) { cart, promoState ->
            CheckoutUiState(lines = cart.lines, promo = promoState)
        }.stateIn(viewModelScope, WhileUiSubscribed, CheckoutUiState())
    fun applyPromo() = promo.apply(promoCode.text.toString())
}
