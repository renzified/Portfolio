package com.rsalanga.knowledgebase.fragment.mvvm.feature.report

import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText

private const val PREVIEW_LINES = 5

data class ReportUiState(
    val isExporting: Boolean = false,
    val csv: String? = null,
    val userMessage: UiText? = null
) {
    // FMVVM-M2: derived from csv, not stored.
    val rowCount: Int get() = csv?.lines()?.drop(1)?.size ?: 0
    val preview: String get() = csv?.lines()?.take(PREVIEW_LINES)?.joinToString("\n").orEmpty()
}
