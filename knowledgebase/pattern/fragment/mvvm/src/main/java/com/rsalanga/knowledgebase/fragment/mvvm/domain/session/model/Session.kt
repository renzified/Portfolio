package com.rsalanga.knowledgebase.fragment.mvvm.domain.session.model

sealed interface Session {
    /** Before the shell has read the session. Navigation ignores it. */
    data object Unknown : Session

    data class SignedIn(val userName: String) : Session

    data object SignedOut : Session
}
