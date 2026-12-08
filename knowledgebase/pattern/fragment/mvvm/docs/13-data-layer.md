# 13. Data layer

The data layer implements the domain's repository interfaces. It is the only layer that knows
where data comes from (HTTP, database, DataStore, in-memory) and what it looks like there.

```
              TaskRepository  (domain interface)
                    ▲
          TaskRepositoryImpl ──────── safeCall { } → AppResult<_, DataError>
           │              │
   TaskRemoteDataSource  TaskDao
     (TaskDto)          (TaskEntity)
           └── mapper/TaskMappers.kt ──┘ → Task
```

## FMVVM-R1 — The repository implements the domain interface (MUST)

- Name: `XRepositoryImpl` when it wraps data sources; `InMemoryXRepository` when it is its own
  in-process source.
- It is the **single source of truth** for its area (FMVVM-V4): every screen reads through it.
- Koin `single`, bound to the interface: `single<TaskRepository> { TaskRepositoryImpl(get(), get()) }`.
- Public functions take and return domain types only (FMVVM-A4).
- Exposes `Flow`s and `suspend` functions. It never exposes a `MutableStateFlow` or a
  mutable collection.

## FMVVM-R2 — One data source per source, called only by repositories (MUST)

| Data source | Speaks | Example |
|---|---|---|
| `XRemoteDataSource` (wraps Retrofit/Ktor) | `XDto` | `TaskRemoteDataSource` |
| `XDao` (Room) or `XLocalDataSource` (DataStore, files) | `XEntity` | `TaskDao` |
| `PagingSource` | domain model, built from DTOs | `PostPagingSource` |

- A data source talks to exactly one source and **throws** on failure, like the libraries it
  wraps. Converting to `AppResult` is the repository's job (FMVVM-R4).
- ViewModels and use cases MUST NOT get a data source injected. Only repositories do.
- A data source contains no business logic and no mapping to domain models.

## FMVVM-R3 — Offline-first when there is a cache (SHOULD)

When an area has both a remote and a local source:

- **Reads** come from the local source only. The UI shows cached data at once, and every write
  reaches every screen because the DAO's `Flow` emits.
- **Refresh** fetches remote → maps DTO → entity → writes local. The read flows then emit.
  The UI never reads the remote directly.
- **Writes** go to the remote, then to the local cache, so a later refresh doesn't undo them.
  (Apps with offline editing write locally first and sync later; that needs a sync queue and
  is out of scope here.)

```kotlin
override fun observeTasks(filter: TaskFilter): Flow<List<Task>> =
    dao.observeAll().map { rows -> rows.map { it.toDomain() }.filter(filter::matches) }

override suspend fun refresh(): AppResult<Unit, DataError> = safeCall {
    dao.replaceAll(remote.fetchTasks().map { it.toEntity() })
}
```

A remote-only area ([ProfileRepositoryImpl](../src/main/java/com/rsalanga/knowledgebase/fragment/mvvm/data/profile/ProfileRepositoryImpl.kt))
calls the remote and maps DTO → domain directly.

## FMVVM-R4 — Exceptions stop at the repository (MUST)

Every call to a data source is wrapped in `safeCall`, which maps exceptions to `DataError`:

```kotlin
inline fun <T> safeCall(block: () -> T): AppResult<T, DataError> = try {
    AppResult.Success(block())
} catch (e: CancellationException) {
    throw e                                            // never turn cancellation into an error
} catch (e: IOException) {
    AppResult.Failure(DataError.Network)
} catch (e: Exception) {
    AppResult.Failure(DataError.Unknown)
}
```

When the source reports a business outcome (HTTP 409, an error code in the body), the
repository maps it to the area's own error (`SignUpError.EmailTaken`), not to
`DataError.Unknown`. Nothing above the data layer sees `IOException`, `HttpException` or
`SQLiteException`.

## FMVVM-R5 — The class that blocks moves the work (MUST)

Every public function of a repository or data source is main-safe. The class that does the
blocking or CPU-heavy work switches to an injected dispatcher; its callers never wrap it in
`withContext`.

```kotlin
class InMemoryTaskRemoteDataSource(private val dispatchers: AppDispatchers) : TaskRemoteDataSource {
    override suspend fun fetchTasks(): List<TaskDto> = withContext(dispatchers.io) { … }
}
```

Room's `suspend` DAO functions and Retrofit's `suspend` calls are already main-safe and need no
`withContext`.

## FMVVM-R6 — Data models mirror their source (MUST)

```kotlin
@Serializable
data class TaskDto(                                // mirrors the JSON
    @SerialName("id") val id: Long,
    @SerialName("title") val title: String,
    @SerialName("is_done") val isDone: Boolean = false,
    @SerialName("priority") val priority: String? = null,   // the wire's type, nullable
    @SerialName("label_id") val labelId: Long? = null,
)

// @Entity(tableName = "tasks")
data class TaskEntity(                             // mirrors the table
    /* @PrimaryKey */ val id: Long,
    val title: String,
    val done: Boolean,
    val priorityCode: Int,                         // stable code, not an enum ordinal
    val labelId: Long?,                            // foreign key, not a nested object
)
```

- `XDto`: field names via `@SerialName`; nullable wherever the API may omit a value; primitive
  and string types as sent.
- `XEntity`: primitive columns; ids for relations; stable codes for enums (renaming or
  reordering an enum constant must not corrupt stored rows).
- A DTO is not reused as an entity (or the reverse), even when the fields match: the API and
  the schema change at different times, and a schema change needs a migration.
- In a multi-module build, data models and data sources are `internal` to `:data`.

## FMVVM-R7 — Mappers are pure, total extension functions (MUST)

```kotlin
// data/task/mapper/TaskMappers.kt
fun TaskDto.toEntity(): TaskEntity = …
fun TaskEntity.toDomain(): Task = …
fun TaskDraft.toEntity(id: TaskId, done: Boolean): TaskEntity = …
fun TaskEntity.toDto(): TaskDto = …

internal fun priorityFromWire(value: String?): Priority = when (value?.lowercase()) {
    "low" -> Priority.Low
    "high" -> Priority.High
    else -> Priority.Normal                        // unknown / null → safe default, never throw
}
```

- Live in `data/<area>/mapper/`, named `toDomain()`, `toEntity()`, `toDto()`.
- **Pure**: no I/O, no injected state, no clock. Anything they need is a parameter.
- **Total**: an unknown value from the wire becomes a safe default (or the row is dropped with
  `mapNotNull`). A new enum value on the server never crashes the app.
- Tested with plain asserts
  ([TaskMappersTest](../src/test/java/com/rsalanga/knowledgebase/fragment/mvvm/data/task/mapper/TaskMappersTest.kt));
  repositories are tested against fake data sources
  ([TaskRepositoryImplTest](../src/test/java/com/rsalanga/knowledgebase/fragment/mvvm/data/task/TaskRepositoryImplTest.kt)).
