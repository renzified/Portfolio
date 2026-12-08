package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.rename

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.asString

@Composable
fun RenameTaskScreen(
    state: RenameTaskUiState,
    name: TextFieldState,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Rename task", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(state = name, label = { Text("Name") })
            state.error?.let { Text(it.asString(), color = MaterialTheme.colorScheme.error) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onCancelClick) { Text("Cancel") }
                TextButton(onClick = onSaveClick, enabled = state.canSave) {
                    Text(if (state.isSaving) "Saving…" else "Save")
                }
            }
        }
    }
}
