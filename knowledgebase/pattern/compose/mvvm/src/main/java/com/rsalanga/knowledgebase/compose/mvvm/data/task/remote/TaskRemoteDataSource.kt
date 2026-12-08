package com.rsalanga.knowledgebase.compose.mvvm.data.task.remote

/**
 * MVVM-R2: a data source talks to exactly one source and speaks its data model ([TaskDto]).
 * It throws on failure, like Retrofit or Ktor would; turning that into a domain error is the
 * repository's job (MVVM-R4). Only `TaskRepositoryImpl` may call it.
 */
interface TaskRemoteDataSource {
    suspend fun fetchTasks(): List<TaskDto>

    suspend fun upsert(task: TaskDto)

    suspend fun delete(id: Long)
}
