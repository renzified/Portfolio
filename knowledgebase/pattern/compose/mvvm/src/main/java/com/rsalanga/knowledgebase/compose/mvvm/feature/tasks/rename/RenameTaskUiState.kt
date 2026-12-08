package com.rsalanga.knowledgebase.compose.mvvm.feature.tasks.rename

import com.rsalanga.knowledgebase.compose.mvvm.core.UiText

data class RenameTaskUiState(
    val isSaving: Boolean = false,
    val canSave: Boolean = false,
    val error: UiText? = null,
    /** MVVM-E3: outcome → the Route closes the dialog. */
    val dismissed: Boolean = false
)
