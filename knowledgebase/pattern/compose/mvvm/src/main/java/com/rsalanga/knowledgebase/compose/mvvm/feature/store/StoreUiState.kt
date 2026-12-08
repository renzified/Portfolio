package com.rsalanga.knowledgebase.compose.mvvm.feature.store

/**
 * MVVM-U6: a UI model is justified here: [inCart] comes from the cart, not from the domain
 * `Product`. Compare `ProfileUiState`, which holds the domain `Profile` directly.
 */
data class ProductUi(val id: Long, val name: String, val priceCents: Long, val inCart: Int)

data class StoreUiState(val products: List<ProductUi> = emptyList())
