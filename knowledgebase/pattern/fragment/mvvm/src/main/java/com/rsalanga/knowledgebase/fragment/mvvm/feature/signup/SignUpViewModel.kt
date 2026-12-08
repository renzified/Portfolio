package com.rsalanga.knowledgebase.fragment.mvvm.feature.signup

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.domain.auth.model.SignUpError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.auth.repository.AuthRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.onFailure
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val MIN_PASSWORD_LENGTH = 8

private val EmailPattern = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

private fun String.isValidEmail() = EmailPattern.matches(this)

/**
 * FMVVM-I1: text the VM validates and submits is a `TextFieldState` owned by the VM — the field
 * edits it synchronously, so there is no StateFlow round-trip per keystroke (no cursor jumps,
 * IME composition stays intact). Validation is derived from it with `snapshotFlow`.
 * This is the one allowed exception to FMVVM-L4 / C5.
 */
class SignUpViewModel(private val repository: AuthRepository) : ViewModel() {
    val email = TextFieldState()
    val password = TextFieldState()

    private val isSubmitting = MutableStateFlow(false)
    private val userMessage = MutableStateFlow<UiText?>(null)

    val uiState: StateFlow<SignUpUiState> = combine(
        snapshotFlow { email.text.toString() to password.text.toString() },
        isSubmitting,
        userMessage
    ) { (emailText, passwordText), submitting, message ->
        SignUpUiState(
            emailError = if (emailText.isNotEmpty() && !emailText.isValidEmail()) {
                UiText.Res(R.string.invalid_email)
            } else {
                null
            },
            canSubmit = emailText.isValidEmail() &&
                passwordText.length >= MIN_PASSWORD_LENGTH &&
                !submitting,
            isSubmitting = submitting,
            userMessage = message
        )
    }.stateIn(viewModelScope, WhileUiSubscribed, SignUpUiState())

    fun submit() {
        val emailText = email.text.toString()
        val passwordText = password.text.toString()
        viewModelScope.launch {
            isSubmitting.value = true
            repository.signUp(emailText, passwordText)
                .onSuccess { _ ->
                    // Programmatic changes go through the TextFieldState API.
                    email.clearText()
                    password.clearText()
                    userMessage.value = UiText.Res(R.string.signed_up)
                }
                .onFailure { error ->
                    // FMVVM-D4: one case per business outcome, chosen exhaustively.
                    userMessage.value = when (error) {
                        SignUpError.EmailTaken -> UiText.Res(R.string.signup_failed)
                        SignUpError.Network -> UiText.Res(R.string.error_generic)
                    }
                }
            isSubmitting.value = false
        }
    }

    fun messageShown() {
        userMessage.value = null
    }
}
