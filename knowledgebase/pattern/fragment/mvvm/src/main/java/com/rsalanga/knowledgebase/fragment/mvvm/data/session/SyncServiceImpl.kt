package com.rsalanga.knowledgebase.fragment.mvvm.data.session

import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.ApplicationScope
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.messages.UserMessages
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.repository.SyncService
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SYNC_DURATION_MS = 2_000L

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
