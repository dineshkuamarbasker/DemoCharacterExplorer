# Character Explorer: MVVM + Clean Architecture + Jetpack Compose

A small but complete Android app that shows how to structure a production-quality codebase with
**MVVM**, **Clean Architecture** and **Jetpack Compose**, following the
[official Android architecture guidance](https://developer.android.com/topic/architecture).

The data comes from the free, key-less [Rick and Morty API](https://rickandmortyapi.com/documentation).

## Features

| Characters | Detail | Favorites |
|---|---|---|
| Infinite scrolling list, search by name (debounced), status filter chips, pull to refresh | Picture and details of a character, add/remove from favorites | Favorites saved locally (Room), available offline, removable from the list |

Every screen handles **loading, empty and error states**, with retry. When a refresh or a next-page load fails,
the screen keeps the content already shown.

## Architecture

```mermaid
flowchart LR
    subgraph app [":app — Presentation"]
        UI["Composable screens<br/>(stateless)"] -->|events| VM[ViewModels]
        VM -->|StateFlow&lt;UiState&gt;| UI
    end
    subgraph domain [":domain — pure Kotlin"]
        UC[Use cases] --> RI["Repository<br/>interfaces"]
        M[Models + AppResult]
    end
    subgraph data [":data — Data"]
        RImpl[Repository impls] --> API[Retrofit API]
        RImpl --> DAO[Room DAO]
    end
    VM --> UC
    RImpl -. implements .-> RI
```

The dependency rule is **enforced by Gradle modules**, not just by package names:

| Module | Type | Depends on | Contains |
|---|---|---|---|
| `:domain` | Kotlin/JVM (no Android) | coroutines, `javax.inject` | Models, repository interfaces, use cases, `AppResult`/`DataError` |
| `:data` | Android library | `:domain` | Retrofit + kotlinx.serialization, Room, DTO/entity mappers, repository implementations, Hilt modules |
| `:app` | Android application | `:domain` (+ `:data` only to build the Hilt graph) | Compose UI, ViewModels, navigation, theme |

Everything in `:data` is `internal`, so the UI *cannot* reach DTOs, DAOs or repository implementations even
though `:app` depends on the module for dependency injection.

### Data flow

1. A screen sends an **event** to its ViewModel (`onSearchQueryChange`, `onLoadMore`, `onToggleFavorite`…).
2. The ViewModel calls a **use case**, which calls a **repository interface**.
3. The repository implementation fetches from the **network** (Retrofit) or the **database** (Room), maps
   DTOs/entities to domain models and turns expected failures into an `AppResult.Failure(DataError)`.
4. The ViewModel reduces the result into an immutable **UI state** exposed as a `StateFlow`.
5. The screen collects it with `collectAsStateWithLifecycle()` and recomposes.

## Patterns and best practices applied

**Architecture**
- Unidirectional data flow (state down, events up) and a single source of truth for each piece of state.
- Stateful `XxxScreen` (wires the ViewModel) + stateless `XxxContent` (previewable, UI-testable).
- Dependency inversion: the domain owns the repository interfaces, the data layer implements them.
- Explicit, typed error handling (`AppResult` + `DataError`) instead of exceptions leaking to the UI.
  `CancellationException` is always rethrown so structured concurrency keeps working.
- Mappers at each boundary: DTO ↔ domain ↔ Room entity. Domain models never carry serialization annotations.

**ViewModel and state**
- UI state is an immutable data class or sealed interface exposed as a read-only `StateFlow`.
- One-off messages are part of the state (`userMessage` + `onUserMessageShown()`), as Google recommends, not a
  `Channel`/`SharedFlow`.
- `stateIn(WhileSubscribed(5_000))` for streams, so work stops when the UI is gone but survives rotation.
- Search text is kept in Compose `mutableStateOf`, not a `StateFlow`, so the text field updates synchronously
  (see [Effective state management for TextField](https://medium.com/androiddevelopers/effective-state-management-for-textfield-in-compose-d6e5b070fbe5)).
- Search query and filter survive process death through `SavedStateHandle`.
- The detail screen ViewModel gets its character id through **Hilt assisted injection**, so it doesn't depend on
  navigation types and is easy to unit test.
- No Android `Context`, resources or Compose UI types in ViewModels. Messages are `@StringRes` ids.

**Concurrency**
- Coroutines and Flow throughout. Repositories are main-safe and use an **injected** IO dispatcher.
- A new search cancels the request in flight. Duplicate "load more" calls are ignored.

**UI**
- Material 3, dynamic color, light/dark themes, edge-to-edge, predictive back.
- Type-safe Navigation Compose routes (`@Serializable`), with tab state saved and restored by the bottom bar.
- Lazy lists with stable `key`s and `contentType`. Domain models declared stable for the Compose compiler
  (`compose_compiler_config.conf`).
- All user-facing text lives in `strings.xml`. Icons have content descriptions, or none when decorative.

**Build**
- Gradle version catalog (`gradle/libs.versions.toml`), KSP instead of kapt, configuration cache and build cache.
- R8 shrinking for release builds. Network logging only in debug builds.
- Room schema export (`data/schemas`) for future migrations.
- GitHub Actions CI: unit tests, lint, assemble.

## Tests

| Where | What | How |
|---|---|---|
| `domain/src/test` | Use cases | JUnit, coroutines-test, Turbine |
| `domain/src/testFixtures` | **Fakes shared by every module** (`FakeCharacterRepository`, `FakeFavoritesRepository`, `TestCharacters`) | `java-test-fixtures` |
| `data/src/test` | Repository (error mapping, 404 → empty page, pagination), JSON parsing | Fake Retrofit API |
| `data/src/androidTest` | Room DAO | In-memory database |
| `app/src/test` | ViewModels: pagination, debounce, filters, saved state, errors, retry, refresh | Fakes + `MainDispatcherRule` |
| `app/src/androidTest` | Characters screen UI | Compose UI test |

The tests use **fakes rather than mocks**, as recommended in the
[Android testing guidance](https://developer.android.com/training/testing/fundamentals/test-doubles).

```bash
./gradlew :domain:test testDebugUnitTest        # JVM unit tests
./gradlew connectedDebugAndroidTest             # instrumented tests (device or emulator needed)
./gradlew lintDebug
```

## Running the app

Requirements: Android Studio (Narwhal or newer), JDK 17+, Android SDK 36.

```bash
./gradlew installDebug
```

or open the project in Android Studio and run the `app` configuration.

## Tech stack

Kotlin 2.2 · Jetpack Compose (BOM 2025.07) · Material 3 · Navigation Compose (type-safe) · Lifecycle/ViewModel ·
Hilt · Coroutines/Flow · Retrofit 3 · OkHttp · kotlinx.serialization · Room · Coil 3 · JUnit4 · Turbine ·
Compose UI tests.

## Project structure

```
app/src/main/kotlin/com/sample/characterexplorer/
├── CharacterExplorerApplication.kt     # @HiltAndroidApp, Coil setup
├── MainActivity.kt                     # Single activity, edge-to-edge
├── navigation/                         # Type-safe routes, NavHost, bottom bar destinations
├── feature/
│   ├── characters/                     # Screen, ViewModel, UiState, StatusFilter
│   ├── detail/
│   └── favorites/
└── ui/
    ├── components/                     # Reusable composables (card, states…)
    ├── common/                         # Domain → UI mappings (labels, error messages)
    └── theme/

data/src/main/kotlin/com/sample/characterexplorer/data/
├── remote/          # Retrofit API, DTOs, safeApiCall
├── local/           # Room database, DAO, entity
├── mapper/          # DTO/entity ↔ domain
├── repository/      # Repository implementations
└── di/              # Hilt modules (network, database, dispatchers, bindings)

domain/src/main/kotlin/com/sample/characterexplorer/domain/
├── model/           # Character, CharacterPage, CharacterFilter…
├── repository/      # Interfaces implemented by :data
├── result/          # AppResult, DataError
└── usecase/         # One class per business action, `operator fun invoke`
```

## Notes on design choices

- **Use cases for every action.** Some are thin today (for example `GetCharacterUseCase`). Keeping them means
  ViewModels depend on one consistent API, and business rules have an obvious home when they appear.
- **Manual pagination instead of Paging 3.** This keeps the domain module free of any AndroidX dependency and
  makes the paging logic fully visible and unit-tested. For larger apps, Paging 3 with a `RemoteMediator` is the
  standard choice for an offline-first, network + database list.
