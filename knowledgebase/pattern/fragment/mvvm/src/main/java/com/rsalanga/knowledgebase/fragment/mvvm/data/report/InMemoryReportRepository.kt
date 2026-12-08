package com.rsalanga.knowledgebase.fragment.mvvm.data.report

import com.rsalanga.knowledgebase.fragment.mvvm.domain.report.model.ReportRow
import com.rsalanga.knowledgebase.fragment.mvvm.domain.report.repository.ReportRepository
import kotlinx.coroutines.delay

private const val NETWORK_DELAY_MS = 700L

private const val REVENUE_STEP = 125_000L

// ---- Report (FMVVM-P8) ---------------------------------------------------------------------

class InMemoryReportRepository : ReportRepository {
    private val months = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    override suspend fun rows(): List<ReportRow> {
        delay(NETWORK_DELAY_MS)
        return months.mapIndexed { index, month -> ReportRow(month, (index + 1) * REVENUE_STEP) }
    }
}
