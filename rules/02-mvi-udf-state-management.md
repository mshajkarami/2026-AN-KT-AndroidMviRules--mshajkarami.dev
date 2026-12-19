# 02 — MVI & Unidirectional Data Flow (UDF) Rules

## 1. The Four Pillars of Every Feature

Every screen or complex dialog follows strict **MVI**:

```text
User Action ──► UiIntent ──► ViewModel.onIntent() ──► Reducer / UseCase
                                    │                         │
                                    ▼                         ▼
                              StateFlow<UiState>        Channel<UiEffect>
                                    │                         │
                                    ▼                         ▼
                           Stateless Composable        One-Off Side Effects
                                                      (Snackbar, Nav, Share)
```

### Pillar A — Immutable `UiState`
- Annotate every `UiState` data class with `@Immutable` (`androidx.compose.runtime.Immutable`).
- Model mutually exclusive async states with `sealed interface AsyncState<out T>` (`Idle`, `Loading`, `Success`, `Error`) — NEVER keep contradictory flags like `isLoading = true` and `errorMessage != null` simultaneously.
- Use immutable collections (`List`, `Map`, `Set` — or `kotlinx.collections.immutable`) inside `UiState`.

### Pillar B — Exhaustive `UiIntent`
- Represent every user interaction as a subtype of `sealed interface FeatureIntent : UiIntent`.
- Expose ONE public action entrypoint on the ViewModel: `fun onIntent(intent: FeatureIntent)`.
- Keep ViewModel `onIntent` as a clean exhaustive `when (intent)` dispatcher delegating to private handlers or UseCases.

### Pillar C — Buffered One-Off `UiEffect`
- Model transient events (Snackbars, Toasts, Navigation, Haptics, Share Intents, External Browser launches) as `sealed interface FeatureEffect : UiEffect`.
- Emit via `Channel<E>(capacity = Channel.BUFFERED)` exposed as `val effect: Flow<E> = _effect.receiveAsFlow()`.
- Collect inside the Route composable with `LaunchedEffect(Unit) { viewModel.effect.collect { ... } }`.
- **NEVER** store transient toasts or navigation triggers inside persistent `UiState` (causes duplicate triggers on configuration change or back-stack re-entry).

### Pillar D — Pure Reducers & Atomic Updates
- Always mutate state atomically via `reduce { copy(...) }` (`_uiState.update { ... }`) — NEVER `_uiState.value = _uiState.value.copy(...)` across concurrent coroutines.
- Extract non-trivial state transitions into pure functions (`fun reduce(state: S, event: InternalEvent): S`) so they are unit-testable without Android/ViewModel mocks.

---

## 2. Lifecycle & Flow Hygiene

- Always collect `StateFlow` in Compose with **`collectAsStateWithLifecycle()`** (never plain `collectAsState()`).
- Convert cold repository `Flow`s into `StateFlow` using `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialValue)`.
- Split every screen into:
  1. **`FeatureRoute(viewModel, onNavigate...)`** — connects `collectAsStateWithLifecycle()` and `LaunchedEffect` for effects.
  2. **`FeatureScreen(state, onIntent)`** — 100% stateless, previewable, and testable with fake state.
