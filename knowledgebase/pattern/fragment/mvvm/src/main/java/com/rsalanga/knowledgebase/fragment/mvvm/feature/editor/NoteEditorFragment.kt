package com.rsalanga.knowledgebase.fragment.mvvm.feature.editor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.navigateUp
import org.koin.androidx.viewmodel.ext.android.viewModel

class NoteEditorFragment : Fragment() {
    private val viewModel: NoteEditorViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen { Content() }

    @Composable
    private fun Content() {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        val actions = remember(viewModel) {
            NoteEditorActions(
                onBold = viewModel::toggleBold,
                onItalic = viewModel::toggleItalic,
                onUnderline = viewModel::toggleUnderline,
                onUndo = viewModel::undo,
                onRedo = viewModel::redo,
                onClear = viewModel::clear,
                onSave = viewModel::save
            )
        }
        LaunchedEffect(state.closed) {
            if (state.closed) {
                viewModel.closeHandled()
                navigateUp()
            }
        }
        NoteEditorScreen(
            state = state,
            body = viewModel.body,
            actions = actions,
            onBack = { navigateUp() }
        )
    }
}
