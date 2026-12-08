package com.rsalanga.knowledgebase.fragment.mvvm.feature.volume.components

import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * FMVVM-I2: per-frame drag values never go to the VM. They stay in local state while dragging;
 * only the result is committed.
 */
@Composable
internal fun VolumeSlider(
    volume: Float,
    onVolumeCommit: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var dragging by remember { mutableStateOf<Float?>(null) }
    Slider(
        value = dragging ?: volume,
        onValueChange = { dragging = it }, // per frame → local only
        onValueChangeFinished = {
            dragging?.let(onVolumeCommit) // once → VM
            dragging = null
        },
        modifier = modifier
    )
}
