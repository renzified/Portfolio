package com.rsalanga.knowledgebase.compose.mvvm.data.feed

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import com.rsalanga.knowledgebase.compose.mvvm.data.feed.remote.PostPagingSource
import com.rsalanga.knowledgebase.compose.mvvm.domain.feed.model.Post
import com.rsalanga.knowledgebase.compose.mvvm.domain.feed.repository.FeedRepository
import kotlinx.coroutines.flow.Flow

private const val PAGE_SIZE = 20

/** MVVM-R2: the `PagingSource` is a data source; it stays in data. Only `PagingData` leaves. */
class InMemoryFeedRepository : FeedRepository {
    override fun pagedPosts(): Flow<PagingData<Post>> =
        Pager(PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)) {
            PostPagingSource()
        }.flow
}
