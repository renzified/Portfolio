package com.rsalanga.knowledgebase.compose.mvvm.feature.signup

import com.rsalanga.knowledgebase.compose.mvvm.core.UiText

data class SignUpUiState(
    val emailError: UiText? = null,
    val canSubmit: Boolean = false,
    val isSubmitting: Boolean = false,
    val userMessage: UiText? = null
)
