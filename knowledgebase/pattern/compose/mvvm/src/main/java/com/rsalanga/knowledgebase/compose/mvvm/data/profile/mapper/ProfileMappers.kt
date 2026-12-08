package com.rsalanga.knowledgebase.compose.mvvm.data.profile.mapper

import com.rsalanga.knowledgebase.compose.mvvm.data.profile.remote.ProfileDto
import com.rsalanga.knowledgebase.compose.mvvm.domain.profile.model.Profile

/** MVVM-R7: DTO → domain. Combines the name parts; a missing last name is not an error. */
fun ProfileDto.toDomain(): Profile = Profile(
    name = listOfNotNull(firstName, lastName).joinToString(" ").trim(),
    email = emailAddress
)
