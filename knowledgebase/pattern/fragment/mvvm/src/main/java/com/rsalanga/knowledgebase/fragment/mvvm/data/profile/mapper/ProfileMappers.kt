package com.rsalanga.knowledgebase.fragment.mvvm.data.profile.mapper

import com.rsalanga.knowledgebase.fragment.mvvm.data.profile.remote.ProfileDto
import com.rsalanga.knowledgebase.fragment.mvvm.domain.profile.model.Profile

/** FMVVM-R7: DTO → domain. Combines the name parts; a missing last name is not an error. */
fun ProfileDto.toDomain(): Profile = Profile(
    name = listOfNotNull(firstName, lastName).joinToString(" ").trim(),
    email = emailAddress
)
