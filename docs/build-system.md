# Build system

> Read this when modifying Gradle files, adding modules, changing versions, or KMP targets.

---

## Project shape

Root name: `OTTApp` (`settings.gradle.kts`).

| Include | Purpose |
|---------|---------|
| `:app:androidApp` | Android application |
| `:app:desktopApp` | Desktop (JVM) application |
| `:app:webApp` | Web (JS / Wasm) application |
| `:app:shared` | Shared Compose Multiplatform + client code |
| `:core` | Shared multiplatform library |
| `:server` | Ktor JVM server |

iOS host: `app/iosApp` (Xcode); shared framework produced from `:app:shared`.

---

## Version catalog

- **All versions and plugin aliases** live in `gradle/libs.versions.toml`.
- Never hardcode a dependency or plugin version in a module `build.gradle.kts`.
- Add new libraries as catalog entries first, then reference `libs.*`.

---

## Convention plugins (`build-logic`)

Included build: `build-logic` (see `settings.gradle.kts` `pluginManagement.includeBuild`).

| Plugin id | Alias | Applies |
|-----------|-------|---------|
| `ottapp.kmp.library` | `libs.plugins.ottapp.kmp.library` | Kotlin Multiplatform + Android KMP library; shared targets/SDK/`commonTest` |
| `ottapp.compose.multiplatform` | `libs.plugins.ottapp.compose.multiplatform` | Compose Multiplatform + Compose compiler |
| `ottapp.android.application` | `libs.plugins.ottapp.android.application` | Android application + Compose compiler + SDK/Java 11 |

Desktop, web, and `:server` stay on explicit plugins for now.

---

## Kotlin Multiplatform targets

`:app:shared` and `:core` typically expose:

- Android
- iOS (`iosArm64`, `iosSimulatorArm64`)
- JVM (Desktop)
- JS (browser)
- WasmJS (browser)

Prefer implementing behavior in **`commonMain`**. Use platform source sets only for expect/actual or platform entrypoints. See [platforms.md](platforms.md).

---

## Adding a module

1. Create the module directory + `build.gradle.kts`.
2. `include(":path:module")` in `settings.gradle.kts`.
3. Wire dependencies via project refs and the version catalog.
4. Prefer `commonMain` / `commonTest` for shared logic.
5. Update [architecture.md](architecture.md) module map if the layer layout changes.
6. Ask before adding modules when the split is speculative — lean modules first (`PROJECT_AGENT_RULES.md`).

### Suggested future modules

```
:core:domain
:core:data
:core:design-system
:core:common
:feature:{name}:presentation
:architecture-test
```

---

## Convention habits

- KSP where annotation processing is required (e.g. SQLDelight, future libs) — not kapt.
- Keep hosts thin: hosts depend on `:app:shared` (and DI start), not on feature internals.
- `:server` stays JVM; do not pull Compose UI into the server.

---

## Useful Gradle commands

```bash
./gradlew :app:androidApp:assembleDebug
./gradlew :app:desktopApp:run
./gradlew :app:desktopApp:hotRun --auto
./gradlew :app:webApp:wasmJsBrowserDevelopmentRun
./gradlew :app:webApp:jsBrowserDevelopmentRun
./gradlew :server:run
./gradlew :app:shared:allTests
./gradlew :core:allTests
```

iOS: open `app/iosApp` in Xcode, or compile the shared framework via Gradle iOS tasks as documented in README.
