package com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model.Discount
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model.PromoError

interface PromoRepository {
    suspend fun validate(code: String): AppResult<Discount, PromoError>
}
