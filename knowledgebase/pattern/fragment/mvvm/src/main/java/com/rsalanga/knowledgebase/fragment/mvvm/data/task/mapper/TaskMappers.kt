package com.rsalanga.knowledgebase.fragment.mvvm.data.task.mapper

import com.rsalanga.knowledgebase.fragment.mvvm.data.task.local.TaskEntity
import com.rsalanga.knowledgebase.fragment.mvvm.data.task.remote.TaskDto
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Priority
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Task
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskDraft
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskId

/**
 * FMVVM-O5: every conversion of the area, in one file under `mapper/`.
 * FMVVM-A5 / R7: mappers live in the data layer, next to the data models they translate. They
 * are pure extension functions (no I/O, no injected state), so they are tested with plain
 * asserts (`TaskMappersTest`).
 *
 * Direction of every mapping in this file:
 *
 *   TaskDto ──toEntity()──▶ TaskEntity ──toDomain()──▶ Task      (read path)
 *   TaskDraft / Task ──toEntity()──▶ TaskEntity ──toDto()──▶ TaskDto   (write path)
 */

// ---- remote → local ---------------------------------------------------------------------

fun TaskDto.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    done = isDone,
    priorityCode = priorityFromWire(priority).code,
    labelId = labelId
)

// ---- local → domain ---------------------------------------------------------------------

fun TaskEntity.toDomain(): Task = Task(
    id = TaskId(id),
    title = title,
    done = done,
    priority = priorityFromCode(priorityCode),
    labelId = labelId
)

// ---- domain → local / remote ------------------------------------------------------------

fun TaskDraft.toEntity(id: TaskId, done: Boolean): TaskEntity = TaskEntity(
    id = id.value,
    title = title,
    done = done,
    priorityCode = priority.code,
    labelId = labelId
)

fun TaskEntity.toDto(): TaskDto = TaskDto(
    id = id,
    title = title,
    isDone = done,
    priority = priorityFromCode(priorityCode).wire,
    labelId = labelId
)

// ---- field-level translations -----------------------------------------------------------

/**
 * FMVVM-R7: mappers are **total**. A value the app doesn't know (a priority the server added
 * later, a null) becomes a safe default, never a crash.
 */
internal fun priorityFromWire(value: String?): Priority = when (value?.lowercase()) {
    "low" -> Priority.Low
    "high" -> Priority.High
    else -> Priority.Normal
}

private val Priority.wire: String
    get() = when (this) {
        Priority.Low -> "low"
        Priority.Normal -> "normal"
        Priority.High -> "high"
    }

/** Stored codes are fixed numbers, not ordinals: reordering the enum must not change them. */
private val Priority.code: Int
    get() = when (this) {
        Priority.Low -> 0
        Priority.Normal -> 1
        Priority.High -> 2
    }

internal fun priorityFromCode(code: Int): Priority = when (code) {
    0 -> Priority.Low
    2 -> Priority.High
    else -> Priority.Normal
}
