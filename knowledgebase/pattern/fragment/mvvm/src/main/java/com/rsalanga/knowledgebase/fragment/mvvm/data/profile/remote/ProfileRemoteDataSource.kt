package com.rsalanga.knowledgebase.fragment.mvvm.data.profile.remote

/** FMVVM-R2: speaks [ProfileDto]; throws on failure. */
interface ProfileRemoteDataSource {
    suspend fun fetchProfile(): ProfileDto
}
