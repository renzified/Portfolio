package com.rsalanga.knowledgebase.fragment.mvvm.feature.orders

import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.Order
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.OrderTab

data class OrdersUiState(
    val selectedTab: OrderTab = OrderTab.Active,
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = true
)
