package com.rsalanga.knowledgebase.fragment.mvvm.data.store

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model.Discount
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.model.PromoError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.store.repository.PromoRepository
import kotlinx.coroutines.delay

private const val NETWORK_DELAY_MS = 500L

private const val SAVE5_DISCOUNT_CENTS = 500L

/**
 * Accepts "SAVE5" only, so both the success and failure paths can be tried.
 * FMVVM-D4: "unknown code" is reported as [PromoError.UnknownCode], not as an exception.
 */
class InMemoryPromoRepository : PromoRepository {
    override suspend fun validate(code: String): AppResult<Discount, PromoError> {
        delay(NETWORK_DELAY_MS)
        return if (code.trim().equals("SAVE5", ignoreCase = true)) {
            AppResult.Success(Discount("SAVE5", SAVE5_DISCOUNT_CENTS))
        } else {
            AppResult.Failure(PromoError.UnknownCode)
        }
    }
}
