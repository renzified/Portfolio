package com.rsalanga.knowledgebase.fragment.mvvm.data.search

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.search.repository.SearchRepository
import kotlinx.coroutines.delay

private const val NETWORK_DELAY_MS = 700L

// ---- Search (FMVVM-I4) ---------------------------------------------------------------------

/** Searching for "error" fails, to show the error phase (deliberate; do not fix). */
class InMemorySearchRepository : SearchRepository {
    private val fruits = listOf(
        "Apple", "Apricot", "Banana", "Blackberry", "Blueberry", "Cherry", "Grape", "Kiwi",
        "Lemon", "Lime", "Mango", "Melon", "Orange", "Papaya", "Peach", "Pear", "Plum"
    )

    override suspend fun search(query: String): AppResult<List<String>, DataError> {
        delay(NETWORK_DELAY_MS)
        return if (query.equals("error", ignoreCase = true)) {
            AppResult.Failure(DataError.Network)
        } else {
            AppResult.Success(fruits.filter { it.contains(query, ignoreCase = true) })
        }
    }
}
