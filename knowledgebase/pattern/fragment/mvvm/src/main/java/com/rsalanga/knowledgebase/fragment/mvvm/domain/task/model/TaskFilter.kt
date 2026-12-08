package com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model

enum class TaskFilter {
    All,
    Active,
    Done;

    /** FMVVM-D2: behaviour that only reads the model lives on the model. */
    fun matches(task: Task): Boolean = when (this) {
        All -> true
        Active -> !task.done
        Done -> task.done
    }
}
