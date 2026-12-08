package com.rsalanga.knowledgebase.compose.mvvm.domain.store.model

/** MVVM-D2: an invariant of the model (how many items) is computed on the model. */
data class Cart(val lines: List<CartLine> = emptyList()) {
    val itemCount: Int get() = lines.sumOf { it.quantity }
}
