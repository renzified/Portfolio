package com.rsalanga.roadmap.feature.coach.conversation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.rsalanga.roadmap.feature.coach.conversation.components.ConversationTopAppBar

@Composable
fun ConversationScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = { ConversationTopAppBar(onBack = onBack) },
        contentWindowInsets = WindowInsets()
    ) { _ ->
    }
}
