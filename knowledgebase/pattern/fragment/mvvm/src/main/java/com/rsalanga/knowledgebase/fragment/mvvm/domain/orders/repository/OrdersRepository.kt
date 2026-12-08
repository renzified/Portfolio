package com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.model.Order
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.model.OrderTab
import kotlinx.coroutines.flow.Flow

interface OrdersRepository {
    fun observeOrders(tab: OrderTab): Flow<List<Order>>
}
