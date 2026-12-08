package com.rsalanga.knowledgebase.compose.mvvm.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.compose.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.compose.mvvm.domain.session.model.Session
import com.rsalanga.knowledgebase.compose.mvvm.domain.session.repository.SessionRepository
import com.rsalanga.knowledgebase.compose.mvvm.domain.session.repository.SyncService
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * MVVM-N7: signing out only changes session **state**. This VM does not navigate and nobody
 * broadcasts "logged out"; the app shell sees the new state and rewrites the back stack, which
 * also clears this VM (its entry leaves the stack).
 *
 * MVVM-N6: background sync reports back through the app message queue after this screen may be
 * long gone.
 */
class AccountViewModel(
    private val sessionRepository: SessionRepository,
    private val syncService: SyncService
) : ViewModel() {

    val uiState: StateFlow<AccountUiState> = sessionRepository.session
        .map { AccountUiState(userName = (it as? Session.SignedIn)?.userName) }
        .stateIn(viewModelScope, WhileUiSubscribed, AccountUiState())

    fun signOut() = sessionRepository.signOut()

    fun expireSession() = sessionRepository.expire()

    fun syncInBackground() = syncService.syncInBackground()
}
