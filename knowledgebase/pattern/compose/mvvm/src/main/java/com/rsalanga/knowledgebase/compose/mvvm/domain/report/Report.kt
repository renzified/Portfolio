package com.rsalanga.knowledgebase.compose.mvvm.domain.report

data class ReportRow(val month: String, val revenueCents: Long)

interface ReportRepository {
    suspend fun rows(): List<ReportRow>
}
