package com.rsalanga.knowledgebase.compose.mvvm.feature.game.stateflow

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
import com.rsalanga.knowledgebase.compose.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.compose.mvvm.core.designsystem.component.RuleNote
import java.util.Locale

@Composable
fun GameScreen(
    state: GameUiState,
    onStartClick: () -> Unit,
    onPauseClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Game · StateFlow", onBack = onBack, modifier = modifier) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // MVVM-C8 (Style A): pass each child only the fields it reads. Header's param
            // doesn't change on tick, so it is skipped.
            Header(levelName = state.levelName)
            ScoreBadge(timeSurvived = state.timeSurvived, score = state.score)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onStartClick, enabled = !state.isRunning) { Text("Start") }
                OutlinedButton(onClick = onPauseClick, enabled = state.isRunning) {
                    Text("Pause")
                }
            }
            RuleNote(
                "Every tick invalidates this Route (it reads `state`). Header is skipped " +
                    "because levelName is unchanged. Fine for 1 update/second."
            )
        }
    }
}

@Composable
private fun Header(levelName: String) {
    Text(levelName, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun ScoreBadge(timeSurvived: Int, score: Double) {
    Text("${timeSurvived}s · ${String.format(Locale.US, "%.2f", score)}")
}
