package com.rsalanga.knowledgebase.fragment.mvvm.domain.auth.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.auth.model.SignUpError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult

interface AuthRepository {
    suspend fun signUp(email: String, password: String): AppResult<Unit, SignUpError>
}
