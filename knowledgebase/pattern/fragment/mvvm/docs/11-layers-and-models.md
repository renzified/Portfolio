# 11. Layers and models

These chapters are the same as chapters 11–13 of the
[Compose rulebook](../../../compose/mvvm/docs/11-layers-and-models.md): nothing below the
ViewModel depends on how the UI is hosted.

Chapters 1–10 are about the UI layer: Fragments, Screens, ViewModels. This chapter is about where
code and data models live **below** the ViewModel, and which model is allowed where. Chapter 12
covers the domain layer in detail and chapter 13 the data layer.

```
 ┌──────────────────────── UI layer ────────────────────────┐
 │ feature/ shell/ navigation/   XFragment · XScreen · XViewModel │
 │ models: XUiState, XUi                                     │
 └───────────────┬──────────────────────────────────────────┘
                 │ depends on (interfaces + domain models)
                 ▼
 ┌────────────────────── Domain layer ──────────────────────┐
 │ domain/<area>/   Task · TaskDraft · TaskError            │
 │                  TaskRepository (interface)              │
 │                  SaveTaskUseCase                         │
 └───────────────▲──────────────────────────────────────────┘
                 │ implements (interfaces) / maps to (models)
 ┌───────────────┴────────── Data layer ────────────────────┐
 │ data/<area>/     TaskRepositoryImpl                      │
 │   remote/        TaskRemoteDataSource · TaskDto          │
 │   local/         TaskDao · TaskEntity                    │
 │   mapper/        toDomain() · toEntity() · toDto()       │
 └──────────────────────────────────────────────────────────┘
           di/  ← the only package that sees all three
```

## FMVVM-A1 — Dependencies point at the domain (MUST)

| Layer | May import | MUST NOT import |
|---|---|---|
| `domain/` | Kotlin stdlib, `kotlinx.coroutines`, other `domain/` packages (one exception: `PagingData`, FMVVM-D1) | `android.*`, `androidx.*`, `data/`, `feature/`, `core/` |
| `data/` | `domain/`, `core/` (dispatchers, app scope, message queue), Android/IO libraries | `feature/`, `shell/`, `navigation/` |
| UI (`feature/`, `shell/`, `navigation/`) | `domain/`, `core/` | `data/` |
| `di/` | everything | — |

ViewModels depend on **repository interfaces** (`TaskRepository`) and **use cases**, never on
an implementation (`TaskRepositoryImpl`) or a data source (`TaskDao`). Koin binds the
implementation in `di/` (`single<TaskRepository> { TaskRepositoryImpl(get(), get()) }`).

In this one-module sample the rule is enforced by
[`LayerDependencyTest`](../src/test/java/com/rsalanga/knowledgebase/fragment/mvvm/architecture/LayerDependencyTest.kt).
With separate Gradle modules (`:domain`, `:data`, `:feature:x`) the build graph enforces it
instead: `:feature` depends on `:domain` only, `:data` on `:domain`, and `:app` wires them.

## FMVVM-A2 — Package by layer, then by area (MUST)

```
domain/
├── common/            AppResult, DomainError, DataError
└── task/
    ├── model/         Task, TaskId, TaskDraft, TaskFilter, TaskError, TaskTitle (rule)
    ├── repository/    TaskRepository                                   ← interface
    └── usecase/       SaveTaskUseCase, RenameTaskUseCase               ← only if they add logic
data/
├── common/            safeCall
└── task/
    ├── TaskRepositoryImpl.kt
    ├── remote/        TaskDto, TaskRemoteDataSource, InMemoryTaskRemoteDataSource
    ├── local/         TaskEntity, TaskDao, InMemoryTaskDao
    └── mapper/        TaskMappers.kt
feature/
└── tasks/list/        TaskListViewModel, TaskListUiState, TaskListFragment, TaskListScreen
di/                    DataModule, DomainModule, ViewModelModule
```

An area with an in-process source (FMVVM-A6) has no `remote/`, `local/` or `mapper/`: its
repository is one file (`data/label/InMemoryLabelRepository.kt`). The file-level rules for
these packages (one type per file, what goes in each sub-package, DI files, test layout) are in
[chapter 15](15-domain-and-data-structure.md).

## FMVVM-A3 — Every model has one home layer, named by suffix (MUST)

