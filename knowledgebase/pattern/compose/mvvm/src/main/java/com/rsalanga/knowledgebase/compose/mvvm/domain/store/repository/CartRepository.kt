package com.rsalanga.knowledgebase.compose.mvvm.domain.store.repository

import com.rsalanga.knowledgebase.compose.mvvm.domain.store.model.Cart
import kotlinx.coroutines.flow.Flow

/** MVVM-V4: one cart, observed by every screen that shows it. */
interface CartRepository {
    fun observeCart(): Flow<Cart>

    suspend fun add(productId: Long)

    suspend fun clear()
}
