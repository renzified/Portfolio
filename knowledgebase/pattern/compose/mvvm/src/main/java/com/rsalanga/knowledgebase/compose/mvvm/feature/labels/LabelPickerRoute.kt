package com.rsalanga.knowledgebase.compose.mvvm.feature.labels

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

/**
 * MVVM-N4, step 1: the result screen exposes a lambda and doesn't know who opened it. The entry
 * block implements [onLabelPicked] with `sendResult` + pop.
 *
 * MVVM-N1: [selectedLabelId] arrives in the key as a small parameter.
 */
@Composable
fun LabelPickerRoute(
    selectedLabelId: Long?,
    onLabelPicked: (Long) -> Unit,
    onBack: () -> Unit,
    viewModel: LabelPickerViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LabelPickerScreen(
        labels = state.labels,
        selectedLabelId = selectedLabelId,
        onLabelClick = onLabelPicked,
        onBack = onBack
    )
}
