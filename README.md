This is a Kotlin Multiplatform project targeting Android, iOS, Web, Desktop (JVM), Server.

### Agent / AI guidance

Before generating or changing feature code, read:

- [AGENTS.md](./AGENTS.md) — always-on architecture, naming, DoD
- [PROJECT_AGENT_RULES.md](./PROJECT_AGENT_RULES.md) — OTTApp-specific overrides
- [GROK.md](./GROK.md) — short entry + verification commands
- [docs/](./docs/) — architecture, patterns, build, infrastructure, platforms, testing

* [/app/iosApp](./app/iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/app/shared](./app/shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./app/shared/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./app/shared/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./app/shared/src/jvmMain/kotlin)
    folder is the appropriate location.

* [/core](./core/src) is for the code that will be shared between all targets in the project.
  The most important subfolder is [commonMain](./core/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/server](./server/src/main/kotlin) is for the Ktor server application.

### Local catalog API (`:server`)

Home loads from **`GET /v1/home`** on the Ktor `:server` (default `http://127.0.0.1:8080`).

1. Set a TMDB credential (name only — never commit the value):
   - Env: `TMDB_BEARER_TOKEN` (v4 read token) or `TMDB_API_KEY`
   - Or copy `server/src/main/resources/application.local.conf.example` → gitignored `application.local.conf`
2. Run: `./gradlew :server:run`
3. Check: `GET http://127.0.0.1:8080/health` and `GET http://127.0.0.1:8080/v1/home`

Web UI webpack uses **8081**; the browser still calls the API on **8080** (CORS).

Playback is not in v1. Later: a sample `StreamRepository` can return a fixed HLS/MP4 URL for a detail/player screen.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :app:androidApp:assembleDebug`
- Desktop app:
  - Hot reload: `./gradlew :app:desktopApp:hotRun --auto`
  - Standard run: `./gradlew :app:desktopApp:run`
- Server: `./gradlew :server:run`
- Web app:
  - Wasm target (faster, modern browsers): `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun` → open `http://localhost:8081`
  - JS target (slower, supports older browsers): `./gradlew :app:webApp:jsBrowserDevelopmentRun` → open `http://localhost:8081`
- iOS app: open the [/app/iosApp](./app/iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :app:shared:testAndroidHostTest`
- Desktop tests: `./gradlew :app:shared:jvmTest`
- Server tests: `./gradlew :server:test`
- Web tests:
  - Wasm target: `./gradlew :app:shared:wasmJsTest`
  - JS target: `./gradlew :app:shared:jsTest`
- iOS tests: `./gradlew :app:shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html),
[Compose Multiplatform](https://kotlinlang.org/compose-multiplatform/),
[Kotlin/Wasm](https://kotl.in/wasm/)…

We would appreciate your feedback on Compose/Web and Kotlin/Wasm in the public Slack channel [#compose-web](https://slack-chats.kotlinlang.org/c/compose-web).
If you face any issues, please report them on [YouTrack](https://youtrack.jetbrains.com/newIssue?project=CMP).
