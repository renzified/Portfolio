package com.rsalanga.roadmap.navigation

import androidx.annotation.DrawableRes
import androidx.navigation3.runtime.NavKey
import com.rsalanga.roadmap.R

internal data class TopLevelDestination(val label: String, @param:DrawableRes val icon: Int)

/** Bottom nav tabs, in display order. The first entry is the start key. */
internal val TopLevelDestinations: Map<NavKey, TopLevelDestination> = linkedMapOf(
    CalendarKey to TopLevelDestination(label = "Calendar", icon = R.drawable.ic_calendar),
    PlansKey to TopLevelDestination(label = "Plans", icon = R.drawable.ic_plans),
    CoachKey to TopLevelDestination(label = "Coach", icon = R.drawable.ic_coach),
    SettingsKey to TopLevelDestination(label = "Settings", icon = R.drawable.ic_settings_tune)
)
