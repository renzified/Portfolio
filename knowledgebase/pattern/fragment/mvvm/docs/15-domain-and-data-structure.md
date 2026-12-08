# 15. Domain and data structure

Chapter 14 places presentation files. This chapter places domain and data files: which
sub-package, which file name, one type or several per file, where DI and tests go. What the
classes *do* is in chapters 11–13. This chapter is the same as chapter 15 of the
[Compose rulebook](../../../compose/mvvm/docs/15-domain-and-data-structure.md): nothing below
the ViewModel depends on how the UI is hosted.

```
domain/
├── common/                         ← cross-area fundamentals only (O1)
│   ├── AppResult.kt                ← sealed type + its extension functions
│   ├── DomainError.kt
│   └── DataError.kt
└── task/                           ← area
    ├── model/                      ← models, ids, enums, drafts, errors, rules (O3)
    │   ├── Task.kt  TaskId.kt  Priority.kt  TaskDraft.kt  TaskFilter.kt
    │   ├── TaskError.kt            ← sealed: cases nested inside
    │   └── TaskTitle.kt            ← the title rule (a top-level function)
    ├── repository/                 ← interfaces data implements
    │   └── TaskRepository.kt
    └── usecase/
        ├── SaveTaskUseCase.kt
        └── RenameTaskUseCase.kt
data/
├── common/SafeCall.kt              ← cross-area data helpers
└── task/                           ← same area name as in domain/ (O5)
    ├── TaskRepositoryImpl.kt       ← implementation at the area root
    ├── remote/
    │   ├── TaskDto.kt
    │   ├── TaskRemoteDataSource.kt          ← interface
    │   └── InMemoryTaskRemoteDataSource.kt  ← implementation (O6)
    ├── local/
    │   ├── TaskEntity.kt
    │   ├── TaskDao.kt
    │   └── InMemoryTaskDao.kt
    └── mapper/
        └── TaskMappers.kt          ← every conversion of the area
di/
├── DataModule.kt                   ← one Koin module per layer (O7)
├── DomainModule.kt
└── ViewModelModule.kt
```

## FMVVM-O1 — A domain area has `model/`, `repository/` and `usecase/` (MUST)

- Every domain area is `domain/<area>/` with up to three sub-packages: `model/`,
  `repository/`, `usecase/`. No files sit directly in `domain/<area>/`. An area with no use
  cases has no `usecase/` package.
- `domain/common/` holds only what every area uses: `AppResult`, `DomainError`, `DataError`.
  A model used by two areas is not "common": it belongs to the area that owns it (O4).
- The area names match the data layer (`domain/task` ↔ `data/task`) and, where possible, the
  feature names (`feature/tasks`).

## FMVVM-O2 — One top-level type per file, named after it (MUST)

In `domain/` and `data/`, every top-level `class`, `interface` and `object` has its own file
with the same name (`TaskId.kt`, `InMemoryTaskDao.kt`). Exceptions:

| Allowed in one file | Example |
|---|---|
| A sealed hierarchy: its cases are nested inside the parent | `TaskError.kt` (`EmptyTitle`, `Data`) |
| A type and its own extension functions | `AppResult.kt` (`map`, `fold`, `onSuccess`…) |
| All conversions of one area | `TaskMappers.kt` |
| Top-level functions for one concept, in a file named after the concept | `TaskTitle.kt` (`normalizeTaskTitle`) |
| `private` constants and helpers used only by that file | `NETWORK_DELAY_MS` in `InMemoryTaskRemoteDataSource.kt` |
| Fake seed data next to the fake that uses it | `SeedTaskDtos` in `InMemoryTaskRemoteDataSource.kt` |

No grab-bag files (`Models.kt`, `Misc.kt`, `Utils.kt`). A file name says what is in it.

## FMVVM-O3 — What goes in each domain sub-package (MUST)

| Package | Contains | Never contains |
|---|---|---|
| `model/` | business models (`Task`), typed ids (`TaskId`), closed sets (`Priority`), write models (`TaskDraft`), filters (`TaskFilter`), errors (`TaskError`), business-rule functions (`TaskTitle.kt`) | interfaces data implements, use cases |
| `repository/` | every interface the data layer implements: `XRepository`, plus gateways for platform work (`SyncService`, a clock, an id generator) | models, implementations |
| `usecase/` | only `VerbNounUseCase` classes (FMVVM-D7) | models, helpers. A helper shared by use cases is a rule in `model/` |

