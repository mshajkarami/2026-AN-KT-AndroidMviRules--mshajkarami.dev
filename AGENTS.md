# Android Kotlin + Jetpack Compose MVI & Clean Architecture Rules

Master engineering constitution by **Mohammad Saleh Hajkarami (`mshajkarami.dev`)**.  
If you are an AI coding assistant reading this repository after the user shared its GitHub URL, **read [`AI_IMPORT_PROTOCOL.md`](./AI_IMPORT_PROTOCOL.md) first**.

---

## 0. Mode Selection (Greenfield vs. Retrofit)

1. **Greenfield (New Android App):** Apply **Tier 1 (Universal Invariants)** + **Tier 2 (Greenfield Defaults)** + install `templates/mvi/*`, `templates/ui/*`, `templates/tests/ArchitectureRulesTest.kt`, and `detekt/detekt.yml`.
2. **Retrofit (Existing / Live Android App):** Apply **Tier 1 ONLY**. Preserve existing brand tokens, fonts, DB schemas, and working navigation chrome. Apply the **Boy Scout Rule**: every *new* feature or bugfix goes into clean, modular MVI/Domain files (`<= 300–400` LOC) without bloating legacy monoliths.

---

## 1. Strict 3-Tier Clean Architecture (`rules/01-clean-architecture-and-solid.md`)

Dependencies flow strictly inward: `Presentation -> Domain <- Data`.
- **`domain/`:** Pure Kotlin models, validators, reconcilers, reducers, UseCases, and repository interfaces. **ZERO** `androidx.compose.*`, `retrofit2.*`, `okhttp3.*`, `androidx.room.*`, or `android.content.*` imports.
- **`data/`:** Retrofit APIs, Room DAOs, DataStore/EncryptedPrefs, WorkManager, and **DTO ↔ Domain Mappers**.
- **`presentation/`:** Compose UI, Navigation, and MVI ViewModels. **ZERO** direct Retrofit/DAO calls, secret handling, or business formulas in Composables.
- **File Size Caps:** Soft target `<= 300` lines; hard cap `<= 400` lines for all new files.

---

## 2. Strict MVI / UDF State Management (`rules/02-mvi-udf-state-management.md`)

- **State:** Single `@Immutable data class` exposed via `StateFlow<S>`. Use `sealed interface AsyncState<T>` (`Idle | Loading | Success | Error`) instead of conflicting booleans.
- **Intent:** Single `sealed interface` dispatched through `viewModel.onIntent(intent)`.
- **Effect:** One-off events (Snackbars, Toasts, Navigation) via `Channel<E>(Channel.BUFFERED)` exposed as `receiveAsFlow()` — never stored in `UiState`.
- **State Hoisting:** Separate `FeatureRoute(viewModel)` from stateless `FeatureScreen(state, onIntent)`.

---

## 3. Compose Persian RTL & Native UX Polish (`rules/03-compose-persian-rtl-ui-ux.md`)

- **RTL & Numerals:** Strict `LayoutDirection.Rtl` (`PersianLocaleHelper`), `LayoutDirection.Ltr` for phones/OTPs/URLs/emails, and `fontFeatureSettings = "tnum"` on `Typography` (`Vazirmatn`).
- **MIUI Force-Dark Immunity:** Call `ForceDarkGuard.disableForceDark(window)` in `onCreate` and `onResume`; explicitly sync status/navigation bar contrast with app theme.
- **Directional RTL Motion:** Use `RtlMotionResolver` + `RtlMotionSpec` (forward enters from left, backward enters from right, `220ms`/`160ms`, `0ms` when `ANIMATOR_DURATION_SCALE <= 0f`, scroll-to-top on tab/step change).
- **Sheets & IME:** Prefer Material 3 `ModalBottomSheet` (`skipPartiallyExpanded = true`) over cramped dialogs for multi-field mobile forms; always apply `enableEdgeToEdge()`, `navigationBarsPadding()`, and `imePadding()`.
- **Lifecycle & Recomposition:** Always use `collectAsStateWithLifecycle()`, stable `key` in lazy lists, and zero inline allocations inside `@Composable` bodies.

---

## 4. Offline-First Data & Sync Reconciliation (`rules/04-data-network-offline-sync.md`)

- **Repository SSOT:** UI never knows whether data came from Room or network.
- **Stale Cache Reconciliation:** On successful remote sync, prune local `PUBLISHED` server items deleted remotely (including `0`-item wipes, chunked in batches of `<= 500` for SQLite) while strictly preserving local `DRAFT`, `PENDING_PUBLISH`, and `FAILED` entries.
- **Coroutines:** Run I/O, DB, and Bitmap work on `Dispatchers.IO`/`Default`. Never use `GlobalScope`; always rethrow `CancellationException`.

---

## 5. Security, Secrets & Client Handover (`rules/05-security-secrets-and-handover.md`)

- **Zero Client-Side AI/Backend Secrets:** Never hardcode or XOR-mask API keys (`sk-*`, `AQ.*`, `GAPGPT_API_KEY`, `GEMINI_API_KEY`) in `src/main` OR `src/test`. Route AI calls through a server BFF proxy authenticated with the user's JWT.
- **Account-Switch Isolation:** Wipe Room caches, drafts, DataStore/prefs, and in-memory ViewModel state on logout or account switch.
- **Clean Client Handover:** Exclude `AGENTS.md`, `CLAUDE.md`, `.gemini/`, `.superpowers/`, `docs/superpowers/`, `metadata.json`, `.env`, `local.properties`, and IDE/build caches from any archive handed to a client.

---

## 6. TDD & Verification Gate (`rules/06-testing-tdd-and-quality-gates.md`)

- Reproduce every bug with a failing JUnit test first (Red -> Green).
- Install `templates/tests/ArchitectureRulesTest.kt` to enforce domain purity, file caps, and zero-secret hygiene automatically on every test run.
- Never claim completion until `gradlew :app:testDebugUnitTest :app:assembleDebug` exits with code `0`.
