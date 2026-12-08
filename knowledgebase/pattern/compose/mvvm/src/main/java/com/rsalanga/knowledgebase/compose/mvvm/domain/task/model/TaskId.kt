package com.rsalanga.knowledgebase.compose.mvvm.domain.task.model

/** MVVM-D2: a typed id, so a label id can never be passed where a task id is expected. */
@JvmInline
value class TaskId(val value: Long)
