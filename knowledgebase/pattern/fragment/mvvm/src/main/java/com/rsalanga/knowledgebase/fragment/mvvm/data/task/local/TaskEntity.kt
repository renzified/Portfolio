package com.rsalanga.knowledgebase.fragment.mvvm.data.task.local

/**
 * FMVVM-R6: a **data** model for storage. It mirrors one row of the `tasks` table: primitive
 * columns, a stable int code for the priority (so renaming an enum constant never corrupts
 * stored data), a foreign-key id for the label.
 *
 * With Room this class would carry `@Entity(tableName = "tasks")` and `@PrimaryKey`. Those
 * annotations belong here and only here, never on the domain `Task` (FMVVM-D2).
 */
data class TaskEntity(
    val id: Long,
    val title: String,
    val done: Boolean,
    val priorityCode: Int,
    val labelId: Long?
)
