package com.rsalanga.knowledgebase.fragment.mvvm.feature.editor

import androidx.compose.ui.text.TextStyle

/** FMVVM-M8: the VM says *which* formats are on; the UI turns that into a TextStyle. */
data class NoteFormat(
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false
)

data class NoteEditorUiState(
    val format: NoteFormat = NoteFormat(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val closed: Boolean = false
)
