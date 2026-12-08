package com.rsalanga.roadmap.feature.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * MVVM-L2: the stateful entry of the calendar. There is no ViewModel yet, so the header shows
 * placeholder values; when the calendar reads plans, `CalendarViewModel` is obtained here and
 * its `CalendarUiState` replaces them.
 */
@Composable
fun CalendarRoute(onLearnASkill: () -> Unit, modifier: Modifier = Modifier) {
    CalendarScreen(
        title = "October",
        yearAndWeek = "2026 · Week 44",
        onLearnASkillClick = onLearnASkill,
        modifier = modifier
    )
}
