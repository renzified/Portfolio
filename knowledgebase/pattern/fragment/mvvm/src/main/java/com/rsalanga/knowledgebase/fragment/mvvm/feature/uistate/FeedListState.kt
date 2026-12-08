package com.rsalanga.knowledgebase.fragment.mvvm.feature.uistate

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val SCROLL_TO_TOP_THRESHOLD = 2

/**
 * FMVVM-S3: UI logic that grew past a couple of lines, packaged as a plain state holder.
 * It may hold UI objects ([LazyListState], a composition [CoroutineScope]) — exactly what a
 * ViewModel can't (FMVVM-L4).
 */
@Stable
class FeedListState(val listState: LazyListState, private val scope: CoroutineScope) {
    val showScrollToTop: Boolean by derivedStateOf {
        listState.firstVisibleItemIndex > SCROLL_TO_TOP_THRESHOLD
    }

    fun scrollToTop() {
        scope.launch { listState.animateScrollToItem(0) }
    }
}

@Composable
fun rememberFeedListState(
    listState: LazyListState = rememberLazyListState(),
    scope: CoroutineScope = rememberCoroutineScope()
): FeedListState = remember(listState, scope) { FeedListState(listState, scope) }
