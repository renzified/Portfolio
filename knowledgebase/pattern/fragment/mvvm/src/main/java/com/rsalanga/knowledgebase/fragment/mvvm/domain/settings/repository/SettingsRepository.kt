package com.rsalanga.knowledgebase.fragment.mvvm.domain.settings.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeVolume(): Flow<Float>

    suspend fun setVolume(volume: Float)
}
