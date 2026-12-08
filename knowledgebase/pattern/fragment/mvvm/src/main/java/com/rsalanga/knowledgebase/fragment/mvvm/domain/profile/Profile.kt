package com.rsalanga.knowledgebase.fragment.mvvm.domain.profile

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.AppResult
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError

/**
 * FMVVM-A3: the domain shape. The server sends `first_name` / `last_name` / `email_address`
 * (`ProfileDto`); the app only ever needs a display name and an email.
 */
data class Profile(val name: String, val email: String)

interface ProfileRepository {
    suspend fun loadProfile(): AppResult<Profile, DataError>
}
