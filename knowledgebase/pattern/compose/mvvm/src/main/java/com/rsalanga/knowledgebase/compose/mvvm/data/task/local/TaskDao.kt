package com.rsalanga.knowledgebase.compose.mvvm.data.task.local

import kotlinx.coroutines.flow.Flow

/**
 * MVVM-R2: the local data source. With Room this would be the `@Dao` interface itself. It
 * speaks [TaskEntity] only.
 */
interface TaskDao {
    fun observeAll(): Flow<List<TaskEntity>>

    fun observeById(id: Long): Flow<TaskEntity?>

    suspend fun getById(id: Long): TaskEntity?

    suspend fun upsert(entity: TaskEntity)

    suspend fun replaceAll(entities: List<TaskEntity>)

    suspend fun deleteById(id: Long)
}
