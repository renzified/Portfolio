package com.rsalanga.knowledgebase.fragment.mvvm.domain.report.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.report.model.ReportRow

interface ReportRepository {
    suspend fun rows(): List<ReportRow>
}
