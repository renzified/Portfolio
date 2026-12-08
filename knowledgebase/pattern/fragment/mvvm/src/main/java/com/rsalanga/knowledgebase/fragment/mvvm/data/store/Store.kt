package com.rsalanga.knowledgebase.fragment.mvvm.data.store

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.Cart
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.CartLine
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.CartRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.Discount
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.Product
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.ProductRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.PromoError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.PromoRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

private const val NETWORK_DELAY_MS = 500L
private const val SAVE5_DISCOUNT_CENTS = 500L

// FMVVM-A6: in-process sources, so these repositories hold domain models directly.

class InMemoryProductRepository : ProductRepository {
    private val products = MutableStateFlow(
        listOf(
            Product(1, "Notebook", 450),
            Product(2, "Fountain pen", 2_400),
            Product(3, "Desk lamp", 3_900),
            Product(4, "Sticky notes", 300)
        )
    )

    override fun observeProducts(): Flow<List<Product>> = products.asStateFlow()
}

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

/**
 * Accepts "SAVE5" only, so both the success and failure paths can be tried.
 * FMVVM-D4: "unknown code" is reported as [PromoError.UnknownCode], not as an exception.
 */
class InMemoryPromoRepository : PromoRepository {
    override suspend fun validate(code: String): AppResult<Discount, PromoError> {
        delay(NETWORK_DELAY_MS)
        return if (code.trim().equals("SAVE5", ignoreCase = true)) {
            AppResult.Success(Discount("SAVE5", SAVE5_DISCOUNT_CENTS))
        } else {
            AppResult.Failure(PromoError.UnknownCode)
        }
    }
}