| Layer | Model | Name | Example | Annotations allowed |
|---|---|---|---|---|
| Data · remote | Wire shape of one API payload | `XDto` | `TaskDto`, `ProfileDto` | `@Serializable`, `@SerialName` |
| Data · local | One row of one table | `XEntity` | `TaskEntity` | `@Entity`, `@PrimaryKey`, `@ColumnInfo` |
| Domain | Business model (read) | `X` (no suffix) | `Task`, `Profile`, `Cart` | none |
| Domain | Write / create input | `XDraft` | `TaskDraft` | none |
| Domain | Typed id | `XId` (`@JvmInline value class`) | `TaskId` | `@JvmInline` only |
| Domain | Failure | `XError` / `DataError` | `TaskError`, `SignUpError` | none |
| UI | Whole-screen state | `XUiState` | `TaskListUiState` | none (`@Immutable` if needed) |
| UI | One displayed item | `XUi` | `TaskUi`, `ProfileUi` | none |
| UI | Navigation key | `XKey` | `TaskDetailKey` | `@Serializable` (ids only, decoded in the Koin definition, FMVVM-N1) |

A model whose name has no suffix is a **domain** model. If a class needs a serialization or
persistence annotation, it is a data model and gets the matching suffix.

## FMVVM-A4 — Only domain models cross a boundary (MUST)

```
TaskDto ──┐
          ├─▶ [data] ──Task──▶ [domain] ──Task──▶ [ViewModel] ──TaskUi──▶ [Screen]
TaskEntity┘
```

- `XDto` and `XEntity` MUST NOT appear in a repository interface, a use case, a ViewModel, a
  `UiState`, or a nav key. They exist only inside `data/`.
- `XUiState` / `XUi` MUST NOT go down: no repository or use case takes a UI model. The VM
  builds a domain model (`TaskDraft`) from UI input before calling down.
- Domain models MAY go all the way up to the Screen when their shape already fits (FMVVM-M6).

```kotlin
// ❌ The API's shape leaks into every caller; renaming a JSON field breaks the UI.
interface TaskRepository { fun observeTasks(): Flow<List<TaskDto>> }

// ❌ The UI decides how a row is stored.
interface TaskRepository { suspend fun save(task: TaskUi) }

// ✅
interface TaskRepository {
    fun observeTasks(filter: TaskFilter): Flow<List<Task>>
    suspend fun save(draft: TaskDraft): AppResult<TaskId, DataError>
}
```

## FMVVM-A5 — The outer layer does the mapping (MUST)

The domain knows no other model, so it never maps. Each outer layer maps to and from the
domain at its own edge:

| Mapping | Where | How |
|---|---|---|
| `XDto` ↔ `XEntity` ↔ `X` | `data/<area>/mapper/` | extension functions `toDomain()`, `toEntity()`, `toDto()` (FMVVM-R7) |
| `X` → `XUi` | the ViewModel's package (`XUiState.kt`) | `fun Task.toUi(...)` (FMVVM-M6) |
| UI input → `XDraft` | the ViewModel | built in the intent function before calling down |

Domain errors are mapped to text in the ViewModel, with an exhaustive `when`, into `UiText`
(FMVVM-M5). The domain never holds a string resource and data never picks a message.

## FMVVM-A6 — When to add a separate model (Tree 5)

```
Does the data come from outside the process (HTTP API, database, DataStore, file, SDK)?
├── YES → Give it its own data model (XDto / XEntity) + a mapper,          (FMVVM-R6, R7)
│         even if the fields are identical to the domain model today.
│         The schema will change on someone else's schedule.
└── NO  → (in-memory, constants, computed) The repository MAY hold domain models
          directly. Add the data model the day an external source appears;
          nothing outside data/ changes.

Does the screen need a different shape than the domain model?
├── YES → XUi in the ViewModel's package                                    (FMVVM-M6)
└── NO  → Pass the domain model up as-is. No 1:1 copy "for symmetry".
```

Examples in this module:

| Area | Source | Models |
|---|---|---|
| Tasks | remote + local cache | `TaskDto` → `TaskEntity` → `Task` → `TaskUi` |
| Profile | remote only | `ProfileDto` → `Profile` → `ProfileUi` |
| Labels, Store, Orders… | in-process | domain models only (`Label`, `Product`) |
