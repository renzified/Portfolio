package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.EmptyState
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.FullScreenLoading
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote

@Composable
fun TaskDetailScreen(
    state: TaskDetailUiState,
    onToggleDone: () -> Unit,
    onEditClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Task", onBack = onBack, modifier = modifier) { padding ->
        when (state) {
            TaskDetailUiState.Loading -> FullScreenLoading(Modifier.padding(padding))

            TaskDetailUiState.NotFound ->
                EmptyState("This task no longer exists", Modifier.padding(padding))

            is TaskDetailUiState.Content -> Column(
                modifier = Modifier.padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(state.task.title, style = MaterialTheme.typography.headlineSmall)
                Text("Priority: ${state.task.priority}")
                Text("Label: ${state.task.labelName ?: "none"}")
                Text(if (state.task.done) "Done" else "Not done")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onToggleDone) {
                        Text(if (state.task.done) "Mark not done" else "Mark done")
                    }
                    Button(onClick = onEditClick) { Text("Edit") }
                }
                RuleNote(
                    "N1/N2: TaskDetailKey carries only the id; Koin decoded it with toRoute() " +
                        "and passed it to the VM constructor. Toggle here and go back: the list " +
                        "is already updated (N5)."
                )
            }
        }
    }
}
