package com.rsalanga.knowledgebase.compose.mvvm.domain.session.repository

import com.rsalanga.knowledgebase.compose.mvvm.domain.session.model.Session
import kotlinx.coroutines.flow.StateFlow

/**
 * MVVM-N7: logout / session expiry are **state** here, not broadcasts. Only the code that owns
 * the back stack observes it (`shell/AppRoot.kt`).
 */
interface SessionRepository {
    val session: StateFlow<Session>

    fun signIn(userName: String)

    fun signOut()

    /** Simulates the server rejecting the token: a non-screen source of state change. */
    fun expire()
}
