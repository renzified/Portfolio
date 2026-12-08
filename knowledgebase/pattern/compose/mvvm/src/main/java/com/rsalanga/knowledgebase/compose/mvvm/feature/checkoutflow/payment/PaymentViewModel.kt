package com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow.payment

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.compose.mvvm.core.WhileUiSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private const val CARD_LENGTH = 16

private const val LAST_DIGITS = 4

/**
 * MVVM-V5: an optional step ViewModel for step-local logic (card validation). Scoped to the
 * payment step's inner entry. It hands its result to its Route, which calls the flow VM.
 */
class PaymentViewModel : ViewModel() {
    val cardNumber = TextFieldState()

    val uiState: StateFlow<PaymentUiState> = snapshotFlow { cardNumber.text.toString() }
        .map { digits ->
            PaymentUiState(
                canContinue = digits.length == CARD_LENGTH && digits.all(Char::isDigit),
                last4 = digits.takeLast(LAST_DIGITS)
            )
        }
        .stateIn(viewModelScope, WhileUiSubscribed, PaymentUiState())
}
