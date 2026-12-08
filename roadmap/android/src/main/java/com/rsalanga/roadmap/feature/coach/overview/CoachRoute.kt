package com.rsalanga.roadmap.feature.coach.overview

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** MVVM-L2: the stateful entry. The ViewModel is obtained here once the screen has state. */
@Composable
fun CoachRoute(modifier: Modifier = Modifier) {
    CoachScreen(modifier = modifier)
}
