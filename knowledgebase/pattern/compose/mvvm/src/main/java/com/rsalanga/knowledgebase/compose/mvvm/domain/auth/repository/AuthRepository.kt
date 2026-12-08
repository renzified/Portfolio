package com.rsalanga.knowledgebase.compose.mvvm.domain.auth.repository

import com.rsalanga.knowledgebase.compose.mvvm.domain.auth.model.SignUpError
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.AppResult

interface AuthRepository {
    suspend fun signUp(email: String, password: String): AppResult<Unit, SignUpError>
}
