package com.rsalanga.roadmap.navigation

import androidx.navigation3.runtime.NavKey

/** The only code that changes the back stacks (MVVM-E5); Routes get navigation as lambdas. */
internal class Navigator(private val state: NavigationState) {

    fun navigate(key: NavKey) {
        if (key in state.backStacks.keys) {
            state.topLevelKey = key
        } else {
            state.backStacks.getValue(state.topLevelKey).add(key)
        }
    }

    fun goBack() {
        val currentStack = state.backStacks.getValue(state.topLevelKey)

        // At the root of a non-start tab, back returns to the start tab.
        if (currentStack.last() == state.topLevelKey) {
            state.topLevelKey = state.startKey
        } else {
            currentStack.removeLastOrNull()
        }
    }
}
