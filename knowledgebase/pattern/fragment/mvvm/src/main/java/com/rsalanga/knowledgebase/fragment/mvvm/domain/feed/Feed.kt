package com.rsalanga.knowledgebase.fragment.mvvm.domain.feed

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

data class Post(val id: Long, val title: String)

/**
 * FMVVM-D1: the one listed exception to "no androidx in domain": `PagingData` comes from
 * `paging-common`, which has no Android dependencies, and paging cannot be expressed without it.
 */
interface FeedRepository {
    fun pagedPosts(): Flow<PagingData<Post>>
}
