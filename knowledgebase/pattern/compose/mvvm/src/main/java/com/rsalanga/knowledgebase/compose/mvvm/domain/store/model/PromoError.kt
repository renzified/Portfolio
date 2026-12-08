package com.rsalanga.knowledgebase.compose.mvvm.domain.store.model

import com.rsalanga.knowledgebase.compose.mvvm.domain.common.DomainError

/** MVVM-D4: the source reports a business outcome ("no such code"), so the area has its own error. */
sealed interface PromoError : DomainError {
    data object UnknownCode : PromoError

    data object Network : PromoError
}
