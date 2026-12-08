package com.rsalanga.knowledgebase.compose.mvvm.catalog.home

import androidx.compose.runtime.Composable
import com.rsalanga.knowledgebase.compose.mvvm.catalog.RuleCatalog

// The catalog is static data: there is no business logic, so no ViewModel (MVVM-S2 / E1).

@Composable
fun CatalogRoute(onOpenChapter: (Int) -> Unit) {
    CatalogScreen(chapters = RuleCatalog, onChapterClick = onOpenChapter)
}
