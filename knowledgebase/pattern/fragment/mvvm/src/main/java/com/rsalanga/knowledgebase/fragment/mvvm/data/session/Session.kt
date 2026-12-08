package com.rsalanga.knowledgebase.fragment.mvvm.data.session

import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.ApplicationScope
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.messages.UserMessages
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.Session
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.SessionRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.SyncService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val SYNC_DURATION_MS = 2_000L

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

/**
 * FMVVM-N6: work that finishes after the screen that started it is gone. It reports through the
 * app message queue, never through a screen's state or an event bus.
 */
class SyncServiceImpl(
    private val userMessages: UserMessages,
    private val applicationScope: ApplicationScope
) : SyncService {
    override fun syncInBackground() {
        applicationScope.launch {
            delay(SYNC_DURATION_MS)
            userMessages.post(UiText.Res(R.string.sync_finished))
        }
    }
}
