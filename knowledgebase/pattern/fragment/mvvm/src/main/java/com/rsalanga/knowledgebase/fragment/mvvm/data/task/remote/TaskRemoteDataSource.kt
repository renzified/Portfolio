package com.rsalanga.knowledgebase.fragment.mvvm.data.task.remote

import com.rsalanga.knowledgebase.fragment.mvvm.core.AppDispatchers
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val NETWORK_DELAY_MS = 600L

/**
 * FMVVM-R2: a data source talks to exactly one source and speaks its data model ([TaskDto]).
 * It throws on failure, like Retrofit or Ktor would; turning that into a domain error is the
 * repository's job (FMVVM-R4). Only `TaskRepositoryImpl` may call it.
 */
interface TaskRemoteDataSource {
    suspend fun fetchTasks(): List<TaskDto>

    suspend fun upsert(task: TaskDto)

    suspend fun delete(id: Long)
}

/**
 * Stands in for an HTTP API. Every second fetch fails, so the refresh error path is visible
 * (deliberate; do not fix).
 */
class InMemoryTaskRemoteDataSource(private val dispatchers: AppDispatchers) : TaskRemoteDataSource {
    private val mutex = Mutex()
    private var server: List<TaskDto> = SeedTaskDtos
    private val fetchCount = AtomicInteger()

    // FMVVM-R5: the class that does the blocking work moves it off the main thread.
    override suspend fun fetchTasks(): List<TaskDto> = withContext(dispatchers.io) {
        delay(NETWORK_DELAY_MS)
        if (fetchCount.incrementAndGet() % 2 == 0) throw IOException("Simulated network failure")
        mutex.withLock { server }
    }

    override suspend fun upsert(task: TaskDto) = withContext(dispatchers.io) {
        delay(NETWORK_DELAY_MS)
        mutex.withLock {
            server = if (server.any { it.id == task.id }) {
                server.map { if (it.id == task.id) task else it }
            } else {
                server + task
            }
        }
    }

    override suspend fun delete(id: Long) = withContext(dispatchers.io) {
        mutex.withLock { server = server.filterNot { it.id == id } }
    }
}

/** What the server holds at start. The local cache starts from the same snapshot. */
val SeedTaskDtos: List<TaskDto> = listOf(
    TaskDto(1, "Buy milk", priority = "low", labelId = 3),
    TaskDto(2, "Write MVVM rules", priority = "high", labelId = 2),
    TaskDto(3, "Water the plants", isDone = true, labelId = 1),
    TaskDto(4, "Review pull request", priority = "high", labelId = 2),
    TaskDto(5, "Book dentist appointment", priority = "normal", labelId = 3)
)
