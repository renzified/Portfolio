# MVVM — House Rules (Jetpack Compose · Koin · Navigation 3 · Domain & Data layers)

A rulebook, not a tutorial. Every rule has an ID so it can be cited in code review
(`"breaks MVVM-C2"`). Words are used strictly:

| Word | Meaning |
|---|---|
| **MUST / MUST NOT** | No exceptions unless the rule itself lists one. |
| **SHOULD** | Default. Deviating requires a comment in code explaining why. |
| **MAY** | Allowed when the linked decision tree says so. |

## Runnable examples

Every rule has an implementation in this module: the **Example** column of the rule index below
links to it, and the code is tagged `// MVVM-XX` where the rule applies. The app is a catalog:
one screen per chapter, listing the demo screens for that chapter's rules.

```sh
./gradlew :knowledgebase:pattern:compose:mvvm:installDebug      # run the catalog
./gradlew :knowledgebase:pattern:compose:mvvm:testDebugUnitTest # VM, use case, repository, mapper and layer tests
./gradlew :knowledgebase:pattern:compose:mvvm:connectedDebugAndroidTest # Screen UI test (T4)
```

Code is split into three layers (chapter 11): `feature/` (UI), `domain/` (models, repository
interfaces, use cases, typed errors) and `data/` (repository implementations, data sources,
DTOs, entities, mappers). Sources are simulated in memory, with deliberate failures so error
paths can be tried: every second task refresh fails, the first profile load fails, searching
"error" fails, and `taken@example.com` is already registered.

## Chapters

| # | File | Covers |
|---|---|---|
| 1 | [01-layers-and-naming.md](docs/01-layers-and-naming.md) | Route/Screen split, who may touch the ViewModel, Nav3 scoping, naming, folder layout |
| 2 | [02-consistency-vs-granularity.md](docs/02-consistency-vs-granularity.md) | `StateFlow<UiState>` vs snapshot state, atomic writes, invalidation scope |
| 3 | [03-where-state-lives.md](docs/03-where-state-lives.md) | ViewModel vs `remember` vs plain state holder class |
| 4 | [04-splitting-viewmodels.md](docs/04-splitting-viewmodels.md) | One vs many ViewModels, delegates, multi-step flows, sharing data |
| 5 | [05-modeling-ui-state.md](docs/05-modeling-ui-state.md) | Sealed vs flags, derived values, lists, strings, UI models |
| 6 | [06-producing-state.md](docs/06-producing-state.md) | `stateIn`, `combine`, no `init {}`, retry/refresh, SavedStateHandle, Paging, errors |
| 7 | [07-events.md](docs/07-events.md) | UI → VM actions, VM → UI one-off outcomes (navigation, snackbar) |
| 8 | [08-input-and-high-frequency.md](docs/08-input-and-high-frequency.md) | Text fields, search debounce, gestures, animations, phase deferral |
| 9 | [09-testing.md](docs/09-testing.md) | Testing both state styles and stateless screens |
| 10 | [10-between-screens.md](docs/10-between-screens.md) | Nav key contents, returning results, notifying other screens, app-level messages, session changes |
| 11 | [11-layers-and-models.md](docs/11-layers-and-models.md) | Dependency rule, package layout, which model lives in which layer, mapping, when to add a model |
| 12 | [12-domain-layer.md](docs/12-domain-layer.md) | Pure-Kotlin domain, domain models, repository interfaces, typed errors, use cases, business rules |
| 13 | [13-data-layer.md](docs/13-data-layer.md) | Repository implementations, data sources, offline-first, `safeCall`, DTOs/entities, mappers |
| 14 | [14-presentation-structure.md](docs/14-presentation-structure.md) | Packages and files per destination, components vs screens, where shared UI goes, where presentation models live, `XUi` vs domain model |
| 15 | [15-domain-and-data-structure.md](docs/15-domain-and-data-structure.md) | Domain `model/` `repository/` `usecase/`, data `remote/` `local/` `mapper/`, one type per file, interface vs implementation naming, DI files, test layout |
| 16 | [16-review-checklist.md](docs/16-review-checklist.md) | Anti-patterns + PR checklist |

---

## The six decision trees

Run trees 1–3 in order whenever you add a new piece of state. Run tree 4 whenever a value or an
"it happened" has to leave the screen that produced it. Run tree 5 whenever you add a model or
a data source. Run tree 6 whenever you add a composable or a UI model and must pick its file.

