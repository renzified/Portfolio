package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.rename

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * FMVVM-V7: a DialogFragment destination. Same split as every destination (FMVVM-L2): the
 * DialogFragment owns the VM and the navigation, the Screen is stateless. The Navigation
 * component pops this entry when the dialog is dismissed (back, outside touch, or
 * `popBackStack()`), which clears the VM.
 */
class RenameTaskDialogFragment : DialogFragment() {

    private val viewModel: RenameTaskViewModel by viewModel() // taskId from RenameTaskKey (P5)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        LaunchedEffect(state.dismissed) {
            if (state.dismissed) {
                viewModel.dismissHandled()
                findNavController().popBackStack()
            }
        }
        RenameTaskScreen(
            state = state,
            name = viewModel.name,
            onSaveClick = viewModel::save,
            onCancelClick = { findNavController().popBackStack() }
        )
    }
}
