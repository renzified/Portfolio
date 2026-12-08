# 14. Presentation structure

Where each presentation file goes, what it may contain, and which models the UI uses. Chapters
1–10 say what a Fragment, a Screen and a ViewModel do. This chapter says where they live. It is
the same as chapter 14 of the [Compose rulebook](../../../compose/mvvm/docs/14-presentation-structure.md),
with `XFragment` where Compose has `XRoute`.

```
feature/
├── tasks/                                 ← area (FMVVM-U1)
│   ├── common/                            ← shared by several destinations of the area (U4)
│   │   └── TaskUi.kt                      ← XUi + its toUi() mapper (U5)
│   ├── list/                              ← destination = one nav entry
│   │   ├── TaskListFragment.kt            ← stateful destination (U2)
│   │   ├── TaskListScreen.kt              ← stateless screen + TaskListActions
│   │   ├── TaskListUiState.kt             ← state + models only this destination uses
│   │   ├── TaskListViewModel.kt
│   │   ├── TaskListPreviews.kt
│   │   └── components/                    ← pieces only this destination uses (U3)
│   │       └── TaskListContent.kt
│   ├── detail/  edit/  rename/
├── checkoutflow/                          ← a nested-graph flow (FMVVM-V5): steps are child packages
│   ├── CheckoutFlowViewModel.kt  CheckoutFlowUiState.kt  CheckoutFlowNavigation.kt
│   ├── components/StepScaffold.kt         ← shared by the steps
│   └── address/  payment/  review/        ← each: XStepFragment.kt + XStepScreen.kt
├── section/                               ← reusable sections with their own VM (FMVVM-V3)
│   └── cartbadge/  CartBadge.kt  CartBadgeViewModel.kt
└── profile/                               ← single-destination area: no sub-package
    ├── ProfileFragment.kt  ProfileScreen.kt  ProfileUiState.kt  ProfileViewModel.kt
core/
├── designsystem/                          ← app-wide, feature-agnostic UI (U4)
│   ├── theme/MvvmTheme.kt
│   └── component/DemoScaffold.kt  ErrorState.kt  EmptyState.kt …
└── ui/UiTextExt.kt  FragmentCompose.kt    ← non-visual UI helpers (asString, composeScreen)
```

## FMVVM-U1 — Package per area, sub-package per destination (MUST)

- An **area** is a business area (`tasks`, `checkout`, `profile`), not a technical layer. There
  are no top-level `viewmodels/`, `screens/` or `models/` packages.
- A **destination** is one destination in the nav graph (one `XKey`; a `dialog<…>` destination
  counts). An area with several destinations
  has one sub-package per destination (`tasks/list`, `tasks/detail`). An area with one
  destination keeps its files directly in `feature/<area>/`.
- The step destinations of a nested-graph flow (FMVVM-V5) are child packages of the flow
  (`checkoutflow/payment/`). The flow package holds the graph-scoped ViewModel and its state.

## FMVVM-U2 — One file per role, named after its main declaration (MUST)

| File | Contains | Visibility |
|---|---|---|
| `XFragment.kt` | `XFragment` (or `XDialogFragment`) only: `by viewModel()`, `composeScreen { }`, effects, navigation, result listeners | public |
| `XScreen.kt` | `XScreen`, its `XActions` holder, and `private` composables only it uses (U3) | public (`XScreen`) |
| `XUiState.kt` | `XUiState`, the `XUi` models only this destination uses, and their `toUi()` mappers | public |
| `XViewModel.kt` | `XViewModel` and its `private` helpers and constants | public |
| `XPreviews.kt` | `@Preview`s of `XScreen`, one per UiState phase (FMVVM-T4), and their sample data | `private` |
| `XController.kt` | a ViewModel delegate (FMVVM-V2) and the state it owns | public |
| `XState.kt` | a plain UI state holder + `rememberXState()` (FMVVM-S3) | public |
| `components/Y.kt` | one component `Y`, its `private` helpers, and any model that exists only as `Y`'s parameter | `internal` |

A file holds one role. The Fragment and the Screen are separate files: the Screen is what
previews and UI tests use, and it doesn't import Koin, the ViewModel, Fragment APIs or
navigation.

## FMVVM-U3 — What stays in `XScreen.kt` and what goes to `components/` (MUST)

A composable that only `XScreen` calls MAY stay in `XScreen.kt` as `private`. It moves to
`components/` when **any** of these is true:

- another file calls it (the Screen and a component, two components);
- it has its own preview or UI test;
- it has its own UI state holder or `remember` logic worth reading on its own.

Components are stateless (state + lambdas, FMVVM-L3), take a `modifier: Modifier = Modifier`,
and never take a ViewModel or a nav key. They take the fields they read (FMVVM-C8). The one
exception is a component that renders a whole UiState phase: `TaskListContent` takes
`TaskListUiState.Content` and `TaskListActions`, because it reads nearly all of both.

## FMVVM-U4 — Where shared UI goes: Tree 6 (MUST)