### Tree 1 — Where does this state live? (chapter 3)

```
Is it read or changed by business logic, or does it come from / go to the data layer?
├── YES → ViewModel                                                    (MVVM-S1)
└── NO  → It is UI element state.
          Is the logic around it more than trivial, or shared by several composables?
          ├── YES → Plain state holder class + rememberXState()        (MVVM-S3)
          └── NO  → remember { } / rememberSaveable { } in the composable (MVVM-S2)

Would the user be annoyed to lose it on rotation / process death?  → rememberSaveable (MVVM-S5)
Does it change every frame (gesture, animation)?                    → never in the VM  (MVVM-I2)
```

### Tree 2 — How does the ViewModel expose it? (chapter 2)

```
Does any field update continuously (≥ several times per second for a while:
ticker, game loop, upload progress, playback position, sensor)?
├── NO  → StateFlow<XUiState> (one immutable data class)                (MVVM-C1)  ← DEFAULT
└── YES → Is recomposing the screen root on each tick measurably expensive,
          or are there many independent readers of different fields?
          ├── NO  → StateFlow<XUiState> (stay on the default)
          └── YES → Snapshot-state class (read-only interface + private mutable impl) (MVVM-C4)
```

### Tree 3 — Which ViewModel owns it? (chapter 4)

```
Is the state for a section that is self-contained (own data source) AND reused on several screens?
├── YES → That section's own ViewModel, obtained in the Route              (MVVM-V3)
└── NO  → Is it shared by several destinations of one multi-step flow?
          ├── YES → Flow entry owns a shared ViewModel           (MVVM-V5)
          └── NO  → Is it shared by unrelated screens?
                    ├── YES → Repository is the source of truth; each VM observes it (MVVM-V4)
                    └── NO  → The destination's ViewModel                    (MVVM-V1)
                              Getting big? Split logic into delegates inside it (MVVM-V2)
```

### Tree 4 — How does this reach the other screen? (chapter 10)

```
Is it data the app keeps (persisted, cached, or shown on more than one screen)?
├── YES → Write it to the repository; other screens observe it. Send nothing.   (MVVM-N5)
└── NO  → Is it what the next screen needs in order to open?
          ├── YES → ID / small value in the NavKey                                (MVVM-N1, N2)
          └── NO  → Is it an answer for the screen that opened this one?
                    ├── YES → Navigation result, consumed once by the opener      (MVVM-N4)
                    └── NO  → Message for the user → app-level message queue      (MVVM-N6)
                              App-wide condition   → session/app state in a repo  (MVVM-N7)
Never an event bus.                                                              (MVVM-N8)
```

### Tree 5 — Which model, in which layer? (chapters 11–13)

```
Does the data come from outside the process (HTTP API, database, DataStore, file, SDK)?
├── YES → XDto (wire) / XEntity (table) in data/<area>/, + mapper to the domain  (MVVM-R6, R7)
│         even if the fields match the domain model today.
└── NO  → The repository MAY hold domain models directly.                       (MVVM-A6)

The domain model X (no suffix, no annotations) is the only model that crosses layers. (MVVM-A4)
Writing / creating? → XDraft in the domain.                                       (MVVM-A3)
Screen needs a different shape? → XUi in the ViewModel's package; else pass X up. (MVVM-M6)

Is there logic between the ViewModel and the repository
(a business rule, several repositories combined, an ordered sequence)?
├── YES → VerbNounUseCase in domain/<area>/                                       (MVVM-D5)
└── NO  → The ViewModel calls the repository interface directly.
```

### Tree 6 — Where does this composable or UI model go? (chapter 14)

```
Is it a whole destination?  → XRoute.kt + XScreen.kt (+ XUiState.kt, XViewModel.kt)   (MVVM-U2)

Who uses it?
├── Only XScreen, no own preview/test → private in XScreen.kt                         (MVVM-U3)
├── One destination                   → <destination>/components/Y.kt
├── Several destinations of one area  → feature/<area>/common/
├── A flow and its steps              → <flow>/components/
├── Several areas, own data/ViewModel → feature/section/<name>/                       (MVVM-V3)
└── Several areas, no domain/feature types → core/designsystem/component/            (MVVM-U4)

Does the screen need a model other than the domain model?
├── combines several sources / adds per-item UI state / hides data / restructures
│       → XUi next to its toUi() in XUiState.kt (or common/ if shared)               (MVVM-U5, U6)
└── no  → put the domain model in XUiState directly. No 1:1 copies.
```

