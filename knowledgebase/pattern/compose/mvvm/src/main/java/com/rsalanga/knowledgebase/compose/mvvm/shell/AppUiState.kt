package com.rsalanga.knowledgebase.compose.mvvm.shell

import com.rsalanga.knowledgebase.compose.mvvm.core.messages.UserMessage
import com.rsalanga.knowledgebase.compose.mvvm.domain.session.model.Session

data class AppUiState(
    val session: Session = Session.Unknown,
    /** MVVM-N6: head of the app-level queue. */
    val message: UserMessage? = null
)
