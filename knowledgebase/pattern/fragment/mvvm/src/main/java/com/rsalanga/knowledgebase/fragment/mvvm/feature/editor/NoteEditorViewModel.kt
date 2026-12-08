package com.rsalanga.knowledgebase.fragment.mvvm.feature.editor

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.core.messages.UserMessages
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class NoteEditorViewModel(private val userMessages: UserMessages) : ViewModel() {
    val body = TextFieldState()
    private val history = MutableStateFlow(History())

    val uiState: StateFlow<NoteEditorUiState> = history
        .map { h ->
            NoteEditorUiState(
                format = h.current,
                canUndo = h.past.isNotEmpty(),
                canRedo = h.future.isNotEmpty(),
                closed = h.closed
            )
        }
        .stateIn(viewModelScope, WhileUiSubscribed, NoteEditorUiState())

    // FMVVM-E2: one function per intent, named for the intent — the VM doesn't know about buttons.

    fun toggleBold() = applyFormat { it.copy(bold = !it.bold) }

    fun toggleItalic() = applyFormat { it.copy(italic = !it.italic) }

    fun toggleUnderline() = applyFormat { it.copy(underline = !it.underline) }

    fun undo() = history.update { h ->
        val previous = h.past.lastOrNull() ?: return@update h
        h.copy(past = h.past.dropLast(1), current = previous, future = listOf(h.current) + h.future)
    }

    fun redo() = history.update { h ->
        val next = h.future.firstOrNull() ?: return@update h
        h.copy(past = h.past + h.current, current = next, future = h.future.drop(1))
    }

    fun clear() {
        body.clearText()
        history.value = History()
    }

    fun save() {
        userMessages.post(UiText.Res(R.string.note_saved)) // FMVVM-N6: outlives this screen
        history.update { it.copy(closed = true) }
    }

    fun closeHandled() = history.update { it.copy(closed = false) }

    private fun applyFormat(change: (NoteFormat) -> NoteFormat) = history.update { h ->
        h.copy(past = h.past + h.current, current = change(h.current), future = emptyList())
    }

    private data class History(
        val past: List<NoteFormat> = emptyList(),
        val current: NoteFormat = NoteFormat(),
        val future: List<NoteFormat> = emptyList(),
        val closed: Boolean = false
    )
}
