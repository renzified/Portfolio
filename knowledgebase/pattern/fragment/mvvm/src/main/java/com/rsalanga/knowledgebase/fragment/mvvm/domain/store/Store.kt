package com.rsalanga.knowledgebase.fragment.mvvm.domain.store

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DomainError
import kotlinx.coroutines.flow.Flow

data class Product(val id: Long, val name: String, val priceCents: Long)

data class CartLine(val product: Product, val quantity: Int)

/** FMVVM-D2: an invariant of the model (how many items) is computed on the model. */
data class Cart(val lines: List<CartLine> = emptyList()) {
    val itemCount: Int get() = lines.sumOf { it.quantity }
}

data class Discount(val code: String, val amountCents: Long)

/** FMVVM-D4: the source reports a business outcome ("no such code"), so the area has its own error. */
sealed interface PromoError : DomainError {
    data object UnknownCode : PromoError

    data object Network : PromoError
}

interface ProductRepository {
    fun observeProducts(): Flow<List<Product>>
}

/** FMVVM-V4: one cart, observed by every screen that shows it. */
interface CartRepository {
    fun observeCart(): Flow<Cart>

    suspend fun add(productId: Long)

    suspend fun clear()
}

interface PromoRepository {
    suspend fun validate(code: String): AppResult<Discount, PromoError>
}
