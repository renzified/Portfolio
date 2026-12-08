package com.rsalanga.knowledgebase.fragment.mvvm.feature.search

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.fold
import com.rsalanga.knowledgebase.fragment.mvvm.domain.search.repository.SearchRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

private const val DEBOUNCE_MS = 300L

/**
 * FMVVM-I4: debounce lives in the VM, not in the UI. `flatMapLatest` cancels the previous search
 * when the query changes. The query itself is a VM-owned TextFieldState (FMVVM-I1).
 */
class SearchViewModel(private val repository: SearchRepository) : ViewModel() {
    val query = TextFieldState()

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<SearchUiState> = snapshotFlow { query.text.toString().trim() }
        .debounce(DEBOUNCE_MS)
        .distinctUntilChanged()
        .flatMapLatest { text -> if (text.isEmpty()) flowOf(SearchUiState.Idle) else search(text) }
        .stateIn(viewModelScope, WhileUiSubscribed, SearchUiState.Idle)

    private fun search(text: String) = flow<SearchUiState> {
        emit(SearchUiState.Searching)
        emit(
            repository.search(text).fold(
                onSuccess = { SearchUiState.Results(it) },
                onFailure = { _ -> SearchUiState.Error(UiText.Res(R.string.search_failed)) }
            )
        )
    }
}
