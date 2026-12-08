package com.rsalanga.roadmap.feature.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.rsalanga.roadmap.core.designsystem.theme.RoadmapTheme

@Preview
@Composable
private fun CalendarScreenPreview() {
    RoadmapTheme {
        CalendarScreen(title = "October", yearAndWeek = "2026 · Week 44", onLearnASkillClick = {})
    }
}
