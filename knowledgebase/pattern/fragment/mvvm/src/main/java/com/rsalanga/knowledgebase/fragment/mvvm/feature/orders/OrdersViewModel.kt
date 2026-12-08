package com.rsalanga.knowledgebase.fragment.mvvm.feature.orders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.model.OrderTab
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.repository.OrdersRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

/**
 * FMVVM-S6: a tab index starts as UI state (`rememberSaveable`). Here the selected tab changes
 * what is loaded, so it moved into the VM (FMVVM-S1), stored in SavedStateHandle because it is
 * user input that should survive process death (FMVVM-P5).
 */
class OrdersViewModel(
    private val repository: OrdersRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val tab = savedStateHandle.getStateFlow(KEY_TAB, OrderTab.Active)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<OrdersUiState> = tab
        .flatMapLatest { selected ->
            repository.observeOrders(selected)
                .map { orders -> OrdersUiState(selected, orders, isLoading = false) }
                .onStart { emit(OrdersUiState(selected, isLoading = true)) }
        }
        .stateIn(viewModelScope, WhileUiSubscribed, OrdersUiState())

    fun selectTab(tab: OrderTab) {
        savedStateHandle[KEY_TAB] = tab
    }

    private companion object {
        const val KEY_TAB = "tab"
    }
}
