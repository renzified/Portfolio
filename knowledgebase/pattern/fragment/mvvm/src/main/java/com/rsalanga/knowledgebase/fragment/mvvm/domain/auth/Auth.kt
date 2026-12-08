package com.rsalanga.knowledgebase.fragment.mvvm.domain.auth

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DomainError

/** FMVVM-D4: "email taken" is a business outcome, so it is a case of its own, not a string. */
sealed interface SignUpError : DomainError {
    data object EmailTaken : SignUpError

    data object Network : SignUpError
}

interface AuthRepository {
    suspend fun signUp(email: String, password: String): AppResult<Unit, SignUpError>
}
