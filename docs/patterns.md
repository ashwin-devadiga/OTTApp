# Architecture Patterns

> Structural model: [architecture.md](architecture.md). Read this when writing features, ViewModels, Use Cases, Reducers, Compose screens, or previews.

---

## UseCase interface hierarchy

```kotlin
sealed interface UseCase {
    interface Suspending<R> : UseCase {
        suspend operator fun invoke(): R
    }
    interface SuspendingNoReturn : UseCase {
        suspend operator fun invoke()
    }
    interface SuspendingParameterized<T, R> : UseCase {
        suspend operator fun invoke(param: T): R
    }
    interface AsyncStream<R> : UseCase {
        operator fun invoke(): Flow<R>
    }
    interface AsyncStreamParameterized<T, R> : UseCase {
        operator fun invoke(param: T): Flow<R>
    }
}
```

**Example:**

```kotlin
class GetCatalogUseCase(
    private val catalogRepository: CatalogRepository,
) : UseCase.AsyncStream<List<Title>> {
    override fun invoke(): Flow<List<Title>> = catalogRepository.observeCatalog()
}
```

---

## Domain Result

Prefer an explicit result type so Handlers do not leak raw exceptions into UI mapping ad hoc:

```kotlin
sealed interface Result<out T> {
    data class Success<T>(val value: T) : Result<T>
    data class Error(val error: AppError) : Result<Nothing>
}

sealed interface AppError {
    data object Network : AppError
    data object Unauthorized : AppError
    data class Validation(val message: String) : AppError
    data class Unknown(val message: String) : AppError
}
```

---

## Repository interfaces (domain)

Use `fun interface` for single-method repositories when appropriate:

```kotlin
fun interface CatalogRepository {
    fun observeCatalog(): Flow<List<Title>>
}
```

Implementations live in data and map DTOs → domain models via dedicated mappers:

```kotlin
fun interface Mapper<in From, out To> {
    fun map(from: From): To
}

class TitleMapper : Mapper<TitleDto, Title?> { ... }
class HomeCatalogMapper(private val titleMapper: TitleMapper) : Mapper<HomeResponseDto, HomeCatalog> { ... }
```

Repositories call mappers; they do not embed large mapping logic.

---

## State–Action–Effect–Reducer

### Contracts

```kotlin
interface State

interface Action

/** One-shot UI commands — not sticky state. */
interface Effect

fun interface Reducer<S : State, A : Action> {
    fun reduce(state: S, action: A): S
}
```

### State

```kotlin
data class HomeState(
    val titles: List<Title> = emptyList(),
    val isLoading: Boolean = false,
    val error: AppError? = null,
) : State
```

### Action

```kotlin
sealed interface HomeAction : Action {
    data object Load : HomeAction
    data object Refresh : HomeAction
    data class TitlesLoaded(val titles: List<Title>) : HomeAction
    data class LoadFailed(val error: AppError) : HomeAction
    data class TitleClicked(val id: String) : HomeAction
}
```

### Effect

```kotlin
sealed interface HomeEffect : Effect {
    data class NavigateToDetail(val id: String) : HomeEffect
    data class ShowMessage(val message: String) : HomeEffect
}
```

### Reducer (pure)

```kotlin
class HomeReducer : Reducer<HomeState, HomeAction> {
    override fun reduce(state: HomeState, action: HomeAction): HomeState = when (action) {
        HomeAction.Load, HomeAction.Refresh -> state.copy(isLoading = true, error = null)
        is HomeAction.TitlesLoaded -> state.copy(isLoading = false, titles = action.titles, error = null)
        is HomeAction.LoadFailed -> state.copy(isLoading = false, error = action.error)
        is HomeAction.TitleClicked -> state // navigation is an Effect, not state
    }
}
```

Rules:

- No IO, no `StateFlow` ownership, no logging side effects inside `reduce`.
- Exhaustive `when` on sealed actions.
- Do not use sticky `navigationState: StateFlow` that can replay; use Effect.

### Handler (side effects only)

```kotlin
class HomeCatalogHandler(
    private val refreshCatalogUseCase: RefreshCatalogUseCase,
) {
    suspend fun refresh(): Result<Unit> = refreshCatalogUseCase()
}
```

Handlers **return** `Result` / data. They must **not** receive a reducer or mutate state.

### ViewModel

```kotlin
class HomeViewModel(
    private val reducer: HomeReducer,
    private val observeCatalog: GetCatalogUseCase,
    private val catalogHandler: HomeCatalogHandler,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = Channel<HomeEffect>(Channel.BUFFERED)
    val effects: Flow<HomeEffect> = _effects.receiveAsFlow()

    init {
        onAction(HomeAction.Load)
        viewModelScope.launch {
            observeCatalog().collect { titles ->
                dispatch(HomeAction.TitlesLoaded(titles))
            }
        }
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.Load, HomeAction.Refresh -> {
                dispatch(action)
                viewModelScope.launch {
                    when (val result = catalogHandler.refresh()) {
                        is Result.Success -> Unit // Flow collection updates list
                        is Result.Error -> dispatch(HomeAction.LoadFailed(result.error))
                    }
                }
            }
            is HomeAction.TitleClicked -> {
                viewModelScope.launch {
                    _effects.send(HomeEffect.NavigateToDetail(action.id))
                }
            }
            else -> dispatch(action)
        }
    }

    private fun dispatch(action: HomeAction) {
        _state.update { reducer.reduce(it, action) }
    }
}
```

Wire with **Koin** (`viewModel { HomeViewModel(...) }`), not Hilt.

---

## Compose screen pattern

```kotlin
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = koinViewModel(),
    onNavigateToDetail: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is HomeEffect.NavigateToDetail -> onNavigateToDetail(effect.id)
                is HomeEffect.ShowMessage -> { /* snackbar host */ }
            }
        }
    }

    HomeContent(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
internal fun HomeContent(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
) {
    // Stateless — all state from parameters
}
```

**Rules:**

- Screen is stateful (ViewModel + effect collection). Content is stateless.
- Content is `internal` so same-module tests and previews can render with hand-built state.
- Prefer `collectAsStateWithLifecycle()` where lifecycle is available.
- Interactive icons need `contentDescription` from compose resources; decorative → `null`.
- Test tags only for nodes without user-facing semantics; name `{feature}_{element}`.

---

## Compose previews

- Add `@Preview` for platforms the screen is used on (Android / Desktop tooling as available).
- Always preview **Content** with hand-built state (loading, empty, error, success).
- Wrap in the project theme.
- Name `Preview{ScreenName}` or `Preview{ScreenName}Phone` / `Tablet` / `Desktop` when multi-form-factor.
- Include a large `fontScale` preview (`1.5f` or `2f`) for screens with user-facing text.

---

## Design-system usage

- Colors, typography, spacing, shapes come from design-system tokens only.
- No raw `Color(0xFF…)`, magic `dp`, or ad-hoc `TextStyle` in feature UI when a token exists.
- If a token is missing, report the gap instead of inventing one-off values.

---

## Adaptive layout

- Prefer one Content composable adapting via `WindowSizeClass` (bottom bar vs navigation rail, list vs list+detail).
- Avoid duplicating entire screens per platform unless a platform API forces it.

---

## Navigation

- Feature routes are declared next to the feature UI.
- App-level NavHost lives in `:app:shared` (or shell).
- Navigation is triggered by **Effects** or explicit callbacks from Screen — not by writing route strings inside Reducers.
