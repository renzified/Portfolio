package com.rsalanga.knowledgebase.fragment.mvvm.data.profile

import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.delay

private const val NETWORK_DELAY_MS = 700L

/** FMVVM-R2: speaks [ProfileDto]; throws on failure. */
interface ProfileRemoteDataSource {
    suspend fun fetchProfile(): ProfileDto
}

/** The first load fails on purpose, so the Retry path of FMVVM-P3 can be tried (do not fix). */
class InMemoryProfileRemoteDataSource : ProfileRemoteDataSource {
    private val calls = AtomicInteger()

    override suspend fun fetchProfile(): ProfileDto {
        delay(NETWORK_DELAY_MS)
        if (calls.incrementAndGet() == 1) throw IOException("Simulated first-load failure")
        return ProfileDto(firstName = "Demo", lastName = "User", emailAddress = "demo@example.com")
    }
}
