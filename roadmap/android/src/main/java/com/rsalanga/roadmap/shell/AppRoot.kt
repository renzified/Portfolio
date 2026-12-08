package com.rsalanga.roadmap.shell

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.rsalanga.roadmap.navigation.AppNavDisplay
import com.rsalanga.roadmap.navigation.CalendarKey
import com.rsalanga.roadmap.navigation.Navigator
import com.rsalanga.roadmap.navigation.TopLevelDestinations
import com.rsalanga.roadmap.navigation.rememberNavigationState

/** The app shell: owns the back stacks (MVVM-N7) and shows the bottom bar around them. */
@Composable
internal fun AppRoot() {
    val navigationState = rememberNavigationState(
        startKey = CalendarKey,
        topLevelKeys = TopLevelDestinations.keys
    )
    val navigator = remember(navigationState) { Navigator(navigationState) }

    Scaffold(
        // Tab screens handle their own top insets; only the bottom bar is padded out here.
        contentWindowInsets = WindowInsets(),
        bottomBar = {
            NavigationBar {
                TopLevelDestinations.forEach { (key, destination) ->
                    NavigationBarItem(
                        selected = key == navigationState.topLevelKey,
                        onClick = { navigator.navigate(key) },
                        icon = {
                            Icon(
                                painter = painterResource(destination.icon),
                                contentDescription = null
                            )
                        },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        AppNavDisplay(
            navigationState = navigationState,
            navigator = navigator,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}
