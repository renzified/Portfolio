package com.rsalanga.knowledgebase.fragment.mvvm.catalog.chapter

import com.rsalanga.knowledgebase.fragment.mvvm.catalog.Chapter

/** `chapter == null` means the key named a chapter that doesn't exist. */
data class ChapterUiState(val chapter: Chapter?)
