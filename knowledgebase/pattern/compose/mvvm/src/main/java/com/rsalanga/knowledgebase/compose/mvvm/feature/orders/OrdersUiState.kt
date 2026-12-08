package com.rsalanga.knowledgebase.compose.mvvm.feature.orders

import com.rsalanga.knowledgebase.compose.mvvm.domain.orders.Order
import com.rsalanga.knowledgebase.compose.mvvm.domain.orders.OrderTab

data class OrdersUiState(
    val selectedTab: OrderTab = OrderTab.Active,
    val orders: List<Order> = emptyList(),
    val isLoading: Boolean = true
)
