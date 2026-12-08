package com.rsalanga.knowledgebase.fragment.mvvm.data.store

import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model.Cart
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model.CartLine
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository.CartRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository.ProductRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

private const val NETWORK_DELAY_MS = 500L

class InMemoryCartRepository(private val products: ProductRepository) : CartRepository {
    private val quantities = MutableStateFlow<Map<Long, Int>>(emptyMap())

    override fun observeCart(): Flow<Cart> =
        combine(products.observeProducts(), quantities) { all, counts ->
            Cart(all.mapNotNull { product -> counts[product.id]?.let { CartLine(product, it) } })
        }

    override suspend fun add(productId: Long) {
        quantities.update { counts -> counts + (productId to (counts[productId] ?: 0) + 1) }
    }

    override suspend fun clear() {
        delay(NETWORK_DELAY_MS)
        quantities.value = emptyMap()
    }
}
