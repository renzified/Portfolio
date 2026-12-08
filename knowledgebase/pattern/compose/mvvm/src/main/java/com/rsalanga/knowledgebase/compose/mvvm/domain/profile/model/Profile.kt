package com.rsalanga.knowledgebase.compose.mvvm.domain.profile.model

/**
 * MVVM-A3: the domain shape. The server sends `first_name` / `last_name` / `email_address`
 * (`ProfileDto`); the app only ever needs a display name and an email.
 */
data class Profile(val name: String, val email: String)
