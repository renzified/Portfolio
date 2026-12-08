package com.rsalanga.knowledgebase.fragment.mvvm.data.profile.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * FMVVM-R6: the server's shape. The domain `Profile` has one `name`; the API sends two parts
 * and a differently named email field. The difference is absorbed in [toDomain], once.
 */
@Serializable
data class ProfileDto(
    @SerialName("first_name") val firstName: String,
    @SerialName("last_name") val lastName: String? = null,
    @SerialName("email_address") val emailAddress: String
)
