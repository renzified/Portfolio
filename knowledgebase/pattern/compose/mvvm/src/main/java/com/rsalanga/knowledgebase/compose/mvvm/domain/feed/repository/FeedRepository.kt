package com.rsalanga.knowledgebase.compose.mvvm.domain.feed.repository

import androidx.paging.PagingData
import com.rsalanga.knowledgebase.compose.mvvm.domain.feed.model.Post
import kotlinx.coroutines.flow.Flow

/**
 * MVVM-D1: the one listed exception to "no androidx in domain": `PagingData` comes from
 * `paging-common`, which has no Android dependencies, and paging cannot be expressed without it.
 */
interface FeedRepository {
    fun pagedPosts(): Flow<PagingData<Post>>
}
