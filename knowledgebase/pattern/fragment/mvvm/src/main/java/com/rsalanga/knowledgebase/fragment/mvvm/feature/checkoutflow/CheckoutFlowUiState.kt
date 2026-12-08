package com.rsalanga.knowledgebase.fragment.mvvm.feature.checkoutflow

/** The in-progress, not-yet-persisted data the steps share. Only the flow VM writes it. */
data class CheckoutDraft(
    val cardLast4: String? = null,
    val isPlacing: Boolean = false,
    val finished: Boolean = false
)

data class CheckoutFlowUiState(
    val address: String = "",
    val cardLast4: String? = null,
    val isPlacing: Boolean = false,
    /** FMVVM-E3: outcome → the review step leaves the whole flow. */
    val finished: Boolean = false
) {
    val hasAddress: Boolean get() = address.isNotBlank() // FMVVM-M2
}
