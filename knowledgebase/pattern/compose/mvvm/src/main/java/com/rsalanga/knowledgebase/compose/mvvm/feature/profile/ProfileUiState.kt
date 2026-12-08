package com.rsalanga.knowledgebase.compose.mvvm.feature.profile

import com.rsalanga.knowledgebase.compose.mvvm.core.UiText
import com.rsalanga.knowledgebase.compose.mvvm.domain.profile.model.Profile

sealed interface ProfileUiState {
    data object Loading : ProfileUiState

    data class Error(val message: UiText) : ProfileUiState

    /** MVVM-U6: the domain [Profile] already has the shape the screen shows. */
    data class Content(val profile: Profile) : ProfileUiState
}
