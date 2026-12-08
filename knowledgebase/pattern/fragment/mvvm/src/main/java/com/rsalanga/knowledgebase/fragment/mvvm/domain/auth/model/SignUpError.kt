package com.rsalanga.knowledgebase.fragment.mvvm.domain.auth.model

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DomainError

/** FMVVM-D4: "email taken" is a business outcome, so it is a case of its own, not a string. */
sealed interface SignUpError : DomainError {
    data object EmailTaken : SignUpError

    data object Network : SignUpError
}
