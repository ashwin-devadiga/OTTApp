# AGENTS.md — OTTApp (Compose Multiplatform)

> Always-on rules for every task. Deep detail lives in `docs/`. Read the matching doc before writing code.

---

## Read before you code

| File | Read when... |
|------|-------------|
| [docs/architecture.md](docs/architecture.md) | Changing a feature, module, or layer boundary |
| [docs/patterns.md](docs/patterns.md) | Writing features, ViewModels, Use Cases, Reducers, Compose screens, or previews |
| [docs/build-system.md](docs/build-system.md) | Modifying Gradle, adding modules, versions, or KMP targets |
| [docs/infrastructure.md](docs/infrastructure.md) | Networking, storage, DI, navigation, or security |
| [docs/platforms.md](docs/platforms.md) | expect/actual, permissions, lifecycle, or platform UI |
| [docs/quality-and-testing.md](docs/quality-and-testing.md) | Tests, Detekt, Konsist, coverage, CI gates |
| [docs/figma_implementation.md](docs/figma_implementation.md) | Implementing UI from Figma (if present) |

---

## Precedence

1. Read `README.md` when it exists.
2. Read `PROJECT_AGENT_RULES.md` if present — it overrides this file on conflict.
3. Figma / design work: read `docs/figma_implementation.md` before layout code.

---

## Architecture (MVI + Clean)

```
UI (Compose) → ViewModel → reduce(state, action) → State (StateFlow)
                   │                                    ↑
                   └→ Handlers → Use Cases (domain) → Repositories (data)
                         │
                         └→ Outcome / result Actions applied by ViewModel
```

- **Domain** is pure Kotlin in `commonMain` — zero Android/iOS/JS/Browser APIs.
- **Data** implements domain interfaces; platform engines via `expect`/`actual` only where required.
- **Presentation** depends on domain, never on data.
- Features do not depend on other features.
- Reducers are **pure** `(State, Action) → State`. ViewModel owns `StateFlow`.
- Handlers own side effects and return results; they do **not** call the reducer.
- One use case = one operation. One reducer = one screen.
- One-shot UI work (navigate, snackbar, share) uses **`Effect`** / `SharedFlow` / `Channel` — never sticky state that can replay.
- Network and storage go through repositories and use cases — never from ViewModel or Composable.

Full model: [docs/architecture.md](docs/architecture.md). Examples: [docs/patterns.md](docs/patterns.md).

---

## Targets

Single shared UI/logic codebase. Platforms:

| Platform | Host module |
|----------|-------------|
| Android | `:app:androidApp` |
| iOS | `app/iosApp` (Xcode) + `:app:shared` framework |
| Desktop (JVM) | `:app:desktopApp` |
| Web (Wasm / JS) | `:app:webApp` |

Platform entrypoints are **thin**: start DI, set Compose root / window / lifecycle only. No business logic in hosts.

Ktor **server** lives in `:server` and is not part of the client Clean Architecture graph.

---

## Dependency injection

- Use **Koin Multiplatform**. Do not use Hilt in shared code.
- Prefer constructor injection; depend on abstractions.
- Inject `CoroutineDispatcher` via a qualifier — never hardcode `Dispatchers.IO` in features.

---

## Compose UI

- Separate stateful `{Screen}Screen` from stateless `{Screen}Content`.
- UI renders state and forwards actions / callbacks — no business logic.
- Styling from design-system tokens (see architecture / patterns).
- User-facing copy via **Compose Multiplatform resources** (`composeResources`), not hardcoded Kotlin strings and not Android-only `strings.xml` in shared UI.
- Accessibility: `contentDescription` on informative images/icons; roles/semantics on custom interactive nodes; ≥48.dp touch targets on mobile; text in `sp`.
- Prefer **WindowSizeClass** / adaptive layouts over platform-specific screens unless a platform API is required.

---

## Literals & named constants

