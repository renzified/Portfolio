package com.rsalanga.roadmap.feature.coach.conversation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** MVVM-L2 / E5: the stateful entry; navigation arrives as a lambda. */
@Composable
fun ConversationRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    ConversationScreen(onBack = onBack, modifier = modifier)
}
