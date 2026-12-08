package com.rsalanga.knowledgebase.compose.mvvm.catalog.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rsalanga.knowledgebase.compose.mvvm.catalog.Chapter
import com.rsalanga.knowledgebase.compose.mvvm.core.designsystem.component.DemoScaffold

@Composable
fun CatalogScreen(
    chapters: List<Chapter>,
    onChapterClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    DemoScaffold(title = "MVVM house rules", onBack = null, modifier = modifier) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            items(items = chapters, key = { it.number }) { chapter ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onChapterClick(chapter.number) }
                        .padding(16.dp)
                ) {
                    Text("Chapter ${chapter.number}", style = MaterialTheme.typography.labelMedium)
                    Text(chapter.title, style = MaterialTheme.typography.titleMedium)
                }
                HorizontalDivider()
            }
        }
    }
}
