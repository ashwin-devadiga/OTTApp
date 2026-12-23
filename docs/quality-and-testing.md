# Quality and testing

> Read this when writing tests, wiring Detekt/Konsist/coverage, or defining CI gates.

---

## Goals

- Prove reducers, use cases, handlers, and ViewModels with unit tests in `commonTest` / JVM.
- Keep architecture boundaries enforceable (Konsist when added).
- Fail the build on static-analysis issues once Detekt is wired (`maxIssues = 0`).
- Never lower coverage thresholds to pass; never `--no-verify`.

---

## Test stack

| Tool | Purpose |
|------|---------|
| kotlin-test / JUnit (JVM) | Assertions & runner |
| MockK | Mocking (JVM; prefer fakes in common when possible) |
| kotlinx-coroutines-test | `runTest`, test dispatchers |
| Turbine | `Flow` / `StateFlow` assertions |

Compose UI tests: use Compose Multiplatform / Android instrumentation where supported. Prefer finding nodes by text / `contentDescription` / role; `testTag` is a fallback.

---

## What to test

| Layer | Assert |
|-------|--------|
| Reducer | Each action → expected state (incl. error / empty / loading) |
| Use Case | Success, failure, boundaries |
| Handler | Maps repository results to `Outcome` / result actions (no state mutation) |
| ViewModel | Action routing, effect emission, state updates (Turbine) |
| Repository impl | Mapping + error mapping (with fakes) |

Name tests by behavior (backticks OK on JVM). Assert outcomes — coverage-only calls are not tests.

For every branch: positive and negative path. Cover empty, null-equivalent, min/max, malformed input where relevant.

---

## Test locations

| Source set | Use |
|------------|-----|
| `commonTest` | Pure logic shared across targets |
| `jvmTest` / desktop | JVM-only helpers |
| `androidHostTest` | Android host unit-ish tests |
| Platform device / simulator | Only when platform behavior must be proven |

Screenshot / golden tests: optional later (e.g. Roborazzi on Android). Do not block all four platforms on a single screenshot tool.

---

## Definition of Done (order)

1. Unit / common tests for changed modules green  
2. Detekt (when configured)  
3. Architecture-test / Konsist (when configured)  
4. Compile smoke for affected platforms (Android assemble, Desktop compile, Wasm/JS compile, iOS framework when needed)

Example:

```bash
./gradlew :core:allTests :app:shared:allTests
./gradlew detekt
./gradlew :architecture-test:test
./gradlew :app:androidApp:assembleDebug
./gradlew :app:desktopApp:compileKotlinJvm
./gradlew :app:webApp:compileKotlinWasmJs
```

README lists additional per-target test tasks (`iosSimulatorArm64Test`, `wasmJsTest`, etc.).

---

## Detekt (when wired)

Suggested policy aligned with production Android templates:

- `maxIssues = 0`
- Compose rules + formatting plugin
- Coroutine rules: inject dispatchers; no `Thread.sleep`; no redundant `suspend` on Flow returns

**Suppressions:** fix first. `@Suppress` only with a comment explaining why; never silence architecture rules casually.

---

## Konsist / architecture-test (when wired)

Recommended rules:

- No `android.*` imports in domain `commonMain`
- No feature → feature dependencies
- No ViewModel → Repository (must go through Use Case / Handler as documented)
- No Ktor / SQLDelight usage outside data layer

Do not `@Ignore` or delete rules to get green — fix the violation or escalate.

---

## Coverage (when Kover wired)

- Thresholds live in Gradle properties / convention — **never lower** to pass.
- Add missing positive/negative tests instead.
- Composables may be excluded from line coverage but not from accessibility / UI verification expectations in `AGENTS.md`.

---

## Accessibility verification (UI changes)

Before marking UI work done:

- Informative `Image` / `Icon` / `IconButton` have `contentDescription` (resource or explicit `null` if decorative).
- Custom interactive components expose role / state as needed.
- Touch targets ≥ 48.dp on mobile; text in `sp`; avoid fixed-height text boxes that clip at large font scale.
- Large `fontScale` preview for screens with user-facing text.

---

## CI matrix (target)

| Job | Command idea |
|-----|----------------|
| JVM / common tests | `:app:shared:allTests`, `:core:allTests` |
| Android | `:app:androidApp:assembleDebug` |
| Desktop | `:app:desktopApp:compileKotlinJvm` |
| Web | `:app:webApp:compileKotlinWasmJs` (and/or JS) |
| iOS | shared framework / Xcode build on macOS runners |
| Quality | detekt + architecture-test |
