package com.rsalanga.knowledgebase.compose.mvvm.feature.game.stateflow

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun GameRoute(onBack: () -> Unit, viewModel: GameViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle() // the read happens here
    GameScreen(
        state = state,
        onStartClick = viewModel::start,
        onPauseClick = viewModel::pause,
        onBack = onBack
    )
}
