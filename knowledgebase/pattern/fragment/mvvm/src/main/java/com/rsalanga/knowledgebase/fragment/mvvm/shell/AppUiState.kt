package com.rsalanga.knowledgebase.fragment.mvvm.shell

import com.rsalanga.knowledgebase.fragment.mvvm.core.messages.UserMessage
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.model.Session

data class AppUiState(
    val session: Session = Session.Unknown,
    /** FMVVM-N6: head of the app-level queue. */
    val message: UserMessage? = null
)
