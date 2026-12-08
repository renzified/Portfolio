package com.rsalanga.roadmap.feature.coach.conversation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.rsalanga.roadmap.core.designsystem.theme.RoadmapTheme

@Preview
@Composable
private fun ConversationScreenPreview() {
    RoadmapTheme {
        ConversationScreen(onBack = {})
    }
}
