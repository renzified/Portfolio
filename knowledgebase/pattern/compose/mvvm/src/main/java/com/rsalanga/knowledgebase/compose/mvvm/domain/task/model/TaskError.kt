package com.rsalanga.knowledgebase.compose.mvvm.domain.task.model

import com.rsalanga.knowledgebase.compose.mvvm.domain.common.DataError
import com.rsalanga.knowledgebase.compose.mvvm.domain.common.DomainError

/** MVVM-D4: what the task use cases can report. Data failures are wrapped, not flattened. */
sealed interface TaskError : DomainError {
    data object EmptyTitle : TaskError

    data class Data(val cause: DataError) : TaskError
}
