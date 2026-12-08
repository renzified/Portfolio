package com.rsalanga.knowledgebase.compose.mvvm.feature.labels

import com.rsalanga.knowledgebase.compose.mvvm.domain.label.model.Label

/** MVVM-M6: the domain [Label] already has the right shape, so it is used directly. */
data class LabelPickerUiState(val labels: List<Label> = emptyList())
