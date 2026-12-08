package com.rsalanga.knowledgebase.fragment.mvvm.data.orders

import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.model.Order
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.model.OrderTab
import com.rsalanga.knowledgebase.fragment.mvvm.domain.orders.repository.OrdersRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

private const val NETWORK_DELAY_MS = 700L

// FMVVM-A6: every repository in this file has an in-process source, so each one holds domain
// models directly. Compare data/task and data/profile, which have external schemas.

// ---- Orders (FMVVM-S6) ---------------------------------------------------------------------

class InMemoryOrdersRepository : OrdersRepository {
    private val active = listOf(Order(11, "Desk lamp", 3_900), Order(12, "Notebook", 450))
    private val past = listOf(Order(1, "Fountain pen", 2_400))

    override fun observeOrders(tab: OrderTab): Flow<List<Order>> = flow {
        delay(NETWORK_DELAY_MS)
        emit(if (tab == OrderTab.Active) active else past)
    }
}