```
Who uses this composable / model?
├── One destination                      → <destination>/components/       (U3)
├── Several destinations of one area     → feature/<area>/common/
├── A flow and its steps                 → <flow>/components/
├── Several areas, and it has its own data / ViewModel
│                                         → feature/section/<name>/          (FMVVM-V3)
└── Several areas, no data, no domain or feature types (only primitives, UiText, lambdas)
                                          → core/designsystem/component/
```

- Move code to a shared place when a **second** user appears, not before. Moving it later is
  cheap. A guessed abstraction in `common/` is not.
- `core/designsystem/` never imports `feature/` or `domain/`. A component that needs a
  `Task` belongs to the tasks area.
- Feature-specific copies of design-system components (a `TaskButton` that is a `Button` with
  a fixed colour) are not written; pass parameters.

## FMVVM-U5 — Where presentation models live (MUST)

| Model | Lives in |
|---|---|
| `XUiState` and its nested phases | `XUiState.kt` of its destination |
| `XUi` used by one destination | that destination's `XUiState.kt`, next to its `toUi()` |
| `XUi` used by several destinations of an area | `feature/<area>/common/XUi.kt`, with its `toUi()` |
| Model that only a component takes as a parameter | the component's file (`FaqUi` in `components/FaqItem.kt`) |
| ViewModel-internal intermediate (`Form`, `Outcomes`) | `private` inside the ViewModel |
| Nav key `XKey` | `navigation/Keys.kt` (FMVVM-N1) |

- Presentation models never go in `domain/`, `data/` or `core/`, and never go down
  (FMVVM-A4).
- Areas don't share `XUi` types. If two areas show the same domain model differently, each
  maps its own. If they show it the same way, the domain model is enough (U6).
- The `toUi()` mapper is an extension function next to the `XUi`, called by the ViewModel
  (FMVVM-A5, M6).

## FMVVM-U6 — Use the domain model unless the screen needs a different shape (MUST)

UiState MAY hold domain models directly. Write an `XUi` only when at least one of these is
true:

| Reason | Example |
|---|---|
| It combines data from several domain models or repositories | `TaskUi.labelName` comes from `Label`, not `Task` |
| It adds per-item presentation state | `ProductUi.inCart` (how many are in the cart), `isSelected`, `isDeleting` |
| The domain model holds data the screen must not keep or can't display (large payloads, secrets) | a `Document` with its full body, shown as a title row |
| The screen needs a different structure (a tree flattened to rows, items grouped under headers) | sections with header rows |

```kotlin
// ❌ 1:1 copy: the same fields, the same types. Pure maintenance cost.
data class ProfileUi(val name: String, val email: String)
ProfileUiState.Content(ProfileUi(profile.name, profile.email))

// ✅ The domain model already has the screen's shape.
data class Content(val profile: Profile) : ProfileUiState

// ✅ A new field the domain model doesn't have.
data class TaskUi(val id: TaskId, val title: String, val done: Boolean,
                  val priority: Priority, val labelName: String?)
```

Rules for every `XUi`:

- Immutable `data class`, read-only collections (FMVVM-M3), and an id for lazy keys (FMVVM-M4).
- Holds display meaning, not resolved strings or UI types: `UiText` / raw values, not
  `String` from resources (FMVVM-M5); `Priority`, not `Color` (FMVVM-M8).
- Formatting that depends on locale or resources (prices, dates) is done in the composable
  (`priceCents.asPrice()`), not stored in the `XUi`.
- Built only by the ViewModel through `toUi()`; composables never build domain models from
  it.

Changing a domain model therefore changes the screens that show it directly. That is the
intended trade-off: a field added to `Profile` is visible to `ProfileScreen` with no extra
code. A screen that must not change when the domain does gets an `XUi`.

## FMVVM-U7 — Destinations don't import each other (MUST)

A file in `feature/<area>/<destination>/` may import:

- its own package and its child packages, and its parent package and that parent's
  `components/` (a flow and its steps);
- `feature/<area>/common/`;
- `feature/section/*` (reusable sections, FMVVM-V3);
- anything outside `feature/`: `domain/`, `core/`, `navigation/` (keys only).

It MUST NOT import a sibling destination (`tasks/detail` → `tasks/list`) or another area
(`store` → `checkout`). What two destinations share moves to `common/`. What two areas share
moves to `section/` or `core/designsystem/` (U4).

Enforced by
[`PresentationStructureTest`](../src/test/java/com/rsalanga/knowledgebase/fragment/mvvm/architecture/PresentationStructureTest.kt),
together with U2's file naming and U4's design-system rule.

## FMVVM-U8 — Visibility follows the role (SHOULD)

- Public: `XFragment` (the nav graph references it), `XScreen` (previews and tests), `XUiState` and the
  models in it, `XViewModel` (Koin).
- `internal`: `components/`, flow components (`StepScaffold`), component-only models.
- `private`: helpers used by one file, previews, sample data.

In this single-module sample `internal` only documents intent. With one Gradle module per
feature it hides components from other features.
