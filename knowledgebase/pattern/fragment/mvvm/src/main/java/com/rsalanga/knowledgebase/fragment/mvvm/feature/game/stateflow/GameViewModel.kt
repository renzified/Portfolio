package com.rsalanga.knowledgebase.fragment.mvvm.feature.game.stateflow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val TICK_MS = 1_000L

private const val POINTS_PER_TICK = 10.0

private const val TIME_BONUS = 0.01

/**
 * FMVVM-C5: this VM uses StateFlow only — no `mutableStateOf` next to it.
 * FMVVM-C6: it does NOT expose per-field flows (`uiState.map { it.score }.stateIn(…)`) to fake
 * granularity. If that were needed, the answer is Style B (`../snapshot`).
 */
class GameViewModel : ViewModel() {
    // FMVVM-L5: mutable state is private; the public face is read-only.
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()
    private var ticker: Job? = null

    fun start() {
        if (ticker?.isActive == true) return
        _uiState.update { it.copy(isRunning = true) }
        ticker = viewModelScope.launch {
            while (isActive) {
                delay(TICK_MS)
                tick()
            }
        }
    }

    fun pause() {
        ticker?.cancel()
        _uiState.update { it.copy(isRunning = false) }
    }

    /**
     * FMVVM-C2: `update {}` is an atomic compare-and-set.
     * FMVVM-C7: new values are computed into locals first, so the score uses the NEW time — the
     * same result as the snapshot version.
     */
    fun tick() = _uiState.update { current ->
        val time = current.timeSurvived + 1
        val score = current.score + POINTS_PER_TICK + TIME_BONUS * time
        current.copy(timeSurvived = time, score = score)
    }
}
