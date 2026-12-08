package com.rsalanga.knowledgebase.fragment.mvvm.feature.signin

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.domain.session.repository.SessionRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SignInViewModel(private val sessionRepository: SessionRepository) : ViewModel() {
    val name = TextFieldState()

    val uiState: StateFlow<SignInUiState> = snapshotFlow { name.text.isNotBlank() }
        .map { SignInUiState(canSignIn = it) }
        .stateIn(viewModelScope, WhileUiSubscribed, SignInUiState())

    /** FMVVM-N7: just state. MainActivity navigates to the catalog when it sees SignedIn. */
    fun signIn() = sessionRepository.signIn(name.text.toString())
}
