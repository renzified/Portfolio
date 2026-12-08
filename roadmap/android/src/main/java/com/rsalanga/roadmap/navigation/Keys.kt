package com.rsalanga.roadmap.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// MVVM-N1 / L8: one `XKey` per destination. Keys hold IDs and small parameters only; the
// destination loads everything else by ID. `XRoute` is the composable the key opens.

@Serializable
data object CalendarKey : NavKey

@Serializable
data object PlansKey : NavKey

@Serializable
data object CoachKey : NavKey

@Serializable
data object SettingsKey : NavKey

@Serializable
data object ConversationKey : NavKey