A use case's input and output types are models, so they live in `model/` too, not next to the
use case.

## FMVVM-O4 — Areas refer to each other by id (SHOULD)

- A model refers to another area's model by its id (`Task.labelId`), not by embedding it.
  That keeps each area's repository independent and avoids loading a graph of objects.
- A use case that needs two areas lives in the area that owns its result, and depends on the
  other area's **repository interface**.
- Dependencies between areas go one way. If two areas need each other, one of them is really
  part of the other, or the shared part is a third area.

## FMVVM-O5 — A data area mirrors its domain area (MUST)

| Location in `data/<area>/` | Contains |
|---|---|
| root | the repository implementation: `XRepositoryImpl.kt`, or `InMemoryXRepository.kt` for an in-process source (FMVVM-A6) |
| `remote/` | `XDto`, `XRemoteDataSource`, its implementations, `PagingSource`s that read the network |
| `local/` | `XEntity`, `XDao` / `XLocalDataSource`, its implementations, the database class |
| `mapper/` | `XMappers.kt`: every DTO ↔ entity ↔ domain conversion of the area (FMVVM-R7) |
| `data/common/` | helpers used by several areas (`safeCall`), never models |

Only the sub-packages an area needs exist. An in-process area is a single file at its root
(`data/label/InMemoryLabelRepository.kt`). A mapper never lives inside a repository or a DTO
file.

## FMVVM-O6 — Interfaces and implementations in separate files, named by kind (MUST)

| Kind | Interface | Implementation | Test fake (in `src/test`) |
|---|---|---|---|
| Repository | `TaskRepository` (domain) | `TaskRepositoryImpl` / `InMemoryTaskRepository` | `FakeTaskRepository` |
| Remote source | `TaskRemoteDataSource` | `RetrofitTaskRemoteDataSource` / `InMemoryTaskRemoteDataSource` | `FakeTaskRemoteDataSource` |
| Local source | `TaskDao` | Room generates it / `InMemoryTaskDao` | an in-memory DAO |
| Gateway | `SyncService` (domain) | `SyncServiceImpl` | `FakeSyncService` |

- `XImpl` when there is one real implementation. Name it after the technology
  (`RetrofitX`, `RoomX`, `InMemoryX`) when there are, or will be, several.
- `InMemoryX` lives in `main` (it is the app's running source here); `FakeX` lives in
  `src/test`.
- In a multi-module build, implementations and data models are `internal` to `:data`; only
  the Koin module is public.

## FMVVM-O7 — `di/` is the composition root, one Koin module per layer (MUST)

- `di/DataModule.kt` binds data sources and repository implementations to their interfaces,
  plus dispatchers and app-scoped services. `di/DomainModule.kt` holds the use cases
  (`factory`). `di/ViewModelModule.kt` holds the ViewModels and the `navArgs<XKey>()` helper that decodes
  nav keys for them (FMVVM-P5).
- `MvvmApplication` starts Koin with `dataModule, domainModule, viewModelModule`. Nothing else
  calls `startKoin` or declares a module.
- When a module file grows past one screen of bindings, split it by area
  (`TaskDataModule.kt`) and combine them in `DataModule.kt` with `includes(…)`.
- With separate Gradle modules each module exposes its own Koin module (as
  `:roadmap:shared:data` does with `dataModule`) and the app module combines them.

## FMVVM-O8 — Tests mirror the main packages (MUST)

- A test sits in the same package as the class it tests and is named `XTest`
  (`domain/task/usecase/SaveTaskUseCaseTest`, `data/task/mapper/TaskMappersTest`).
- Fakes shared by several tests live in `testing/` (`FakeTaskRepository`). A fake used by one
  test is `private` in that test file (`FakeTaskRemoteDataSource` in `TaskRepositoryImplTest`).
- Rules about the source tree itself live in `architecture/`
  ([LayerDependencyTest](../src/test/java/com/rsalanga/knowledgebase/fragment/mvvm/architecture/LayerDependencyTest.kt),
  [PresentationStructureTest](../src/test/java/com/rsalanga/knowledgebase/fragment/mvvm/architecture/PresentationStructureTest.kt),
  [LayerStructureTest](../src/test/java/com/rsalanga/knowledgebase/fragment/mvvm/architecture/LayerStructureTest.kt)).

O1, O2, O3 and O5 are enforced by
[`LayerStructureTest`](../src/test/java/com/rsalanga/knowledgebase/fragment/mvvm/architecture/LayerStructureTest.kt).
