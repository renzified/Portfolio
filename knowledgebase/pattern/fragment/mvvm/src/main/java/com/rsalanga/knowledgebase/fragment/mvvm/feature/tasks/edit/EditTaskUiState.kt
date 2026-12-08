package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.edit

import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Priority

/** A form: no exclusive phases after load, so a flat data class is right (FMVVM-M1). */
data class EditTaskUiState(
    val isNew: Boolean = true,
    val selectedLabelId: Long? = null,
    val labelName: String? = null,
    val priority: Priority = Priority.Normal,
    val canSave: Boolean = false,
    val isSaving: Boolean = false,
    val hasPhoto: Boolean = false,
    // FMVVM-E3: one-off outcomes are state; each has an `xHandled()`/`messageShown()` callback.
    val navigateBack: Boolean = false,
    val requestCameraPermission: Boolean = false,
    val userMessage: UiText? = null
)
