package com.rsalanga.knowledgebase.fragment.mvvm.feature.store

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository.CartRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository.ProductRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** FMVVM-V1: the destination's own ViewModel. */
class StoreViewModel(
    productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    val uiState: StateFlow<StoreUiState> = combine(
        productRepository.observeProducts(),
        cartRepository.observeCart()
    ) { products, cart ->
        val inCart = cart.lines.associate { it.product.id to it.quantity }
        StoreUiState(products.map { ProductUi(it.id, it.name, it.priceCents, inCart[it.id] ?: 0) })
    }.stateIn(viewModelScope, WhileUiSubscribed, StoreUiState())

    /** FMVVM-V4: writes go to the repository; the badge VM sees them through its own flow. */
    fun addToCart(productId: Long) {
        viewModelScope.launch { cartRepository.add(productId) }
    }
}
