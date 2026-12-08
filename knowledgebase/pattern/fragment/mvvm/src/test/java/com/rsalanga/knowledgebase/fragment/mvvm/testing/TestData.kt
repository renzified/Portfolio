package com.rsalanga.knowledgebase.fragment.mvvm.testing

import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.Task
import com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model.TaskId

fun task(id: Long, title: String = "Task $id", done: Boolean = false, labelId: Long? = null) =
    Task(id = TaskId(id), title = title, done = done, labelId = labelId)
