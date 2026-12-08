package com.rsalanga.knowledgebase.fragment.mvvm.data.session

import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.messages.UserMessages
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.model.Session
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InMemorySessionRepository(private val userMessages: UserMessages) : SessionRepository {
    private val _session = MutableStateFlow<Session>(Session.SignedIn(userName = "Demo user"))
    override val session: StateFlow<Session> = _session.asStateFlow()

    override fun signIn(userName: String) {
        _session.value = Session.SignedIn(userName.trim())
    }

    override fun signOut() {
        _session.value = Session.SignedOut
    }

    override fun expire() {
        _session.value = Session.SignedOut
        userMessages.post(UiText.Res(R.string.session_expired)) // FMVVM-N6: not from a screen
    }
}
