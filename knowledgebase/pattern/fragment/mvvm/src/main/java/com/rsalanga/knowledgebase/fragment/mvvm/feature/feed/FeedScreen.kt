package com.rsalanga.knowledgebase.fragment.mvvm.feature.feed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.DemoScaffold
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.ErrorState
import com.rsalanga.knowledgebase.fragment.mvvm.core.designsystem.component.RuleNote
import com.rsalanga.knowledgebase.fragment.mvvm.domain.feed.model.Post
import kotlinx.coroutines.flow.Flow

@Composable
fun FeedScreen(posts: LazyPagingItems<Post>, onBack: () -> Unit, modifier: Modifier = Modifier) {
    DemoScaffold(title = "Paged feed", onBack = onBack, modifier = modifier) { padding ->
        // Loading / error of the list itself come from loadState, not from a UiState.
        when (posts.loadState.refresh) {
            is LoadState.Loading -> Box(Modifier.padding(padding).fillMaxSize()) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }

            is LoadState.Error -> ErrorState(
                message = UiText.Res(R.string.error_generic),
                onRetryClick = posts::retry,
                modifier = Modifier.padding(padding)
            )

            is LoadState.NotLoading -> LazyColumn(Modifier.padding(padding)) {
                item { RuleNote("P6: Flow<PagingData> + cachedIn(viewModelScope).") }
                items(
                    count = posts.itemCount,
                    key = posts.itemKey { it.id },
                    contentType = posts.itemContentType { "post" }
                ) { index ->
                    posts[index]?.let { post -> Text(post.title, Modifier.padding(16.dp)) }
                }
                if (posts.loadState.append is LoadState.Loading) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(16.dp)) {
                            CircularProgressIndicator(Modifier.align(Alignment.Center))
                        }
                    }
                }
            }
        }
    }
}
