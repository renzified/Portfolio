package com.rsalanga.knowledgebase.compose.mvvm.feature.checkoutflow

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.compose.mvvm.R
import com.rsalanga.knowledgebase.compose.mvvm.core.UiText
import com.rsalanga.knowledgebase.compose.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.compose.mvvm.core.messages.UserMessages
import com.rsalanga.knowledgebase.compose.mvvm.domain.store.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVVM-V5: the flow ViewModel. Created by `CheckoutFlowRoute`, so it is scoped to the single
 * `CheckoutFlowKey` entry on the app back stack and cleared when the user leaves the flow.
 */
class CheckoutFlowViewModel(
    private val cartRepository: CartRepository,
    private val userMessages: UserMessages
) : ViewModel() {

    val address = TextFieldState()
    private val draft = MutableStateFlow(CheckoutDraft())

    val uiState: StateFlow<CheckoutFlowUiState> =
        combine(snapshotFlow { address.text.toString() }, draft) { text, current ->
            CheckoutFlowUiState(
                address = text,
                cardLast4 = current.cardLast4,
                isPlacing = current.isPlacing,
                finished = current.finished
            )
        }.stateIn(viewModelScope, WhileUiSubscribed, CheckoutFlowUiState())

    /** Called by the payment step's Route with what the step VM produced (VMs never meet). */
    fun setCard(last4: String) = draft.update { it.copy(cardLast4 = last4) }

    fun placeOrder() {
        draft.update { it.copy(isPlacing = true) }
        viewModelScope.launch {
            cartRepository.clear()
            userMessages.post(UiText.Res(R.string.order_placed)) // MVVM-N6: outlives the flow
            draft.update { it.copy(isPlacing = false, finished = true) }
        }
    }

    fun finishHandled() = draft.update { it.copy(finished = false) }
}