---

## Rule index

### Layers & naming — ch. 1
| ID | Rule | Example |
|---|---|---|
| L1 | State flows down, events flow up (UDF). | [TaskListRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListRoute.kt) |
| L2 | Every destination = `XRoute` (stateful, owns VM) + `XScreen` (stateless). | [TaskListRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListRoute.kt) |
| L3 | MUST NOT pass a ViewModel below the Route. | [TaskListRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListRoute.kt), [StoreRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/store/StoreRoute.kt) |
| L4 | MUST NOT hold Android/UI framework objects in a ViewModel (one listed exception). | [TaskListViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListViewModel.kt) |
| L5 | Expose read-only state; keep mutable state `private`. | [GameViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/stateflow/GameViewModel.kt) |
| L6 | Collect flows with `collectAsStateWithLifecycle()`. | [TaskListRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListRoute.kt) |
| L7 | ViewModels never reference other ViewModels. | [CheckoutFlowRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/checkoutflow/CheckoutFlowRoute.kt) |
| L8 | Naming: `XViewModel`, `XUiState`, `XRoute`, `XScreen`; VM functions are intent verbs, UI lambdas are `onXxx`. | [TaskListViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListViewModel.kt) |
| L9 | Every `NavDisplay` installs `rememberViewModelStoreNavEntryDecorator()` so VMs are scoped per entry. | [AppNavDisplay.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/navigation/AppNavDisplay.kt) |

### Consistency vs granularity — ch. 2
| ID | Rule | Example |
|---|---|---|
| C1 | Default: one immutable `XUiState` data class in a `StateFlow`. | [GameUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/stateflow/GameUiState.kt), [GameViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/stateflow/GameViewModel.kt) |
| C2 | Write with `_uiState.update { it.copy(...) }`, never `value = value.copy(...)`. | [GameViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/stateflow/GameViewModel.kt) |
| C3 | Fields written by the same event live in the same state unit. | [GameViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/stateflow/GameViewModel.kt) |
| C4 | Snapshot-state class only via Tree 2; then C4a–C4d apply. | [LiveGameUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/snapshot/LiveGameUiState.kt), [LiveGameViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/snapshot/LiveGameViewModel.kt) |
| C5 | One ViewModel = one style. Don't mix `StateFlow` UI state and `mutableStateOf` UI state (one listed exception). | [GameViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/stateflow/GameViewModel.kt), [SignUpViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/signup/SignUpViewModel.kt) |
| C6 | MUST NOT split a UiState into per-field flows to "gain granularity". | [GameViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/stateflow/GameViewModel.kt) |
| C7 | Compute new values into locals first, then write. | [GameViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/stateflow/GameViewModel.kt), [LiveGameViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/snapshot/LiveGameViewModel.kt) |
| C8 | StateFlow style: pass children only the fields they read. Snapshot style: pass the state object to defer reads. | [GameScreen.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/stateflow/GameScreen.kt), [LiveGameScreen.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/snapshot/LiveGameScreen.kt) |

### Where state lives — ch. 3
| ID | Rule | Example |
|---|---|---|
| S1 | Business-relevant state → ViewModel. | [OrdersViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/orders/OrdersViewModel.kt) |
| S2 | Pure UI element state → `remember`/`rememberSaveable`. | [UiElementStateRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/uistate/UiElementStateRoute.kt), [FaqItem.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/uistate/components/FaqItem.kt) |
| S3 | Non-trivial UI logic → plain state holder class + `rememberXState()`. | [FeedListState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/uistate/FeedListState.kt) |
| S4 | Hoist to the lowest common ancestor, no higher. | [FaqItem.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/uistate/components/FaqItem.kt) |
| S5 | User-visible choices that must survive rotation/process death → `rememberSaveable` or `SavedStateHandle`. | [PasswordField.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/uistate/components/PasswordField.kt) |
| S6 | The moment business logic needs a UI value, move it to the VM. | [OrdersViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/orders/OrdersViewModel.kt) |
| S7 | Single source of truth — never mirror the same state in VM and UI. | [EditTaskViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/edit/EditTaskViewModel.kt) |

