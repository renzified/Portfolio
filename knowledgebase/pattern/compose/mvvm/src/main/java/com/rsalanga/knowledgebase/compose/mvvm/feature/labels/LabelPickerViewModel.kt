package com.rsalanga.knowledgebase.compose.mvvm.feature.labels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.compose.mvvm.core.WhileUiSubscribed
import com.rsalanga.knowledgebase.compose.mvvm.domain.label.repository.LabelRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class LabelPickerViewModel(labelRepository: LabelRepository) : ViewModel() {
    val uiState: StateFlow<LabelPickerUiState> = labelRepository.observeLabels()
        .map { LabelPickerUiState(it) }
        .stateIn(viewModelScope, WhileUiSubscribed, LabelPickerUiState())
}
