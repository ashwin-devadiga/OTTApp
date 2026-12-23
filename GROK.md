# GROK.md — Agent entry for OTTApp

## Read these first

This repo ships agent guidance. Follow it instead of inventing conventions:

- **[AGENTS.md](AGENTS.md)** — always-on contract (architecture, naming, DoD, anti-patterns)
- **[PROJECT_AGENT_RULES.md](PROJECT_AGENT_RULES.md)** — OTTApp overrides; wins on conflict
- **docs/** — load on demand:
  - `docs/architecture.md` — layers, dependency rule, module map
  - `docs/patterns.md` — MVI examples (State / Action / Effect / Reducer / Handler / Screen)
  - `docs/build-system.md` — Gradle, KMP targets, version catalog
  - `docs/infrastructure.md` — Ktor, SQLDelight, DataStore, Koin, navigation
  - `docs/platforms.md` — expect/actual and per-platform rules
  - `docs/quality-and-testing.md` — tests, Detekt, Konsist, coverage

## What this repository is

**OTTApp** — Compose Multiplatform client (Android, iOS, Desktop, Web) plus optional Ktor `:server`.

- Shared UI/logic: `:app:shared` (`commonMain` + platform source sets)
- Shared non-UI / growing core: `:core`
- Thin hosts: `:app:androidApp`, `:app:desktopApp`, `:app:webApp`, `app/iosApp`

## Verification gates (before commit / PR)

```bash
./gradlew :core:allTests :app:shared:allTests
./gradlew detekt                          # when configured
./gradlew :architecture-test:test         # when configured
./gradlew :app:androidApp:assembleDebug
./gradlew :app:desktopApp:compileKotlinJvm
./gradlew :app:webApp:compileKotlinWasmJs
```

Never use `--no-verify`. Never lower coverage thresholds to pass.

## Prompt hint for feature work

> Implement feature X per AGENTS.md + docs/patterns.md. Put logic in commonMain. Follow MVI (pure reduce, Handler returns Outcome, Effect for navigation). Add unit tests for Reducer + UseCase. Touch platform source sets only if expect/actual is required; update docs/platforms.md if you add a new platform API.
