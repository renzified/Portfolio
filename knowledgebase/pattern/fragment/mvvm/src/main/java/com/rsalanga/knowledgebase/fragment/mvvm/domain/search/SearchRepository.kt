package com.rsalanga.knowledgebase.fragment.mvvm.domain.search

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError

interface SearchRepository {
    suspend fun search(query: String): AppResult<List<String>, DataError>
}
