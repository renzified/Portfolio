package com.rsalanga.knowledgebase.compose.mvvm.domain.settings

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeVolume(): Flow<Float>

    suspend fun setVolume(volume: Float)
}
