# Architecture

> Read this file when changing a feature, module, or layer boundary.
>
> Code examples: [patterns.md](patterns.md). Gradle: [build-system.md](build-system.md). Networking / DI / storage: [infrastructure.md](infrastructure.md). Platforms: [platforms.md](platforms.md).

---

## The model

**Clean Architecture** with **MVI** (State → Action → pure reduce → Effect for one-shots).

```
UI (Compose)
  │  dispatch Action
  ▼
ViewModel ──► reduce(state, action) ──► StateFlow<State>
  │                                      ▲
  │                                      │ result Actions
  └─► Handler ──► UseCase ──► Repository (data)
         │
         └─► Outcome / result (no direct State mutation)
```

Also emit **Effect** (navigate, snackbar, share) via `SharedFlow` / `Channel` — consumed once by the UI.

| Piece | Responsibility |
|-------|----------------|
| **UI** | Renders state; forwards actions; collects effects once |
| **ViewModel** | Owns `StateFlow`; routes pure actions to `reduce`; routes side effects to Handlers; applies result actions; emits Effects |
| **Reducer** | Pure `fun reduce(state: S, action: A): S` — no IO, no Flow ownership |
| **Handler** | Suspend IO / analytics; returns `Outcome` or result data |
| **Use Case** | One domain operation |
| **Repository** | Interface in domain; impl in data |

---

## Core rules

### Dependency rule

```
app hosts (android / desktop / web / ios)
  → app:shared (UI + presentation wiring)
    → presentation (or shared presentation package)
      → domain
data → domain
```

- Domain: pure Kotlin `commonMain`.
- Data implements domain interfaces; may use expect/actual for engines.
- Presentation depends on domain only.
- UI depends on same-feature presentation (or shared presentation) and design-system — never on another feature’s internals.
- Features do not depend on other features.

### Unidirectional data flow

UI → Action → ViewModel → (Handler → UseCase | reduce) → new State / Effect → UI.

### Single responsibility

- One use case = one operation.
- One reducer = one screen’s state transitions.
- Exhaustive `when` on sealed Actions — no silent `else -> state` that drops events (unless documenting ignored actions explicitly).

### Offline-friendly (OTT)

Where product needs catalogs / continue-watching:

- Local DB (SQLDelight) is the read source for UI (`Flow`).
- Handlers refresh from network and write through the repository.

---

## Layer responsibilities

- **UI (`app:shared` Compose)** — screens, navigation host, resources.
- **Presentation** — ViewModel, State, Action, Effect, reduce, Handlers.
- **Domain** — use cases, repository interfaces, models, `Outcome` types.
- **Data** — repository impls, Ktor, SQLDelight, DataStore, DTO mappers. DTOs do not leak into domain or UI.

---

## Design-system boundaries

- Shared atoms / tokens live in a design-system module (or `core` package until split).
- Feature organisms stay with the feature.
- Design-system components do not depend on ViewModels.

---

## Module map

### Modules that exist now

From `settings.gradle.kts`:

| Module | Role |
|--------|------|
| `:app:androidApp` | Android host |
| `:app:desktopApp` | Desktop host |
| `:app:webApp` | Web host (JS / Wasm) |
| `:app:shared` | Shared Compose UI + client logic |
| `:core` | Shared multiplatform library (grow into domain/data) |
| `:server` | Ktor backend (separate from client layers) |
| `app/iosApp` | Xcode iOS host (not a Gradle `include` the same way) |

### Layout to grow into

When features need isolation:

```
:core:common
:core:domain
:core:data
:core:design-system
:feature:{name}:presentation
:feature:{name}:ui          # optional; UI may stay in :app:shared early
:architecture-test          # Konsist rules
```

Start lean. Split when a second feature or clear boundary appears — see `PROJECT_AGENT_RULES.md`.

---

## Where to go next

- Examples: [patterns.md](patterns.md)
- Gradle / targets: [build-system.md](build-system.md)
- Ktor, SQLDelight, Koin, nav: [infrastructure.md](infrastructure.md)
- expect/actual: [platforms.md](platforms.md)
