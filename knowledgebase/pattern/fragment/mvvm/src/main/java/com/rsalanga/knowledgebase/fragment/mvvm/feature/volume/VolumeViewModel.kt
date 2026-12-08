package com.rsalanga.knowledgebase.fragment.mvvm.feature.volume

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class VolumeViewModel(private val repository: SettingsRepository) : ViewModel() {
    private val commits = MutableStateFlow(0)

    val uiState: StateFlow<VolumeUiState> =
        combine(repository.observeVolume(), commits) { volume, count ->
            VolumeUiState(volume, count)
        }.stateIn(viewModelScope, WhileUiSubscribed, VolumeUiState())

    /** FMVVM-I2: called once per gesture, with the final value only. */
    fun setVolume(volume: Float) {
        commits.update { it + 1 }
        viewModelScope.launch { repository.setVolume(volume) }
    }
}
