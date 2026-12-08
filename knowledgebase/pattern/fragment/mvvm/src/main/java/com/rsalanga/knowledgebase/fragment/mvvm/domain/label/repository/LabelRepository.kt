package com.rsalanga.knowledgebase.fragment.mvvm.domain.label.repository

import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.model.Label
import kotlinx.coroutines.flow.Flow

interface LabelRepository {
    fun observeLabels(): Flow<List<Label>>
}
