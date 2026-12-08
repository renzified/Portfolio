package com.rsalanga.roadmap.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.serialization.NavKeySerializer
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer

/**
 * Navigation state that survives config changes and process death: the selected tab plus one
 * back stack per tab.
 */
@Composable
internal fun rememberNavigationState(startKey: NavKey, topLevelKeys: Set<NavKey>): NavigationState {
    val topLevelKey = rememberSerializable(
        startKey,
        topLevelKeys,
        serializer = MutableStateSerializer(NavKeySerializer())
    ) {
        mutableStateOf(startKey)
    }

    val backStacks = topLevelKeys.associateWith { key -> rememberNavBackStack(key) }

    return remember(startKey, topLevelKeys) {
        NavigationState(
            startKey = startKey,
            topLevelKey = topLevelKey,
            backStacks = backStacks
        )
    }
}

/** Holds navigation state; mutated through [Navigator]. */
internal class NavigationState(
    val startKey: NavKey,
    topLevelKey: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>
) {
    var topLevelKey: NavKey by topLevelKey

    // "Exit through home": the start stack is always first, followed by at most one other tab.
    private val stacksInUse: List<NavKey>
        get() = if (topLevelKey == startKey) {
            listOf(startKey)
        } else {
            listOf(startKey, topLevelKey)
        }

    /**
     * Each stack gets its own decorators, so a tab's entries keep their saved state and their
     * ViewModels while another tab is shown.
     */
    @Composable
    fun toDecoratedEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): List<NavEntry<NavKey>> {
        val decoratedEntries = backStacks.mapValues { (_, stack) ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator() // MVVM-L9: one VM store per entry
                ),
                entryProvider = entryProvider
            )
        }

        return stacksInUse.flatMap { decoratedEntries[it].orEmpty() }
    }
}
