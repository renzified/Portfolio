package com.rsalanga.knowledgebase.fragment.mvvm.testing

import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.model.Label
import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.repository.LabelRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeLabelRepository(labels: List<Label> = listOf(Label(1, "Home"), Label(2, "Work"))) :
    LabelRepository {
    private val labels = MutableStateFlow(labels)
    override fun observeLabels(): Flow<List<Label>> = labels
}
