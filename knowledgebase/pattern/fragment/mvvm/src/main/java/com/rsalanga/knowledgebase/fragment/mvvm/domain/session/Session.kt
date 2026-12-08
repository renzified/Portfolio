package com.rsalanga.knowledgebase.fragment.mvvm.domain.session

import kotlinx.coroutines.flow.StateFlow

sealed interface Session {
    /** Before the shell has read the session. Navigation ignores it. */
    data object Unknown : Session

    data class SignedIn(val userName: String) : Session

    data object SignedOut : Session
}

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

/**
 * FMVVM-N6: work that finishes after the screen that started it is gone. The ViewModel depends on
 * this interface (FMVVM-A1); `SyncServiceImpl` in data runs it on the application scope.
 */
interface SyncService {
    fun syncInBackground()
}
