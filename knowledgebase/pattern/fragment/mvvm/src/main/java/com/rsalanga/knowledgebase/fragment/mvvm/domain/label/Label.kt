package com.rsalanga.knowledgebase.fragment.mvvm.domain.label

import kotlinx.coroutines.flow.Flow

data class Label(val id: Long, val name: String)

interface LabelRepository {
    fun observeLabels(): Flow<List<Label>>
}
