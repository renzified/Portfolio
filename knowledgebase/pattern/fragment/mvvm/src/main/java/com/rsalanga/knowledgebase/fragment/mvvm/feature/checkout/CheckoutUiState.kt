package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkout

import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model.CartLine

/**
 * FMVVM-U6: the lines are the domain [CartLine]s. The screen shows their fields as they are, so a
 * `CartLineUi` would only be a copy.
 */
data class CheckoutUiState(
    val lines: List<CartLine> = emptyList(),
    val promo: PromoState = PromoState()
) {
    // FMVVM-M2: derived values are computed, never stored next to `lines`.
    val subtotalCents: Long get() = lines.sumOf { it.product.priceCents * it.quantity }
    val totalCents: Long
        get() = (subtotalCents - (promo.applied?.amountCents ?: 0L)).coerceAtLeast(0L)
    val canContinue: Boolean get() = lines.isNotEmpty()
}
