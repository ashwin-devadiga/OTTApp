# Platforms

> Read this for expect/actual, permissions, lifecycle, and per-target constraints (Android, iOS, Desktop, Web).

---

## Principle

Implement product logic in **`commonMain`**. Platform source sets exist to:

1. Provide `expect`/`actual` for OS APIs that cannot be common.
2. Host thin entrypoints (Activity, `MainViewController`, Desktop `application`, Web viewport).

Business rules, reducers, use cases, and domain models must not live in platform source sets.

---

## expect / actual policy

**Allowed examples**

- HTTP engine binding
- SQLDelight driver / database path
- Secure storage / keychain / encrypted prefs
- File picker / share sheet
- Browser window / CORS-related helpers (Web)
- Biometrics / permissions bridges

**Forbidden**

- Use cases, reducers, domain models
- Feature business rules duplicated per platform
- Expanding expect/actual as a substitute for finding a multiplatform library

When adding a new expect API, document it in this file (name + why + platforms covered).

### Current expect / actual surfaces

| API | Why | Platforms |
|-----|-----|-----------|
| `ApiConfig.baseUrl` | Per-target local `:server` URL (emulator uses `10.0.2.2`) | android, ios, jvm, js, wasmJs |
| Web webpack port `8081` | Web-only: keeps UI off `:server` on `8080` | js / wasmJs browser run |
| `platformHttpEngine()` | Ktor engine factory per target | android (OkHttp), ios (Darwin), jvm (CIO), js / wasmJs (Js) |
| `AppDispatchers` | IO / Default / Main where `Dispatchers.IO` is unavailable (e.g. Wasm) | android, ios, jvm, js, wasmJs |

---

## Hosts (thin only)

| Target | Location | Host may |
|--------|----------|----------|
| Android | `:app:androidApp` | `Application` / Activity, Koin start, `setContent { App() }` |
| iOS | `app/iosApp` + `MainViewController` in shared | Embed Compose VC; no domain logic in Swift unless bridging |
| Desktop | `:app:desktopApp` | Window, Koin start, hot reload entry |
| Web | `:app:webApp` | Compose viewport / canvas entry, Koin start |

Hosts must not call repositories or contain screen business logic.

---

## Android

- Min SDK / compile SDK from the version catalog.
- Use lifecycle-aware collection (`collectAsStateWithLifecycle`) in Android UI when available.
- Touch targets ≥ 48.dp; respect system font scale.
- R8/ProGuard: add only narrow keep rules when reflection/serialization requires them.

---

## iOS

- Shared framework from `:app:shared` (`baseName = "Shared"`).
- Do not assume Android Activity/Fragment lifecycle APIs in common code.
- Prefer Compose Multiplatform lifecycle APIs in shared UI.
- Use SKIE only if Swift must call rich Kotlin APIs often; default is Compose-first UI in shared.

---

## Desktop (JVM)

- Window sizing and keyboard shortcuts may be desktop-specific; keep them in desktop UI wiring or adaptive modifiers — not in domain.
- Hot reload: `./gradlew :app:desktopApp:hotRun --auto` (see README).

---

## Web (JS / Wasm)

- Prefer Wasm for modern browsers; JS for broader compatibility (see README tasks).
- Assume **no blocking IO**, filesystem, or mobile permissions APIs.
- Respect CORS when calling APIs; configure server accordingly (`:server` or backend).
- Do not import Android or Desktop-only libraries into `wasmJsMain` / `jsMain`.

---

## Adaptive UI (all clients)

- One screen Content; adapt with `WindowSizeClass` / width breakpoints.
- Navigation chrome: bar (compact) vs rail (expanded).
- OTT list/detail: master-detail on large width when product calls for it.

---

## Permissions & device APIs

- Expose a small domain-facing interface (e.g. `PermissionGateway`).
- Implement actuals per platform; degrade gracefully on Desktop/Web (unsupported → explicit Result).

---

## Testing per platform

- Default: `commonTest` + JVM tests for reducers / use cases.
- Add `androidHostTest` / `iosTest` / `wasmJsTest` only for platform-specific behavior.
- See [quality-and-testing.md](quality-and-testing.md).