### Splitting ViewModels — ch. 4
| ID | Rule | Example |
|---|---|---|
| V1 | Default: one ViewModel per navigation destination. | [StoreViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/store/StoreViewModel.kt) |
| V2 | Large VM → split into plain delegate classes owned by the VM, not more VMs. | [PromoCodeController.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/checkout/PromoCodeController.kt), [CheckoutViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/checkout/CheckoutViewModel.kt) |
| V3 | Extra VM on one screen only for a self-contained, reused section. | [CartBadgeViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/section/cartbadge/CartBadgeViewModel.kt), [StoreRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/store/StoreRoute.kt) |
| V4 | Cross-screen shared data → repository as source of truth, never VM-to-VM. | [CartRepository.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/store/repository/CartRepository.kt), [CartBadgeViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/section/cartbadge/CartBadgeViewModel.kt) |
| V5 | Multi-step flow with in-progress data → one flow entry owning the shared VM + inner back stack. | [CheckoutFlowRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/checkoutflow/CheckoutFlowRoute.kt) |
| V6 | MUST NOT use an Activity-scoped VM as a global store. | [AppViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/shell/AppViewModel.kt) |
| V7 | Dialog/sheet: own destination with own logic → own VM; otherwise part of parent UiState. | [RenameTaskViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/rename/RenameTaskViewModel.kt), [TaskListContent.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/components/TaskListContent.kt) |

### Modeling UI state — ch. 5
| ID | Rule | Example |
|---|---|---|
| M1 | Mutually exclusive phases → sealed interface. Overlays → flags inside the content state. | [TaskListUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListUiState.kt) |
| M2 | Don't store derived values; compute them. | [TaskListUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListUiState.kt), [CheckoutUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/checkout/CheckoutUiState.kt) |
| M3 | Collections in UiState are read-only `List`/`Map`, never mutated after creation. | [TaskListUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListUiState.kt), [TaskDao.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/local/TaskDao.kt) |
| M4 | Lazy list items MUST have a stable `key`. | [TaskListContent.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/components/TaskListContent.kt) |
| M5 | ViewModels don't resolve strings; expose `UiText`/`@StringRes`/raw data. | [UiText.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/core/UiText.kt), [UiTextExt.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/core/ui/UiTextExt.kt) |
| M6 | Map domain → UI models in the VM when the shape differs (criteria: U6). | [TaskListUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListUiState.kt) |
| M7 | UiState always has a meaningful initial value; never `StateFlow<XUiState?>`. | [TaskListUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListUiState.kt) |
| M8 | No UI types (`Color`, `Dp`, `Painter`, composables) in UiState. | [TaskListContent.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/components/TaskListContent.kt) |

### Producing state — ch. 6
| ID | Rule | Example |
|---|---|---|
| P1 | Streams → `.stateIn(viewModelScope, WhileSubscribed(5_000), initial)`. | [Coroutines.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/core/Coroutines.kt) |
| P2 | User-driven inputs → private `MutableStateFlow`s combined with streams. | [TaskListViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListViewModel.kt) |
| P3 | No work in `init {}`. | [ProfileViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/profile/ProfileViewModel.kt) |
| P4 | Public VM functions are non-suspend, main-safe, fire-and-forget. | [TaskListViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListViewModel.kt) |
| P5 | Nav args via constructor (`parametersOf(key…)`); `SavedStateHandle` only for user input. | [TaskDetailViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/detail/TaskDetailViewModel.kt), [ViewModelModule.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/di/ViewModelModule.kt) |
| P6 | Paging: separate `Flow<PagingData>` with `cachedIn(viewModelScope)` (explicit exception to C1). | [FeedViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/feed/FeedViewModel.kt), [FeedRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/feed/FeedRoute.kt) |
| P7 | Errors are state; catch them in the flow. | [TaskListViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListViewModel.kt), [ReportViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/report/ReportViewModel.kt) |
| P8 | Inject dispatchers; never hardcode `Dispatchers.IO`. | [ReportViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/report/ReportViewModel.kt), [DataModule.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/di/DataModule.kt) |

