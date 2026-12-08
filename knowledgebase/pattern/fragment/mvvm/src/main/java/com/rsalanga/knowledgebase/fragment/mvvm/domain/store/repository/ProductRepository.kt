package com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun observeProducts(): Flow<List<Product>>
}
