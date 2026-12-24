# Infrastructure

> Read this when working with networking, storage, DI, navigation, or security.

---

## Networking (Ktor Client)

### Standard setup

- **Client:** Ktor Client
- **Serialization:** `kotlinx.serialization` + ContentNegotiation JSON
- **Engines (expect/actual or DI per target):**
  - Android: OkHttp (or CIO)
  - iOS: Darwin
  - Desktop / JVM: CIO or OkHttp
  - Web: Js / Wasm-compatible engine as supported by the Ktor version in the catalog

### Rules

- All network calls go through **Use Cases → Repositories** — never call Ktor from ViewModel or Composable.
- Data layer maps failures to domain `AppError` / `Result`.
- Timeouts, base URL, and auth headers configured in one factory / Koin module.
- Optional: **Ktorfit** for type-safe API interfaces when endpoint count grows.

### Sketch

```kotlin
fun createHttpClient(engine: HttpClientEngine, baseUrl: String): HttpClient =
    HttpClient(engine) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
        }
        defaultRequest {
            url(baseUrl)
        }
    }
```

Provide `HttpClientEngine` from platform Koin modules.

---

## Local storage

### SQLDelight (structured / relational)

- Schema in `.sq` files; generated type-safe APIs used from `commonMain`.
- Repository implementations in data call SQLDelight; domain sees models / `Flow` only.
- Drivers per platform via expect/actual or SQLDelight’s multiplatform driver setup.

### Preferences

- Prefer **DataStore (KMP)** or **multiplatform-settings** for key-value.
- **Never** use `SharedPreferences` in shared code.

### Offline pattern (OTT)

1. UI observes DB `Flow`.
2. Handler triggers remote refresh.
3. Repository writes network payload into SQLDelight.
4. UI updates automatically from the Flow.

---

## Dependency injection (Koin)

### Scoping

| Scope | Use for |
|-------|---------|
| `single` | HttpClient, database, shared repositories |
| `factory` | Use cases, handlers, pure reducers |
| `viewModel` | Screen ViewModels |

### Patterns

- Constructor injection for Use Cases and Handlers.
- Bind `CatalogRepository` → `CatalogRepositoryImpl` in a data module.
- Start Koin once in each thin host (Android Application, Desktop `main`, iOS entry, Web entry) with platform modules + shared modules.
- Inject dispatchers via a named/qualified definition — do not use `Dispatchers.IO` directly in features.

### Do not use

- Hilt / `@HiltViewModel` in shared or multiplatform modules.

---

## Navigation

- **Navigation Compose Multiplatform** for shared graphs when adopted.
- NavHost in `:app:shared`; feature route registration kept cohesive.
- Navigation triggered by **Effects** or Screen callbacks — not Reducer state flags.

Adaptive chrome:

- Compact: NavigationBar
- Expanded: NavigationRail / permanent drawer  
Driven by `WindowSizeClass`, not by copying entire nav graphs per platform.

---

## Images & logging

- **Coil 3** for image loading in Compose Multiplatform.
- **Kermit** for shared logging; no `android.util.Log` in `commonMain`.

---

## Security notes

- No secrets in `commonMain` source. Use BuildKonfig / CI secrets / platform secure storage.
- Tokens behind a domain-facing interface; storage encrypted per platform where required.
- Evaluate certificate pinning on mobile hosts when talking to production APIs.
- Keep ProGuard/R8 rules narrow on Android; verify Wasm/JS minification separately.

---

## Server (`:server`)

- Ktor server is a separate JVM app (no Compose MVI). Layers: Route → Use case → Repository → TmdbClient.
- Does **not** depend on `:core`. Client talks only to server JSON contracts.
- `GET /health` — liveness text.
- `GET /v1/home` — aggregates TMDB trending/popular into `hero`, `movies`, `series` with absolute image URLs.
- Starts via Ktor `EngineMain` (same as CMPDemo) so `application.conf` is loaded from resources.
- TMDB block in `server/src/main/resources/application.conf`: `baseUrl`, `bearerToken` (v4 → `Authorization: Bearer`), optional `apiKey`.
- Load helper: `Application.loadTmdbConfig()` reads `environment.config.config("tmdb")`.
- For production, prefer `TMDB_BEARER_TOKEN` env and remove hardcoded tokens from conf. Missing credentials or TMDB failure → `502` + `{ code, message }`.
- CORS enabled for local web hosts. Default bind: `0.0.0.0:8080`.
- Web webpack UI runs on **8081** (`:app:webApp`); browser calls API at `http://localhost:8080` (CORS). Do not proxy `/v1` through webpack.
- Client and server may evolve a shared contract module later — not required for v1.
