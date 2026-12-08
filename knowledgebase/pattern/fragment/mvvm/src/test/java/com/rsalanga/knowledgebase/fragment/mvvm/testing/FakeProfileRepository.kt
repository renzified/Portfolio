package com.rsalanga.knowledgebase.fragment.mvvm.testing

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.model.Profile
import com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.repository.ProfileRepository

class FakeProfileRepository : ProfileRepository {
    var nextResult: AppResult<Profile, DataError> = AppResult.Failure(DataError.Network)
    var calls = 0
        private set

    override suspend fun loadProfile(): AppResult<Profile, DataError> {
        calls++
        return nextResult
    }
}
