package com.rsalanga.knowledgebase.fragment.mvvm.feature.game.snapshot

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.fragment.app.Fragment
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.navigateUp
import org.koin.androidx.viewmodel.ext.android.viewModel

class LiveGameFragment : Fragment() {
    private val viewModel: LiveGameViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen { Content() }

    @Composable
    private fun Content() {
        LiveGameScreen(
            state = viewModel.uiState, // NO read here — just a reference, so this never recomposes
            onStartClick = viewModel::start,
            onPauseClick = viewModel::pause,
            onBack = { navigateUp() }
        )
    }
}
