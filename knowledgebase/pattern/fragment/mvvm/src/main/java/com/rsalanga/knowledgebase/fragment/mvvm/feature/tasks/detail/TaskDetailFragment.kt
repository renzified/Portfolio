package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.fragment.app.Fragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.EditTaskKey
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.navigateUp
import org.koin.androidx.viewmodel.ext.android.viewModel

class TaskDetailFragment : Fragment() {

    // FMVVM-N2 / P5: the Koin definition decodes TaskDetailKey from this Fragment's
    // SavedStateHandle and passes the id to the VM constructor. The Fragment and the Screen
    // never touch the key.
    private val viewModel: TaskDetailViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        TaskDetailScreen(
            state = state,
            onToggleDone = viewModel::toggleDone,
            onEditClick = { findNavController().navigate(EditTaskKey(viewModel.taskId)) },
            onBack = { navigateUp() }
        )
    }
}
