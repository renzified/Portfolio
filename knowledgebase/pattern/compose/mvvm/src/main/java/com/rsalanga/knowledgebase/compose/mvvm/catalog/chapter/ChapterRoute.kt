package com.rsalanga.knowledgebase.compose.mvvm.catalog.chapter

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import com.rsalanga.knowledgebase.compose.mvvm.catalog.RuleCatalog

@Composable
fun ChapterRoute(number: Int, onOpenDemo: (NavKey) -> Unit, onBack: () -> Unit) {
    ChapterScreen(
        chapter = RuleCatalog.firstOrNull { it.number == number },
        onDemoClick = onOpenDemo,
        onBack = onBack
    )
}
