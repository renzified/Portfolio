package com.rsalanga.knowledgebase.fragment.mvvm.feature.game.snapshot

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val FRAME_MS = 50L

private const val POINTS_PER_TICK = 10.0

private const val TIME_BONUS = 0.01

private const val TICKS_PER_LEVEL = 100

/** …FMVVM-C4a: private mutable implementation. FMVVM-C4c: primitive specialisations. */
private class MutableLiveGameUiState : LiveGameUiState {
    override var levelName by mutableStateOf("Level 1 - Stay Alive!")
    override var timeSurvived by mutableIntStateOf(0)
    override var score by mutableDoubleStateOf(0.0)
    override var levelProgress by mutableFloatStateOf(0f)
    override val milestones = mutableStateListOf<Int>()
    override var isRunning by mutableStateOf(false)
}

class LiveGameViewModel : ViewModel() {
    private val _uiState = MutableLiveGameUiState()
    val uiState: LiveGameUiState = _uiState // FMVVM-L5: read-only face only
    private var ticker: Job? = null

    fun start() {
        if (ticker?.isActive == true) return
        _uiState.isRunning = true // single-property write: may be bare (C4b)
        ticker = viewModelScope.launch {
            while (isActive) {
                delay(FRAME_MS)
                tick()
            }
        }
    }

    fun pause() {
        ticker?.cancel()
        _uiState.isRunning = false
    }

    /**
     * FMVVM-C4b: a write touching several properties goes in `withMutableSnapshot`, so readers
     * never see time updated without score (isolation) and all fields apply together
     * (atomicity). FMVVM-C7: computed into locals first.
     */
    fun tick() {
        Snapshot.withMutableSnapshot {
            val time = _uiState.timeSurvived + 1
            val score = _uiState.score + POINTS_PER_TICK + TIME_BONUS * time
            _uiState.timeSurvived = time
            _uiState.score = score
            _uiState.levelProgress = (time % TICKS_PER_LEVEL) / TICKS_PER_LEVEL.toFloat()
            if (time % TICKS_PER_LEVEL == 0) _uiState.milestones += time
        }
    }
}
