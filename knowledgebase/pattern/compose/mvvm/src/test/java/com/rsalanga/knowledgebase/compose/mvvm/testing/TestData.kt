package com.rsalanga.knowledgebase.compose.mvvm.testing

import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.Task
import com.rsalanga.knowledgebase.compose.mvvm.domain.task.model.TaskId

fun task(id: Long, title: String = "Task $id", done: Boolean = false, labelId: Long? = null) =
    Task(id = TaskId(id), title = title, done = done, labelId = labelId)