### Events — ch. 7
| ID | Rule | Example |
|---|---|---|
| E1 | UI-only events (no business logic) are handled in the UI. | [TaskListRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListRoute.kt) |
| E2 | Actions needing logic → VM function. | [NoteEditorViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/editor/NoteEditorViewModel.kt), [NoteEditorScreen.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/editor/NoteEditorScreen.kt) |
| E3 | VM → UI one-off outcomes are state + a "consumed" callback. | [EditTaskRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/edit/EditTaskRoute.kt), [EditTaskViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/edit/EditTaskViewModel.kt) |
| E4 | MUST NOT use `SharedFlow`/`Channel` for VM → UI events. | [EditTaskViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/edit/EditTaskViewModel.kt) |
| E5 | Navigation executes in the Route, never in the VM. | [EditTaskRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/edit/EditTaskRoute.kt) |
| E6 | State-triggered effects live in the Route, keyed on the outcome; permissions/launchers are UI effects. | [EditTaskRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/edit/EditTaskRoute.kt) |

### Input & high frequency — ch. 8
| ID | Rule | Example |
|---|---|---|
| I1 | Text input owned by the VM uses `TextFieldState`, never a `StateFlow` round-trip. | [SignUpViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/signup/SignUpViewModel.kt), [SignUpScreen.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/signup/SignUpScreen.kt) |
| I2 | Per-frame gesture/animation values never go to the VM; commit the final value only. | [VolumeSlider.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/volume/components/VolumeSlider.kt) |
| I3 | Read fast-changing values in layout/draw phase via lambda modifiers. | [LiveGameScreen.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/snapshot/LiveGameScreen.kt) |
| I4 | Debounce/throttle in the VM, not in the UI. | [SearchViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/search/SearchViewModel.kt) |

### Testing — ch. 9
| ID | Rule | Example |
|---|---|---|
| T1 | VM tests use fakes + `MainDispatcherRule`. | [MainDispatcherRule.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/testing/MainDispatcherRule.kt), [FakeTaskRepository.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/testing/FakeTaskRepository.kt) |
| T2 | `WhileSubscribed` flows need a collector in `backgroundScope`. | [TaskListViewModelTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListViewModelTest.kt) |
| T3 | Snapshot-style VMs are asserted by reading properties directly. | [GameViewModelTests.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/feature/game/GameViewModelTests.kt) |
| T4 | UI tests target `XScreen` with fake state, no ViewModel. | [TaskListScreenTest.kt](src/androidTest/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListScreenTest.kt), [TaskListPreviews.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListPreviews.kt) |
| T5 | Use cases, repositories and mappers are tested on the JVM with fakes one layer down. | [SaveTaskUseCaseTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/usecase/SaveTaskUseCaseTest.kt), [TaskRepositoryImplTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/TaskRepositoryImplTest.kt) |

### Between screens — ch. 10
| ID | Rule | Example |
|---|---|---|
| N1 | Nav keys carry IDs and small parameters, never domain/UI objects or lists. | [Keys.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/navigation/Keys.kt) |
| N2 | Key → entry → VM constructor (`parametersOf`); nothing below the Route sees the key. | [AppNavDisplay.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/navigation/AppNavDisplay.kt) |
| N3 | No side channels for forward data (static holders, shared VMs, CompositionLocals). | [AppNavDisplay.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/navigation/AppNavDisplay.kt) |
| N4 | Results go through `ResultEventBus` in entry blocks (explicit keys), are forwarded to an opener VM intent, then removed. | [AppNavDisplay.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/navigation/AppNavDisplay.kt), [LabelPickerRoute.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/labels/LabelPickerRoute.kt) |
| N5 | A data change is not an event: other screens observe the repository; no "refresh" pings. | [TaskDetailViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/detail/TaskDetailViewModel.kt), [BetweenScreensTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/feature/BetweenScreensTest.kt) |
| N6 | Messages that outlive a screen go into one app-level queue (state + `shown(id)`). | [UserMessages.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/core/messages/UserMessages.kt), [AppRoot.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/shell/AppRoot.kt) |
| N7 | App-wide conditions (logout, session expired) are repository state; only the back-stack owner reacts. | [AppRoot.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/shell/AppRoot.kt), [SessionNavigation.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/navigation/SessionNavigation.kt) |
| N8 | MUST NOT use an event bus between screens or VMs (only exception: Nav3 `ResultEventBus` per N4). | [UserMessages.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/core/messages/UserMessages.kt) |
| N9 | Two panes: selection is the back stack, not shared VM state. | [AppNavDisplay.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/navigation/AppNavDisplay.kt) |

