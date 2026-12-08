package com.rsalanga.knowledgebase.compose.mvvm.domain.search.repository

import com.rsalanga.knowledgebase.compose.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.DataError

interface SearchRepository {
    suspend fun search(query: String): AppResult<List<String>, DataError>
}
