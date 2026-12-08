package com.rsalanga.roadmap.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.rsalanga.roadmap.feature.calendar.CalendarRoute
import com.rsalanga.roadmap.feature.coach.conversation.ConversationRoute
import com.rsalanga.roadmap.feature.coach.overview.CoachRoute
import com.rsalanga.roadmap.feature.plans.PlansRoute
import com.rsalanga.roadmap.feature.settings.SettingsRoute

/**
 * Maps every key to its Route. Navigation runs here, through [navigator] (MVVM-E5); Routes only
 * receive lambdas. MVVM-L9: the VM decorator is installed per back stack in
 * [NavigationState.toDecoratedEntries].
 */
@Composable
internal fun AppNavDisplay(
    navigationState: NavigationState,
    navigator: Navigator,
    modifier: Modifier = Modifier
) {
    val entryProvider = entryProvider {
        entry<CalendarKey> {
            CalendarRoute(
                onLearnASkill = dropUnlessResumed { navigator.navigate(ConversationKey) }
            )
        }
        entry<PlansKey> { PlansRoute() }
        entry<CoachKey> { CoachRoute() }
        entry<SettingsKey> { SettingsRoute() }
        entry<ConversationKey> { ConversationRoute(onBack = navigator::goBack) }
    }

    NavDisplay(
        entries = navigationState.toDecoratedEntries(entryProvider),
        onBack = navigator::goBack,
        modifier = modifier
    )
}
