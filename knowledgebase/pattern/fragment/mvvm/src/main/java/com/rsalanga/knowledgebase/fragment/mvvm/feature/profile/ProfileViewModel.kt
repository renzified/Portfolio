package com.rsalanga.knowledgebase.fragment.mvvm.feature.profile

import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.fold
import com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.repository.ProfileRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

private val LoadFailed = UiText.Res(R.string.profile_load_failed)

/**
 * FMVVM-P3: no `init { viewModelScope.launch { load() } }`. The one-shot load is a cold flow inside
 * the stateIn chain, restarted by a retry trigger. It runs only when the UI subscribes, can be
 * retried cleanly, and is trivial to test.
 */
class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {
    private val retries = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ProfileUiState> = retries
        .flatMapLatest { _ ->
            flow<ProfileUiState> {
                emit(ProfileUiState.Loading)
                emit(
                    repository.loadProfile().fold(
                        onSuccess = { ProfileUiState.Content(it) },
                        onFailure = { _ -> ProfileUiState.Error(LoadFailed) }
                    )
                )
            }
        }
        .stateIn(viewModelScope, WhileUiSubscribed, ProfileUiState.Loading)

    fun retry() = retries.update { it + 1 }
}
