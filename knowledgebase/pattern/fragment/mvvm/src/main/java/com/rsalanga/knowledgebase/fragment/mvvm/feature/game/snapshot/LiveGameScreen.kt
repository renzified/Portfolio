package com.rsalanga.knowledgebase.fragment.mvvm.feature.game.snapshot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.unit.dp
import androidx.fragment.app.Fragment
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import java.util.Locale

@Composable
fun LiveGameScreen(
    state: LiveGameUiState,
    onStartClick: () -> Unit,
    onPauseClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(
        title = "Game · snapshot state",
        onBack = onBack,
        modifier = modifier
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // FMVVM-C8 (Style B): pass the state object; each child reads inside itself.
            Header(state)
            ScoreBadge(state)
            // FMVVM-I3: pass a provider; the bar reads it in the draw phase.
            LevelProgressBar(progress = { state.levelProgress })
            Milestones(state)
            Controls(state, onStart = onStartClick, onPause = onPauseClick)
            RuleNote(
                "Each tick invalidates only ScoreBadge; the progress bar only redraws. " +
                    "The Fragment's content and Header never rerun."
            )
        }
    }
}

@Composable
private fun Header(state: LiveGameUiState) {
    Text(state.levelName, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun ScoreBadge(state: LiveGameUiState) {
    Text("${state.timeSurvived} ticks · ${String.format(Locale.US, "%.2f", state.score)}")
}

@Composable
private fun LevelProgressBar(progress: () -> Float, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceVariant
    Spacer(
        modifier
            .fillMaxWidth()
            .height(8.dp)
            .drawBehind {
                drawRect(track)
                drawRect(color, size = size.copy(width = size.width * progress()))
            }
    )
}

@Composable
private fun Milestones(state: LiveGameUiState) {
    Text("Levels cleared at tick: ${state.milestones.joinToString().ifEmpty { "–" }}")
}

@Composable
private fun Controls(state: LiveGameUiState, onStart: () -> Unit, onPause: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = onStart, enabled = !state.isRunning) { Text("Start") }
        OutlinedButton(onClick = onPause, enabled = state.isRunning) { Text("Pause") }
    }
}
