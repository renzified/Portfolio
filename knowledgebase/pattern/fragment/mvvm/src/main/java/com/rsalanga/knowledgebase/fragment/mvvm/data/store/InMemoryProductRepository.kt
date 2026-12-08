package com.rsalanga.knowledgebase.fragment.mvvm.data.store

import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model.Product
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// FMVVM-A6: in-process sources, so these repositories hold domain models directly.

class InMemoryProductRepository : ProductRepository {
    private val products = MutableStateFlow(
        listOf(
            Product(1, "Notebook", 450),
            Product(2, "Fountain pen", 2_400),
            Product(3, "Desk lamp", 3_900),
            Product(4, "Sticky notes", 300)
        )
    )

    override fun observeProducts(): Flow<List<Product>> = products.asStateFlow()
}
