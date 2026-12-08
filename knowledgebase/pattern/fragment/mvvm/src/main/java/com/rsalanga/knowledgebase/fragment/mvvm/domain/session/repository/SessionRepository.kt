package com.rsalanga.knowledgebase.fragment.mvvm.domain.session.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.model.Session
import kotlinx.coroutines.flow.StateFlow

/**
 * FMVVM-N7: logout / session expiry are **state** here, not broadcasts. Only the code that owns
 * the back stack observes it (`MainActivity.kt`).
 */
interface SessionRepository {
    val session: StateFlow<Session>

    fun signIn(userName: String)

    fun signOut()

    /** Simulates the server rejecting the token: a non-screen source of state change. */
    fun expire()
}
