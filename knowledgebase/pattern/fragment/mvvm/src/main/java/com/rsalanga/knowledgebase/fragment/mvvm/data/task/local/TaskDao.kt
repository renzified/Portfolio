package com.rsalanga.knowledgebase.fragment.mvvm.data.task.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * FMVVM-R2: the local data source. With Room this would be the `@Dao` interface itself. It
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

/** Stands in for the Room table. */
class InMemoryTaskDao(initial: List<TaskEntity>) : TaskDao {
    private val rows = MutableStateFlow(initial)

    override fun observeAll(): Flow<List<TaskEntity>> = rows

    override fun observeById(id: Long): Flow<TaskEntity?> =
        rows.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getById(id: Long): TaskEntity? = rows.value.firstOrNull { it.id == id }

    override suspend fun upsert(entity: TaskEntity) {
        // FMVVM-M3: never mutate a list that was handed out; always build a new one.
        rows.update { list ->
            if (list.any { it.id == entity.id }) {
                list.map { if (it.id == entity.id) entity else it }
            } else {
                list + entity
            }
        }
    }

    override suspend fun replaceAll(entities: List<TaskEntity>) {
        rows.value = entities
    }

    override suspend fun deleteById(id: Long) {
        rows.update { list -> list.filterNot { it.id == id } }
    }
}
