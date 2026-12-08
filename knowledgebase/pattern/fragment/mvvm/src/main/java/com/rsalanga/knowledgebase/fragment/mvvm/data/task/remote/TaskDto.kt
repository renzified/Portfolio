package com.rsalanga.knowledgebase.fragment.mvvm.data.task.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * FMVVM-R6: a **data** model. It mirrors the server's JSON exactly: its field names, its
 * nullability, its string-typed priority. It is `@Serializable` because the wire is its whole
 * reason to exist.
 *
 * FMVVM-A4: it never leaves the data layer. The repository maps it (`mapper/TaskMappers.kt`)
 * before anything else sees it. When the API renames a field, only this class and its mapper
 * change.
 */
@Serializable
data class TaskDto(
    @SerialName("id") val id: Long,
    @SerialName("title") val title: String,
    @SerialName("is_done") val isDone: Boolean = false,
    /** "low" | "normal" | "high", or null for old tasks. The server may add values later. */
    @SerialName("priority") val priority: String? = null,
    @SerialName("label_id") val labelId: Long? = null
)
