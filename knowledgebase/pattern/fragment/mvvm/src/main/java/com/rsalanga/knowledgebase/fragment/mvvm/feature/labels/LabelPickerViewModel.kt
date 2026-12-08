package com.rsalanga.knowledgebase.fragment.mvvm.feature.labels

import androidx.compose.runtime.getValue
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.repository.LabelRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * FMVVM-N1 / N2: [selectedLabelId] is a small parameter from `LabelPickerKey`. Like every key
 * value, it reaches the screen through the VM (decoded in the Koin definition), never by the
 * Fragment reading its arguments.
 */
class LabelPickerViewModel(private val selectedLabelId: Long?, labelRepository: LabelRepository) :
    ViewModel() {
    val uiState: StateFlow<LabelPickerUiState> = labelRepository.observeLabels()
        .map { LabelPickerUiState(it, selectedLabelId) }
        .stateIn(
            viewModelScope,
            WhileUiSubscribed,
            LabelPickerUiState(selectedLabelId = selectedLabelId)
        )
}
