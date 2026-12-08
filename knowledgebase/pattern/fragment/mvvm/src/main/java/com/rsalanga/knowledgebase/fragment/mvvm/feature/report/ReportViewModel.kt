package com.rsalanga.knowledgebase.fragment.mvvm.feature.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rsalanga.knowledgebase.fragment.mvvm.R
import com.rsalanga.knowledgebase.fragment.mvvm.core.AppDispatchers
import com.rsalanga.knowledgebase.fragment.mvvm.core.UiText
import com.rsalanga.knowledgebase.fragment.mvvm.core.suspendRunCatching
import com.rsalanga.knowledgebase.fragment.mvvm.domain.report.model.ReportRow
import com.rsalanga.knowledgebase.fragment.mvvm.domain.report.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * FMVVM-P8: CPU work runs on an injected dispatcher; the VM never names `Dispatchers.Default`.
 * Tests pass a TestDispatcher through [AppDispatchers].
 * FMVVM-P7: the launch handles its own failure (suspendRunCatching keeps cancellation intact) and
 * writes it into state.
 */
class ReportViewModel(
    private val repository: ReportRepository,
    private val dispatchers: AppDispatchers
) : ViewModel() {
    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun export() {
        _uiState.update { it.copy(isExporting = true) }
        viewModelScope.launch {
            val result = suspendRunCatching {
                val rows = repository.rows() // main-safe repository: no withContext needed
                withContext(dispatchers.default) { buildCsv(rows) }
            }
            _uiState.update { current ->
                result.fold(
                    onSuccess = { csv -> current.copy(isExporting = false, csv = csv) },
                    onFailure = { _ ->
                        current.copy(
                            isExporting = false,
                            userMessage = UiText.Res(R.string.export_failed)
                        )
                    }
                )
            }
        }
    }

    fun messageShown() = _uiState.update { it.copy(userMessage = null) }
}

private fun buildCsv(rows: List<ReportRow>): String = buildString {
    appendLine("month,revenue_cents")
    rows.forEach { row -> appendLine("${row.month},${row.revenueCents}") }
}.trimEnd()
