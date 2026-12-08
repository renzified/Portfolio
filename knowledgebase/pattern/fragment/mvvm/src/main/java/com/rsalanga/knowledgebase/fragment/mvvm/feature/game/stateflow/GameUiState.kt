package com.rsalanga.knowledgebase.fragment.mvvm.feature.game.stateflow

import androidx.compose.runtime.getValue
import kotlinx.coroutines.flow.StateFlow

/**
 * FMVVM-C1 (Style A, the default): one immutable data class in one StateFlow. Every field written
 * by the same event lives here, so a frame can never show new time with old score (FMVVM-C3).
 */
data class GameUiState(
    val levelName: String = "Level 1 - Stay Alive!",
    val timeSurvived: Int = 0,
    val score: Double = 0.0,
    val isRunning: Boolean = false
)
