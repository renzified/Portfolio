package com.rsalanga.knowledgebase.compose.mvvm.data.settings

import com.rsalanga.knowledgebase.compose.mvvm.domain.settings.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val DEFAULT_VOLUME = 0.5f

// ---- Settings (MVVM-I2) -------------------------------------------------------------------

class InMemorySettingsRepository : SettingsRepository {
    private val volume = MutableStateFlow(DEFAULT_VOLUME)

    override fun observeVolume(): Flow<Float> = volume.asStateFlow()

    override suspend fun setVolume(volume: Float) {
        this.volume.value = volume
    }
}
