# 12. Domain layer

The domain layer is the part of the app that would survive a rewrite of the UI **and** a
change of backend. It holds the business models, the repository contracts, the business rules,
and the typed errors. It knows nothing about Android, the network, or the database.

## FMVVM-D1 — Pure Kotlin (MUST)

`domain/` imports only the Kotlin stdlib, `kotlinx.coroutines` (for `Flow`), and other
`domain/` packages. Date/time types come from `kotlinx-datetime` or `java.time`, never
`android.text.format`.

**Only exception:** `androidx.paging.PagingData` in a repository signature. It comes from
`paging-common` (no Android dependencies) and paging can't be expressed without it.
([FeedRepository.kt](../src/main/java/com/rsalanga/knowledgebase/fragment/mvvm/domain/feed/repository/FeedRepository.kt))

No `Context`, no `@StringRes`, no `UiText`, no `R`. If the domain needs something
platform-specific (a clock, a locale, an id generator), declare an interface in `domain/` and
implement it in `data/`.

## FMVVM-D2 — Domain models are plain, immutable Kotlin (MUST)

```kotlin
@JvmInline
value class TaskId(val value: Long)                         // typed id

enum class Priority { Low, Normal, High }                    // closed set → enum / sealed

data class Task(                                             // only val, read-only collections
    val id: TaskId,
    val title: String,
    val done: Boolean = false,
    val priority: Priority = Priority.Normal,
    val labelId: Long? = null,
)

data class Cart(val lines: List<CartLine> = emptyList()) {
    val itemCount: Int get() = lines.sumOf { it.quantity }   // behaviour that only reads the model
}
```

- MUST NOT carry `@Serializable`, `@SerialName`, `@Entity`, `@ColumnInfo`, Gson/Moshi
  annotations. Those belong to `XDto` / `XEntity` (FMVVM-R6).
- Types say what the business means: `TaskId`, not `Long`; `Priority`, not `"high"` or `2`.
- Behaviour that only reads the model's own fields lives on the model (`TaskFilter.matches`,
  `Cart.itemCount`). Behaviour that needs a repository lives in a use case.

## FMVVM-D3 — Repository interfaces live in the domain (MUST)

```kotlin
// domain/task/repository/TaskRepository.kt
interface TaskRepository {
    fun observeTasks(filter: TaskFilter): Flow<List<Task>>       // reads: Flow, observeX
    fun observeTask(id: TaskId): Flow<Task?>
    suspend fun refresh(): AppResult<Unit, DataError>             // writes: suspend + AppResult
    suspend fun save(draft: TaskDraft): AppResult<TaskId, DataError>
}
```

- Named `XRepository`, one per business area. Only domain types in and out (FMVVM-A4).
- Reads that can change are `Flow`s named `observeX`, so every screen sees every change
  (FMVVM-V4, N5). One-shot reads MAY be `suspend fun getX(): AppResult<…>`.
- Writes are `suspend`, main-safe (FMVVM-R5), and return `AppResult` (FMVVM-D4).
- The repository stores what it is given. It doesn't validate business input (FMVVM-D6).

## FMVVM-D4 — Failures are typed values (MUST)

```kotlin
sealed interface AppResult<out D, out E : DomainError> {
    data class Success<out D>(val data: D) : AppResult<D, Nothing>
    data class Failure<out E : DomainError>(val error: E) : AppResult<Nothing, E>
}

interface DomainError

sealed interface DataError : DomainError {          // the source itself failed
    data object Network : DataError
    data object Unknown : DataError
}

sealed interface SignUpError : DomainError {        // the area has business outcomes
    data object EmailTaken : SignUpError
    data object Network : SignUpError
}
```

| Situation | Error type |
|---|---|
| Only "couldn't reach it" / "it broke" can happen | `DataError` |
| The source reports a business outcome (409 email taken, unknown promo code) | the area's own sealed `XError` |
| A use case adds a rule on top of a repository | the area's `XError`, wrapping `DataError` (`TaskError.Data(cause)`) |

- No exception crosses a layer boundary. `safeCall` in the data layer catches and converts
  (FMVVM-R4); `CancellationException` is always rethrown.
- Errors are `data object` / `data class` with **no** `Throwable` and **no** message string.
  The ViewModel turns them into `UiText` with an exhaustive `when` (FMVVM-M5):

```kotlin
saveTask(draft).onFailure { error ->
    val message = when (error) {                    // adding a case breaks the build here ✅
        TaskError.EmptyTitle -> R.string.rename_failed
        is TaskError.Data -> R.string.save_failed
    }
    outcomes.update { it.copy(isSaving = false, userMessage = UiText.Res(message)) }
}
```

- Kotlin's `Result<T>` is not used across layers: its error is an untyped `Throwable`, so the
  caller can't know or exhaustively handle the cases.

## FMVVM-D5 — Use cases only when they add logic (SHOULD)

A ViewModel MAY call a repository directly. Write a use case only when there is logic to put in
it:

| Write a use case when… | Example |
|---|---|
| a business rule applies before or after the repository call | `SaveTaskUseCase` validates and normalizes the title |
| it combines several repositories into one business result | "can check out" = cart not empty **and** session signed in **and** address on file |
| a multi-step operation must happen in order | place order = validate cart → charge → clear cart |
| the same logic is needed by more than one ViewModel | `RenameTaskUseCase` shares the title rule with `SaveTaskUseCase` |

```kotlin
// ❌ Pass-through: a file, a Koin binding and a test for nothing.
class ObserveTasksUseCase(private val repo: TaskRepository) {
    operator fun invoke(filter: TaskFilter) = repo.observeTasks(filter)
}
```

One ViewModel MAY use both: [`EditTaskViewModel`](../src/main/java/com/rsalanga/knowledgebase/fragment/mvvm/feature/tasks/edit/EditTaskViewModel.kt)
reads through `TaskRepository` and saves through `SaveTaskUseCase`.

## FMVVM-D6 — A business rule is written once, in the domain (MUST)

A rule that decides what is *valid* or *allowed* (a title can't be blank, a discount can't
exceed the total, a free user has at most 3 lists) lives in a domain model or a use case.
It MUST NOT live in:

- the repository: it would be skipped by any other implementation, and the data layer would
  be making business decisions;
- the ViewModel: a second screen would copy it, and the copies drift.

```kotlin
// domain/task/model/TaskTitle.kt
fun normalizeTaskTitle(raw: String): String? = raw.trim().takeIf { it.isNotEmpty() }
```

The ViewModel MAY still *preview* a rule for UX (disable Save while the field is blank), but
the use case is the authority: it re-checks and returns `TaskError.EmptyTitle`.

## FMVVM-D7 — Use case shape (MUST)

```kotlin
class SaveTaskUseCase(private val repository: TaskRepository) {      // interfaces only
    suspend operator fun invoke(draft: TaskDraft): AppResult<TaskId, TaskError> {
        val title = normalizeTaskTitle(draft.title)
            ?: return AppResult.Failure(TaskError.EmptyTitle)
        return repository.save(draft.copy(title = title)).mapError(TaskError::Data)
    }
}
```

- Name: `VerbNounUseCase`. One public `operator fun invoke`.
- Stateless: no fields except constructor dependencies. Koin `factory`, not `single`.
- Main-safe. CPU-heavy work uses an injected dispatcher (FMVVM-P8).
- Tests: the use case is tested with fake repositories
  ([SaveTaskUseCaseTest](../src/test/java/com/rsalanga/knowledgebase/fragment/mvvm/domain/task/usecase/SaveTaskUseCaseTest.kt)).
  ViewModel tests use the **real** use case around a fake repository; use cases are never faked.
