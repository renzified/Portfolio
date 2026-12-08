package com.rsalanga.roadmap.feature.calendar.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.rsalanga.roadmap.core.designsystem.theme.RoadmapTheme

@Composable
internal fun CalendarWeekStrip(modifier: Modifier = Modifier) {
    Row(modifier = modifier) {
        Column {
            Text(text = "Mon")
            Text(text = "26")
        }
    }
}

@Preview
@Composable
private fun PreviewCalendarWeekStrip() {
    RoadmapTheme {
        CalendarWeekStrip()
    }
}
