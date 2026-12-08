package com.rsalanga.knowledgebase.compose.mvvm.domain.profile.repository

import com.rsalanga.knowledgebase.compose.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.compose.mvvm.domain.profile.model.Profile

interface ProfileRepository {
    suspend fun loadProfile(): AppResult<Profile, DataError>
}
