package com.rsalanga.knowledgebase.fragment.mvvm.feature.labels

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.model.Label

@Composable
fun LabelPickerScreen(
    labels: List<Label>,
    selectedLabelId: Long?,
    onLabelClick: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Pick a label", onBack = onBack, modifier = modifier) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            item {
                RuleNote(
                    "N4: choosing a label sets a Fragment result and pops. The editor's " +
                        "result listener forwards it to EditTaskViewModel.selectLabel() once."
                )
            }
            items(items = labels, key = { it.id }) { label ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onLabelClick(label.id) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = label.id == selectedLabelId,
                        onClick = { onLabelClick(label.id) }
                    )
                    Text(label.name)
                }
            }
        }
    }
}
