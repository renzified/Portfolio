package com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model

/**
 * FMVVM-D2: domain models are plain, immutable Kotlin. No `@Serializable`, no `@Entity`, no
 * Android types, no JSON names. They describe the business, not the wire or the table, so
 * they never change because an API or a database schema did (FMVVM-A3).
 */
data class Task(
    val id: TaskId,
    val title: String,
    val done: Boolean = false,
    val priority: Priority = Priority.Normal,
    // FMVVM-O4: another area's model is referenced by id, not embedded.
    val labelId: Long? = null
)
