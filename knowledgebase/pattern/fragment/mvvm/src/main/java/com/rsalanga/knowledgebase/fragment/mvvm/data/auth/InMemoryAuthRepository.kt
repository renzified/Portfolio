package com.rsalanga.knowledgebase.fragment.mvvm.data.auth

import com.rsalanga.knowledgebase.fragment.mvvm.domain.auth.model.SignUpError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.auth.repository.AuthRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import kotlinx.coroutines.delay

private const val NETWORK_DELAY_MS = 700L

// ---- Auth (FMVVM-I1) -----------------------------------------------------------------------

/** "taken@example.com" is already registered (deliberate; do not fix). */
class InMemoryAuthRepository : AuthRepository {
    override suspend fun signUp(email: String, password: String): AppResult<Unit, SignUpError> {
        delay(NETWORK_DELAY_MS)
        return if (email.equals("taken@example.com", ignoreCase = true)) {
            AppResult.Failure(SignUpError.EmailTaken)
        } else {
            AppResult.Success(Unit)
        }
    }
}
