package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.rename

import androidx.fragment.app.DialogFragment
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText

data class RenameTaskUiState(
    val isSaving: Boolean = false,
    val canSave: Boolean = false,
    val error: UiText? = null,
    /** FMVVM-E3: outcome → the DialogFragment closes itself. */
    val dismissed: Boolean = false
)
