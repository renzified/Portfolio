package com.rsalanga.knowledgebase.compose.mvvm.data.profile

import com.rsalanga.knowledgebase.compose.mvvm.data.common.safeCall
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.map
import com.rsalanga.knowledgebase.compose.mvvm.domain.profile.Profile
import com.rsalanga.knowledgebase.compose.mvvm.domain.profile.ProfileRepository

/**
 * MVVM-R3: a remote-only repository (nothing cached). Still the same contract: call the source
 * inside [safeCall] (MVVM-R4), map DTO → domain (MVVM-A5), return domain types only (MVVM-A4).
 */
class ProfileRepositoryImpl(private val remote: ProfileRemoteDataSource) : ProfileRepository {
    override suspend fun loadProfile(): AppResult<Profile, DataError> =
        safeCall { remote.fetchProfile() }.map { it.toDomain() }
}

/** MVVM-R7: DTO → domain. Combines the name parts; a missing last name is not an error. */
fun ProfileDto.toDomain(): Profile = Profile(
    name = listOfNotNull(firstName, lastName).joinToString(" ").trim(),
    email = emailAddress
)
