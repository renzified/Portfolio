package com.rsalanga.knowledgebase.compose.mvvm.feature.feed

import androidx.compose.runtime.Composable
import androidx.paging.compose.collectAsLazyPagingItems
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FeedRoute(onBack: () -> Unit, viewModel: FeedViewModel = koinViewModel()) {
    val posts = viewModel.posts.collectAsLazyPagingItems()
    FeedScreen(posts = posts, onBack = onBack)
}
