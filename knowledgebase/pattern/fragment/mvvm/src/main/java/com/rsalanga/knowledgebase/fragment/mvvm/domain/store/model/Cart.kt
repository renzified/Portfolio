package com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model

/** FMVVM-D2: an invariant of the model (how many items) is computed on the model. */
data class Cart(val lines: List<CartLine> = emptyList()) {
    val itemCount: Int get() = lines.sumOf { it.quantity }
}
