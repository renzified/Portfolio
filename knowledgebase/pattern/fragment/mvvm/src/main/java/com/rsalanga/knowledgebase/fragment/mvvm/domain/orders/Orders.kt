package com.rsalanga.knowledgebase.fragment.mvvm.domain.orders

import kotlinx.coroutines.flow.Flow

enum class OrderTab {
    Active,
    Past
}

data class Order(val id: Long, val title: String, val totalCents: Long)

interface OrdersRepository {
    fun observeOrders(tab: OrderTab): Flow<List<Order>>
}
