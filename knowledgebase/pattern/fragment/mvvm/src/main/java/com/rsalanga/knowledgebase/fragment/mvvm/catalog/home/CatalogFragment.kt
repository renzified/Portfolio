package com.rsalanga.knowledgebase.fragment.mvvm.catalog.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.navigation.fragment.findNavController
import com.rsalanga.knowledgebase.fragment.mvvm.catalog.RuleCatalog
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.ChapterKey

// The catalog is static data and takes no key: no business logic, so no ViewModel
// (FMVVM-S2 / E1). A Fragment without a ViewModel is still split into Fragment + stateless
// Screen (FMVVM-L2).

class CatalogFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen {
        CatalogScreen(
            chapters = RuleCatalog,
            onChapterClick = { number -> findNavController().navigate(ChapterKey(number)) }
        )
    }
}
