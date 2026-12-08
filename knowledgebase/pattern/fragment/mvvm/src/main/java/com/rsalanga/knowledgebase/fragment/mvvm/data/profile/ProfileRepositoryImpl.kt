package com.rsalanga.knowledgebase.fragment.mvvm.data.profile

import com.rsalanga.knowledgebase.fragment.mvvm.data.common.safeCall
import com.rsalanga.knowledgebase.fragment.mvvm.data.profile.mapper.toDomain
import com.rsalanga.knowledgebase.fragment.mvvm.data.profile.remote.ProfileRemoteDataSource
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.map
import com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.model.Profile
import com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.repository.ProfileRepository

/**
 * FMVVM-R3: a remote-only repository (nothing cached). Still the same contract: call the source
 * inside [safeCall] (FMVVM-R4), map DTO → domain (FMVVM-A5), return domain types only (FMVVM-A4).
 */
class ProfileRepositoryImpl(private val remote: ProfileRemoteDataSource) : ProfileRepository {
    override suspend fun loadProfile(): AppResult<Profile, DataError> =
        safeCall { remote.fetchProfile() }.map { it.toDomain() }
}
