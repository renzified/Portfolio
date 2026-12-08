package com.rsalanga.knowledgebase.fragment.mvvm.domain.report

data class ReportRow(val month: String, val revenueCents: Long)

interface ReportRepository {
    suspend fun rows(): List<ReportRow>
}
