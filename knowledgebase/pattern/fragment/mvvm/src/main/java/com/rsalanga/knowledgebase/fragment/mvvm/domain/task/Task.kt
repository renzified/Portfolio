package com.rsalanga.knowledgebase.fragment.mvvm.domain.task

import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.fragment.mvvm.domain.common.DomainError

/**
 * FMVVM-D2: domain models are plain, immutable Kotlin. No `@Serializable`, no `@Entity`, no
 * Android types, no JSON names. They describe the business, not the wire or the table, so
 * they never change because an API or a database schema did (FMVVM-A3).
 */

/** FMVVM-D2: a typed id, so a label id can never be passed where a task id is expected. */
@JvmInline
value class TaskId(val value: Long)

/** FMVVM-D2: a closed set is an enum, not the server's string or the table's int. */
enum class Priority {
    Low,
    Normal,
    High
}

data class Task(
    val id: TaskId,
    val title: String,
    val done: Boolean = false,
    val priority: Priority = Priority.Normal,
    val labelId: Long? = null
)

/**
 * FMVVM-A3: a write model. What an editor sends down; `id == null` creates a new task. It is a
 * separate type because "a task that doesn't exist yet" has no id and no done flag.
 */
data class TaskDraft(val id: TaskId?, val title: String, val priority: Priority, val labelId: Long?)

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

/**
 * FMVVM-D6: a business rule, written once. Both [SaveTaskUseCase] and [RenameTaskUseCase] use it;
 * no ViewModel or repository repeats it.
 *
 * @return the title to store, or null if it is not a valid title.
 */
fun normalizeTaskTitle(raw: String): String? = raw.trim().takeIf { it.isNotEmpty() }

/** FMVVM-D4: what the task use cases can report. Data failures are wrapped, not flattened. */
sealed interface TaskError : DomainError {
    data object EmptyTitle : TaskError

    data class Data(val cause: DataError) : TaskError
}
