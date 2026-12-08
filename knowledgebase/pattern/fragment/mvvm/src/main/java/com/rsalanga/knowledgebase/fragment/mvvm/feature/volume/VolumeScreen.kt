package com.rsalanga.knowledgebase.fragment.mvvm.feature.volume

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.feature.volume.components.VolumeSlider

private const val PERCENT = 100

@Composable
fun VolumeScreen(
    state: VolumeUiState,
    onVolumeCommit: (Float) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "Volume", onBack = onBack, modifier = modifier) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VolumeSlider(volume = state.volume, onVolumeCommit = onVolumeCommit)
            Text("Saved volume: ${(state.volume * PERCENT).toInt()}%")
            Text("Values sent to the VM: ${state.commits}")
            RuleNote("I2: dragging updates only local state. The VM gets one call when you let go.")
        }
    }
}
