package com.rsalanga.knowledgebase.compose.mvvm.feature.game.snapshot

import androidx.compose.runtime.Composable
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LiveGameRoute(onBack: () -> Unit, viewModel: LiveGameViewModel = koinViewModel()) {
    LiveGameScreen(
        state = viewModel.uiState, // NO read here — just a reference, so this never recomposes
        onStartClick = viewModel::start,
        onPauseClick = viewModel::pause,
        onBack = onBack
    )
}
