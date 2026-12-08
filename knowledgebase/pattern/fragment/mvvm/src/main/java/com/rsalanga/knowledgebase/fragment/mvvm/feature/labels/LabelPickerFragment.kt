package com.rsalanga.knowledgebase.fragment.mvvm.feature.labels

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.fragment.findNavController
import com.rsalanga.knowledgebase.fragment.mvvm.core.ui.composeScreen
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.LABEL_PICKED_ID
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.LABEL_PICKED_RESULT
import com.rsalanga.knowledgebase.fragment.mvvm.navigation.navigateUp
import org.koin.androidx.viewmodel.ext.android.viewModel

/**
 * FMVVM-N4, steps 1–2: the result screen doesn't know who opened it. It sets a Fragment result
 * under an explicit request key (declared next to its nav key), then pops itself. Payload: an
 * id (FMVVM-N1).
 */
class LabelPickerFragment : Fragment() {

    private val viewModel: LabelPickerViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = composeScreen {
        val state by viewModel.uiState.collectAsStateWithLifecycle()
        LabelPickerScreen(
            labels = state.labels,
            selectedLabelId = state.selectedLabelId,
            onLabelClick = ::pick,
            onBack = { navigateUp() }
        )
    }

    private fun pick(labelId: Long) {
        setFragmentResult(LABEL_PICKED_RESULT, bundleOf(LABEL_PICKED_ID to labelId))
        findNavController().popBackStack()
    }
}
