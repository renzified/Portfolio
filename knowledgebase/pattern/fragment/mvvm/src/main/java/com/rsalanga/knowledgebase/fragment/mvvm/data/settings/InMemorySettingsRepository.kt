package com.rsalanga.knowledgebase.fragment.mvvm.data.settings

import com.rsalanga.knowledgebase.fragment.mvvm.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val DEFAULT_VOLUME = 0.5f

// ---- Settings (FMVVM-I2) -------------------------------------------------------------------

class InMemorySettingsRepository : SettingsRepository {
    private val volume = MutableStateFlow(DEFAULT_VOLUME)

    override fun observeVolume(): Flow<Float> = volume.asStateFlow()

    override suspend fun setVolume(volume: Float) {
        this.volume.value = volume
    }
}
