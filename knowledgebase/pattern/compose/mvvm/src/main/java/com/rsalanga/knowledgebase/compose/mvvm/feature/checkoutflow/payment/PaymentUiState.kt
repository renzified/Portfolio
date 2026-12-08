package com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.payment

data class PaymentUiState(val canContinue: Boolean = false, val last4: String = "")
