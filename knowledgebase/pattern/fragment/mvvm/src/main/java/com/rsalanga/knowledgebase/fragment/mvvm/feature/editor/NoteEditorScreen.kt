package com.rsalanga.knowledgebase.fragment.mvvm.feature.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote

/**
 * FMVVM-E2: more than six actions → a stable holder, built once per VM in the Fragment. Not an
 * MVI-style `Action` sealed class.
 */
@Suppress("LongParameterList") // A holder of lambdas is the point of this class.
@Immutable
data class NoteEditorActions(
    val onBold: () -> Unit,
    val onItalic: () -> Unit,
    val onUnderline: () -> Unit,
    val onUndo: () -> Unit,
    val onRedo: () -> Unit,
    val onClear: () -> Unit,
    val onSave: () -> Unit
)

@OptIn(ExperimentalLayoutApi::class) // FlowRow, on Compose versions where it is still marked
@Composable
fun NoteEditorScreen(
    state: NoteEditorUiState,
    body: TextFieldState,
    actions: NoteEditorActions,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Note editor", onBack = onBack, modifier = modifier) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(state.format.bold, actions.onBold, label = { Text("Bold") })
                FilterChip(state.format.italic, actions.onItalic, label = { Text("Italic") })
                FilterChip(
                    state.format.underline,
                    actions.onUnderline,
                    label = { Text("Underline") }
                )
                OutlinedButton(onClick = actions.onUndo, enabled = state.canUndo) { Text("Undo") }
                OutlinedButton(onClick = actions.onRedo, enabled = state.canRedo) { Text("Redo") }
                OutlinedButton(onClick = actions.onClear) { Text("Clear") }
                OutlinedButton(onClick = actions.onSave) { Text("Save") }
            }
            OutlinedTextField(
                state = body,
                textStyle = state.format.toTextStyle(),
                label = { Text("Note") },
                modifier = Modifier.fillMaxWidth()
            )
            RuleNote("E2: seven actions travel as one NoteEditorActions holder.")
        }
    }
}

private fun NoteFormat.toTextStyle() = TextStyle(
    fontWeight = if (bold) FontWeight.Bold else null,
    fontStyle = if (italic) FontStyle.Italic else null,
    textDecoration = if (underline) TextDecoration.Underline else null
)
