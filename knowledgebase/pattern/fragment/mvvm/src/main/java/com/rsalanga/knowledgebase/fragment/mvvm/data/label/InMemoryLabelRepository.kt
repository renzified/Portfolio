package com.rsalanga.knowledgebase.fragment.mvvm.data.label

import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.model.Label
import com.rsalanga.knowledgebase.fragment.mvvm.domain.label.repository.LabelRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * FMVVM-A6: the source is in-process (a fixed list), so there is no external schema to isolate
 * and the repository holds domain models directly. The day labels come from an API, a
 * `LabelDto` and a mapper are added here; nothing outside `data/` changes.
 */
class InMemoryLabelRepository : LabelRepository {
    private val labels = MutableStateFlow(
        listOf(Label(1, "Home"), Label(2, "Work"), Label(3, "Errands"))
    )

    override fun observeLabels(): Flow<List<Label>> = labels.asStateFlow()
}
