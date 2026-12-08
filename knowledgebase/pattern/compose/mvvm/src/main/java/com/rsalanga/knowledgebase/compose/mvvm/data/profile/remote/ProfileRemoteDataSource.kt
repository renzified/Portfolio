package com.rsalanga.knowledgebase.compose.mvvm.data.profile.remote

/** MVVM-R2: speaks [ProfileDto]; throws on failure. */
interface ProfileRemoteDataSource {
    suspend fun fetchProfile(): ProfileDto
}