### Layers & models — ch. 11
| ID | Rule | Example |
|---|---|---|
| A1 | Dependencies point at the domain: UI → domain ← data; only `di/` sees all layers. | [LayerDependencyTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/architecture/LayerDependencyTest.kt), [DataModule.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/di/DataModule.kt) |
| A2 | Package by layer, then by area: `domain/<area>/`, `data/<area>/{remote,local,mapper}/`. | [domain/task/](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task), [data/task/](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task) |
| A3 | Every model has one home layer, named by suffix: `XDto`, `XEntity`, `X`, `XDraft`, `XError`, `XUiState`, `XUi`. | [Task.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/model/Task.kt), [TaskDto.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/remote/TaskDto.kt), [TaskEntity.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/local/TaskEntity.kt) |
| A4 | Only domain models cross a boundary; DTOs/entities stay in data, UI models stay in the UI. | [TaskRepositoryImpl.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/TaskRepositoryImpl.kt) |
| A5 | The outer layer maps: data maps DTO/entity ↔ domain, the VM maps domain → UI. | [TaskMappers.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/mapper/TaskMappers.kt), [TaskListUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListUiState.kt) |
| A6 | External source → own data model, even if identical today; in-process source → domain models directly. | [ProfileDto.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/profile/remote/ProfileDto.kt), [InMemoryLabelRepository.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/label/InMemoryLabelRepository.kt) |

### Domain layer — ch. 12
| ID | Rule | Example |
|---|---|---|
| D1 | Domain is pure Kotlin: no Android, data, UI or `core/` imports (one exception: `PagingData`). | [FeedRepository.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/feed/repository/FeedRepository.kt), [LayerDependencyTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/architecture/LayerDependencyTest.kt) |
| D2 | Domain models are immutable, annotation-free, with typed ids and enums for closed sets. | [Task.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/model/Task.kt), [Cart.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/store/model/Cart.kt) |
| D3 | Repository interfaces live in the domain, speak domain types, `observeX(): Flow` reads, `suspend` + `AppResult` writes. | [TaskRepository.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/repository/TaskRepository.kt) |
| D4 | Failures are typed `AppResult<D, E : DomainError>`; no exception crosses a layer; the VM maps errors exhaustively. | [AppResult.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/common/AppResult.kt), [DomainError.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/common/DomainError.kt), [EditTaskViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/edit/EditTaskViewModel.kt) |
| D5 | Use cases only when they add logic; no pass-throughs; a VM may mix repositories and use cases. | [SaveTaskUseCase.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/usecase/SaveTaskUseCase.kt), [EditTaskViewModel.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/edit/EditTaskViewModel.kt) |
| D6 | A business rule is written once, in a domain model or use case — not in the VM or repository. | [TaskTitle.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/model/TaskTitle.kt), [RenameTaskUseCase.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/usecase/RenameTaskUseCase.kt) |
| D7 | Use case shape: `VerbNounUseCase`, one `invoke`, stateless, Koin `factory`; never faked in VM tests. | [SaveTaskUseCase.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/usecase/SaveTaskUseCase.kt), [SaveTaskUseCaseTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/usecase/SaveTaskUseCaseTest.kt) |

### Data layer — ch. 13
| ID | Rule | Example |
|---|---|---|
| R1 | `XRepositoryImpl` implements the domain interface, is the source of truth, Koin `single` bound to the interface. | [TaskRepositoryImpl.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/TaskRepositoryImpl.kt), [DataModule.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/di/DataModule.kt) |
| R2 | One data source per source, speaking data models, throwing on failure; only repositories call them. | [TaskRemoteDataSource.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/remote/TaskRemoteDataSource.kt), [TaskDao.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/local/TaskDao.kt) |
| R3 | With a cache: read local, refresh remote → local, write remote then local. | [TaskRepositoryImpl.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/TaskRepositoryImpl.kt) |
| R4 | Exceptions stop at the repository: every source call goes through `safeCall`; cancellation is rethrown. | [SafeCall.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/common/SafeCall.kt) |
| R5 | The class that blocks moves the work, on an injected dispatcher. | [TaskRemoteDataSource.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/remote/TaskRemoteDataSource.kt) |
| R6 | DTOs mirror the wire, entities mirror the table; annotations only there; neither reused as the other. | [TaskDto.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/remote/TaskDto.kt), [TaskEntity.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/local/TaskEntity.kt) |
| R7 | Mappers are pure, total extension functions in `data/<area>/mapper/`, unit-tested. | [TaskMappers.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/mapper/TaskMappers.kt), [TaskMappersTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/mapper/TaskMappersTest.kt) |

