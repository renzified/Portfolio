package com.rsalanga.knowledgebase.fragment.mvvm.feature.labels

import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.model.Label

/** FMVVM-M6: the domain [Label] already has the right shape, so it is used directly. */
data class LabelPickerUiState(
    val labels: List<Label> = emptyList(),
    val selectedLabelId: Long? = null
)
