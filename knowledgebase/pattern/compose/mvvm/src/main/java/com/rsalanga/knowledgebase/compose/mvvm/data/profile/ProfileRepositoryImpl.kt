package com.rsalanga.knowledgebase.compose.mvvm.data.profile

import com.rsalanga.knowledgebase.compose.mvvm.data.common.safeCall
import com.rsalanga.knowledgebase.compose.mvvm.data.profile.mapper.toDomain
import com.rsalanga.knowledgebase.compose.mvvm.data.profile.remote.ProfileRemoteDataSource
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.map
import com.rsalanga.knowledgebase.compose.mvvm.domain.profile.model.Profile
import com.rsalanga.knowledgebase.compose.mvvm.domain.profile.repository.ProfileRepository

/**
 * MVVM-R3: a remote-only repository (nothing cached). Still the same contract: call the source
 * inside [safeCall] (MVVM-R4), map DTO → domain (MVVM-A5), return domain types only (MVVM-A4).
 */
class ProfileRepositoryImpl(private val remote: ProfileRemoteDataSource) : ProfileRepository {
    override suspend fun loadProfile(): AppResult<Profile, DataError> =
        safeCall { remote.fetchProfile() }.map { it.toDomain() }
}
