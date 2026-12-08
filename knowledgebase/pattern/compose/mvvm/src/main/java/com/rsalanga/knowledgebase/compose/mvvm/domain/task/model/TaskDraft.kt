package com.rsalanga.knowledgebase.compose.mvvm.domain.task.model

/**
 * MVVM-A3: a write model. What an editor sends down; `id == null` creates a new task. It is a
 * separate type because "a task that doesn't exist yet" has no id and no done flag.
 */
data class TaskDraft(val id: TaskId?, val title: String, val priority: Priority, val labelId: Long?)
