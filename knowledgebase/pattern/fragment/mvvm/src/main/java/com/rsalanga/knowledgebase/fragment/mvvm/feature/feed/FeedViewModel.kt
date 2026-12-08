package com.rsalanga.knowledgebase.fragment.mvvm.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.rsalanga.knowledgebase.fragment.mvvm.domain.feed.FeedRepository
import com.rsalanga.knowledgebase.fragment.mvvm.domain.feed.Post
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * FMVVM-P6 (explicit exception to C1): PagingData is a stream, not a value, so it can't sit in a
 * UiState data class. It is a separate flow, `cachedIn(viewModelScope)` so it survives rotation
 * with a single upstream. This screen needs no other state, so there is no `uiState`.
 */
class FeedViewModel(repository: FeedRepository) : ViewModel() {
    // FMVVM-U6: the screen shows Post's fields as they are, so it gets Post (no 1:1 PostUi copy).
    val posts: Flow<PagingData<Post>> = repository.pagedPosts()
        .cachedIn(viewModelScope)
}
