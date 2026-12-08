package com.rsalanga.knowledgebase.fragment.mvvm.catalog.chapter

import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import com.rsalanga.knowledgebase.fragment.mvvm.catalog.RuleCatalog
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.ChapterKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * FMVVM-N2: the chapter is static data, but the Fragment still doesn't read its own arguments.
 * Every key value reaches the screen through the destination's VM, which gets it in its
 * constructor from the Koin definition (`SavedStateHandle.toRoute<ChapterKey>()`).
 */
class ChapterViewModel(number: Int) : ViewModel() {
    val uiState: StateFlow<ChapterUiState> =
        MutableStateFlow(ChapterUiState(RuleCatalog.firstOrNull { it.number == number }))
            .asStateFlow()
}