- User-facing copy → compose resources, named `{feature}_{element}_{purpose}`.
- Non-display literals (MIME types, timeouts, page sizes, log tags, analytics keys) → `private const val` / companion `SCREAMING_SNAKE_CASE`.
- Trivial literals and test code may stay inline.
- Colors, dimensions, styles → design-system tokens, not raw values.

---

## Naming conventions

| Type | Pattern | Example |
|------|---------|---------|
| Use Case | `{Verb}{Noun}UseCase` | `GetCatalogUseCase` |
| Repository | `{Entity}Repository` / `{Entity}RepositoryImpl` | `CatalogRepository` |
| ViewModel | `{Screen}ViewModel` | `HomeViewModel` |
| State / Action / Effect / Reducer | `{Screen}State` / `Action` / `Effect` / `Reducer` | `HomeState` |
| Compose Screen | `{Screen}Screen` + `{Screen}Content` | `HomeScreen` |
| Koin module | `{Feature}Module` / `{Layer}Module` | `HomePresentationModule` |

Packages: prefer `com.example.ottapp.{layer}.{feature}` (adjust if application id changes).

---

## Git conventions

Conventional Commits: `type(SCOPE): subject` (or `type(NO-JIRA): subject`).

- Types: `feat`, `fix`, `docs`, `style`, `refactor`, `test`, `chore`, `ci`, `build`, `perf`, `revert`
- Subject: lowercase start, min 10 chars, no trailing period
- Never include AI/LLM attribution in commit messages

---

## Definition of Done

For each changed module, before commit / PR. Never use `--no-verify`.

```bash
# 1. Unit / common tests for touched modules (example targets)
./gradlew :core:allTests :app:shared:allTests

# 2. Static analysis (when wired)
./gradlew detekt

# 3. Architecture rules (when wired)
./gradlew :architecture-test:test

# 4. Compile / smoke platforms relevant to the change
./gradlew :app:androidApp:assembleDebug
./gradlew :app:desktopApp:compileKotlinJvm
./gradlew :app:webApp:compileKotlinWasmJs   # or js as applicable
# iOS: compile shared framework / Xcode build when iOS code changed
```

- Cover success, error, and boundary cases for new logic. Coverage thresholds must not be lowered to pass.
- Prefer `commonMain` / JVM tests; add platform tests only when behavior is platform-specific.
- Never weaken, skip, or `@Ignore` architecture rules to get green.

Details: [docs/quality-and-testing.md](docs/quality-and-testing.md).

---

## Anti-patterns

| Don't | Do instead |
|-------|------------|
| Android / UIKit / Browser APIs in domain `commonMain` | Pure Kotlin; platform via expect/actual or data engines |
| Hilt in shared modules | Koin Multiplatform |
| Call Ktor / DB from ViewModel or Composable | Handler → Use Case → Repository |
| Handler mutates reducer / StateFlow | Handler returns `Outcome`; ViewModel reduces |
| Sticky navigation flags in State | One-shot `Effect` |
| `SharedPreferences` | DataStore (KMP) or multiplatform-settings |
| Hardcoded colors / dimensions / user strings | Tokens + compose resources |
| Feature → feature module deps | Shared `core` only |
| `GlobalScope` / bare `Dispatchers.IO` | Injected dispatchers |
| Huge expect/actual surface | Minimize; keep business logic common |
| Business logic in `:app:androidApp` / desktop / web / ios hosts | Thin hosts only |
| Versions hardcoded in module `build.gradle.kts` | `gradle/libs.versions.toml` |

---

## Agent operating rules

- Prefer editing `commonMain`. Touch platform source sets only for expect/actual or entrypoints.
- Before new modules: update `settings.gradle.kts` + version catalog; never hardcode versions.
- For each feature: State, Action, Effect, Reducer, Handler, UseCase, Repository interface, and tests — same change set.
- New dependency must be multiplatform-capable, catalogued, and justified.
- Ask before adding a new Gradle module or third-party library when scope is unclear.
