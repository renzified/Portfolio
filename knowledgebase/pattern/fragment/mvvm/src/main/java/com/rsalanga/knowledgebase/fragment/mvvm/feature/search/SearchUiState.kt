package com.rsalanga.knowledgebase.fragment.mvvm.feature.search

import androidx.compose.foundation.lazy.items
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText

sealed interface SearchUiState {
    data object Idle : SearchUiState

    data object Searching : SearchUiState

    data class Results(val items: List<String>) : SearchUiState

    data class Error(val message: UiText) : SearchUiState
}
