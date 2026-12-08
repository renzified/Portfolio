package com.rsalanga.knowledgebase.fragment.mvvm.feature.tasks.common

import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Priority
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Task
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskId

/**
 * FMVVM-M6: the row needs the label *name*, which the domain [Task] doesn't have, so the VM maps
 * domain → UI model.
 * FMVVM-M8: [priority] is meaning, not a colour. The row picks the colour.
 * FMVVM-U4 / U5: both the list and the detail destination show it, so it lives in the area's
 * `common/` package with its [toUi] mapper, not in either destination.
 */
data class TaskUi(
    val id: TaskId,
    val title: String,
    val done: Boolean,
    val priority: Priority,
    val labelName: String?
)

fun Task.toUi(labelNames: Map<Long, String>): TaskUi = TaskUi(
    id = id,
    title = title,
    done = done,
    priority = priority,
    labelName = labelId?.let(labelNames::get)
)
