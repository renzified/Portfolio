package com.rsalanga.knowledgebase.fragment.mvvm.domain.search.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError

interface SearchRepository {
    suspend fun search(query: String): AppResult<List<String>, DataError>
}
