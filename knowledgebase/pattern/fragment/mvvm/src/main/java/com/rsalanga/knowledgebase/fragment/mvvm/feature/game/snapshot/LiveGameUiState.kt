package com.rsalanga.knowledgebase.fragment.mvvm.feature.game.snapshot

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

/**
 * FMVVM-C4 (Style B): chosen because the ticker runs ~20×/s and many independent readers each
 * need a different field (Tree 2).
 *
 * FMVVM-C4a: public read-only `@Stable` interface…
 */
@Stable
interface LiveGameUiState {
    val levelName: String
    val timeSurvived: Int
    val score: Double

    /** 0..1 within the current level; changes every tick, so it is read in draw (FMVVM-I3). */
    val levelProgress: Float

    /** FMVVM-C4d: changes element by element. */
    val milestones: List<Int>
    val isRunning: Boolean
}
