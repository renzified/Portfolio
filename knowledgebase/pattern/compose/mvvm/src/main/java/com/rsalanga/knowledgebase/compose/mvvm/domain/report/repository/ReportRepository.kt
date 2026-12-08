package com.rsalanga.knowledgebase.compose.mvvm.domain.report.repository

import com.rsalanga.knowledgebase.compose.mvvm.domain.report.model.ReportRow

interface ReportRepository {
    suspend fun rows(): List<ReportRow>
}
