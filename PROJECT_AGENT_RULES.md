# PROJECT_AGENT_RULES.md

Project-specific instructions that modify or override the default behavior in `AGENTS.md`.

Use this file only for guidance unique to **OTTApp**. Do not duplicate architecture detail that belongs in `docs/`.

Rules in this file take precedence over `AGENTS.md` when conflicts exist.

---

## Product

- **OTTApp** is a Compose Multiplatform OTT-style client targeting Android, iOS, Desktop, and Web, with an optional Ktor `:server`.
- Prefer offline-friendly catalog/list flows: local DB as source of truth where product requires it; network refresh via Handlers.

## Module growth (current → target)

**Today (template):** `:core`, `:app:shared`, thin hosts (`androidApp`, `desktopApp`, `webApp`, `iosApp`), `:server`.

**Grow toward (when a second feature needs isolation):**

- `:core:domain`, `:core:data`, `:core:design-system`, `:core:common`
- `:feature:{name}:presentation`, `:feature:{name}:ui` (or keep early UI in `:app:shared` until split is justified)

Do not explode into many empty modules on day one. Split when a boundary is real.

## Approved client stack

| Concern | Choice |
|---------|--------|
| UI | Compose Multiplatform + Material 3 |
| Navigation | Navigation Compose Multiplatform |
| DI | Koin Multiplatform |
| HTTP | Ktor Client + kotlinx.serialization |
| Local DB | SQLDelight |
| Prefs | DataStore (KMP) or multiplatform-settings |
| Images | Coil 3 |
| Logging | Kermit |
| Date/time | kotlinx-datetime |

Any other library requires an explicit decision in this file or a short note in the PR description.

## Server boundary

- `:server` may share DTOs / contracts carefully; do not let server JVM code leak into client domain.
- Prefer a small shared API contract module later if client and server diverge — do not force all of `:core` into the server classpath.
