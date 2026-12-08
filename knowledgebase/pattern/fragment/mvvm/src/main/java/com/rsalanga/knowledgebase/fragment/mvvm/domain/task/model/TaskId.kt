package com.rsalanga.knowledgebase.fragment.mvvm.domain.task.model

/** FMVVM-D2: a typed id, so a label id can never be passed where a task id is expected. */
@JvmInline
value class TaskId(val value: Long)
