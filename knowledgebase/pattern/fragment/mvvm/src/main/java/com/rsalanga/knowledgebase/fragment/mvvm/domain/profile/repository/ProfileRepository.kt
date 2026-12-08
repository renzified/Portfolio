package com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.model.Profile

interface ProfileRepository {
    suspend fun loadProfile(): AppResult<Profile, DataError>
}
