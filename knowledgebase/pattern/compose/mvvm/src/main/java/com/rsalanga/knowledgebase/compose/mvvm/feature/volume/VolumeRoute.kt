package com.rsalanga.knowledgebase.compose.mvvm.feature.volume

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun VolumeRoute(onBack: () -> Unit, viewModel: VolumeViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    VolumeScreen(state = state, onVolumeCommit = viewModel::setVolume, onBack = onBack)
}