### Presentation structure — ch. 14
| ID | Rule | Example |
|---|---|---|
| U1 | Package per business area, sub-package per destination; flow steps are child packages. | [feature/tasks/](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks), [feature/checkoutflow/](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/checkoutflow) |
| U2 | One file per role, named after its declaration: `XRoute`, `XScreen`, `XUiState`, `XViewModel`, `XPreviews`, `components/Y`. | [feature/tasks/list/](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list), [PresentationStructureTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/architecture/PresentationStructureTest.kt) |
| U3 | A composable leaves `XScreen.kt` for `components/` when another file uses it or it has its own preview/test. | [TaskListContent.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/components/TaskListContent.kt), [VolumeSlider.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/volume/components/VolumeSlider.kt) |
| U4 | Shared UI by reach (Tree 6): destination `components/` → area `common/` → `feature/section/` → `core/designsystem/`. | [TaskUi.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/common/TaskUi.kt), [StepScaffold.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/checkoutflow/components/StepScaffold.kt), [ErrorState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/core/designsystem/component/ErrorState.kt) |
| U5 | `XUiState` + its `XUi` + `toUi()` live in `XUiState.kt`; shared `XUi` in `common/`; component-only models in the component file. | [TaskListUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/tasks/list/TaskListUiState.kt), [StoreUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/store/StoreUiState.kt), [FaqItem.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/uistate/components/FaqItem.kt) |
| U6 | Domain models go into UiState directly unless the screen needs another shape; no 1:1 `XUi` copies. | [ProfileUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/profile/ProfileUiState.kt), [CheckoutUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/checkout/CheckoutUiState.kt), [StoreUiState.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/store/StoreUiState.kt) |
| U7 | A destination never imports a sibling destination or another area; `core/designsystem/` imports no feature or domain type. | [PresentationStructureTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/architecture/PresentationStructureTest.kt) |
| U8 | Visibility follows the role: Route/Screen/UiState/VM public, components `internal`, helpers and previews `private`. | [FaqItem.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/feature/uistate/components/FaqItem.kt) |

### Domain and data structure — ch. 15
| ID | Rule | Example |
|---|---|---|
| O1 | A domain area has only `model/`, `repository/` and `usecase/`; `domain/common/` holds only cross-area fundamentals. | [domain/task/](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task), [domain/common/](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/common) |
| O2 | One top-level type per file, named after it (sealed cases nested; a type's extensions, an area's mappers and a concept's rule functions may share a file). | [TaskError.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/model/TaskError.kt), [AppResult.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/common/AppResult.kt), [TaskTitle.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/model/TaskTitle.kt) |
| O3 | `model/` = models, ids, enums, drafts, errors, rules; `repository/` = interfaces data implements; `usecase/` = use cases only. | [SyncService.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/session/repository/SyncService.kt), [SaveTaskUseCase.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/usecase/SaveTaskUseCase.kt) |
| O4 | Areas refer to each other by id; cross-area use cases depend on the other area's repository interface. | [Task.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/domain/task/model/Task.kt) |
| O5 | A data area mirrors its domain area: implementation at the root, `remote/`, `local/`, `mapper/XMappers.kt`. | [data/task/](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task), [data/profile/](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/profile) |
| O6 | Interfaces and implementations in separate files: `XImpl` / `InMemoryX` / `RetrofitX` in main, `FakeX` in tests. | [TaskRemoteDataSource.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/remote/TaskRemoteDataSource.kt), [InMemoryTaskRemoteDataSource.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/data/task/remote/InMemoryTaskRemoteDataSource.kt) |
| O7 | `di/` is the composition root: one Koin module file per layer. | [DataModule.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/di/DataModule.kt), [DomainModule.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/di/DomainModule.kt), [ViewModelModule.kt](src/main/java/com/rsalanga/knowledgebase/compose/mvvm/di/ViewModelModule.kt) |
| O8 | Tests mirror main packages; shared fakes one per file in `testing/`; tree rules in `architecture/`. | [LayerStructureTest.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/architecture/LayerStructureTest.kt), [FakeTaskRepository.kt](src/test/java/com/rsalanga/knowledgebase/compose/mvvm/testing/FakeTaskRepository.kt) |
