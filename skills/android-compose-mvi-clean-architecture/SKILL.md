---
name: android-compose-mvi-clean-architecture
description: >-
  Use when building a new Android Kotlin + Jetpack Compose app or auditing,
  refactoring, and upgrading an existing Android app — enforces 3-tier Clean
  Architecture, strict MVI (UiState/UiIntent/UiEffect), Persian RTL Compose
  UI/UX polish (Vazirmatn + tnum, MIUI ForceDarkGuard, directional RTL motion,
  ModalBottomSheet, Edge-to-Edge), offline-safe Room sync, zero client-side
  API secrets, and Gradle architecture quality gates.
---

# Android Kotlin + Jetpack Compose MVI & Clean Architecture Constitution (v1.0)

## Overview

A two-tier, brand-agnostic engineering standard for shipping production-grade **Android Kotlin + Jetpack Compose** applications (especially Persian RTL mobile apps) with **Clean Architecture**, **MVI (Unidirectional Data Flow)**, **SOLID modularity**, and **automated Gradle quality gates**.

**Core principle:** Separate **Universal Invariants (Tier 1)** — which improve *every* Android app without breaking visual identity or existing flows — from **Greenfield Defaults (Tier 2)** — starting presets for brand-new projects that MUST NEVER force destructive rewrites on an existing live app.

> **Rules Library Repository:** `2026-AN-KT-AndroidMviRules--mshajkarami.dev` (share this GitHub URL with any AI assistant to import the full rulebooks, Kotlin MVI templates, Detekt config, and JUnit Architecture Gate into any Android repo).

---

## Mode Selection: Greenfield vs. Retrofit (READ FIRST)

Before applying rules, classify the target Android project:

| Mode | When | What to Apply |
| :--- | :--- | :--- |
| **Greenfield (New Project)** | Starting a new Android app from scratch | Apply **Tier 1 (Universal Invariants)** + **Tier 2 (Greenfield Defaults)** including `BaseMviViewModel`, Hilt/Koin DI, Detekt, and `ArchitectureRulesTest` from commit #1 |
| **Retrofit (Existing / Live App)** | Polishing, fixing, or extending a live app | Apply **Tier 1 (Universal Invariants) ONLY**. Follow the **Boy Scout Rule**: extract every *new* feature/bugfix into clean MVI/Domain modules (`<= 300–400` LOC) without breaking existing screens, brand colors, database schema, or navigation chrome |

---

## Tier 1 — Universal Invariants (Apply to ALL Android Projects)

### 1. Strict 3-Tier Clean Architecture (`Presentation -> Domain <- Data`)
- **Domain Layer (`domain/`):** Pure business models, validators, formatters, reconcilers, state reducers, UseCases, and repository interfaces.
  - **HARD RULE:** ZERO imports from `android.*` (except strictly isolated `android.graphics.Bitmap` if unavoidable — prefer `ByteArray`/URI abstraction), `androidx.*`, `retrofit2.*`, `okhttp3.*`, or `com.google.gson.*`. Must run on JVM JUnit in milliseconds.
- **Data Layer (`data/`):** Retrofit API services, OkHttp interceptors, Room DB/DAOs, DataStore/EncryptedSharedPreferences, WorkManager workers, and **DTO ↔ Domain Mappers** (Anti-Corruption Layer).
  - **HARD RULE:** Normalize inconsistent server payloads (stringified numbers, null lists, snake_case DTOs) in a dedicated Mapper before data enters Domain or Presentation.
  - **Offline Sync Reconciliation Rule:** When a remote catalog sync succeeds, prune stale locally cached `PUBLISHED` server rows that were deleted remotely (including `0`-item wipes) in chunks (`<= 500` IDs per SQLite `IN` clause), while preserving local `DRAFT`, `PENDING_PUBLISH`, and `FAILED` items.
- **Presentation Layer (`presentation/`):** Jetpack Compose UI, Navigation Compose, and MVI ViewModels.
  - **HARD RULE:** Zero Retrofit calls, zero Room DAO queries, zero hardcoded secrets, and zero complex business formulas inside `@Composable` functions.

### 2. Strict MVI (Unidirectional Data Flow)
See [mvi-blueprint.md](./references/mvi-blueprint.md) for copy-pasteable `MviContract.kt` and `BaseMviViewModel.kt`.
- **Single Immutable `UiState`:** One `@Immutable data class` per screen/feature exposed as `StateFlow<S>`. Model mutually exclusive async phases with a `sealed interface` (`Idle`, `Loading`, `Success`, `Error`) — NEVER conflicting boolean flags (`isLoading && isError`).
- **Explicit `UiIntent`:** Every user action dispatches through one `sealed interface` into `onIntent(intent)` (no sprawling 40-method God ViewModels).
- **One-Off `UiEffect`:** Snackbars, Toasts, navigation commands, share sheets, and dialogs triggered once flow through a buffered `Channel<E>` exposed via `receiveAsFlow()` — NEVER store one-off toasts inside persistent `UiState`.
- **Pure State Updates:** Update state atomically via `_state.update { ... }`; keep complex transitions in pure unit-testable reducer functions.

### 3. Modularity, SOLID & File Size Caps
- **Soft Target:** `<= 300` lines per `.kt` file.
- **Hard Cap for New Files:** `<= 400` lines per `.kt` file.
- **Boy Scout Rule on Legacy Files (`> 400` lines):** NEVER add new features directly into monolithic files. Extract the new logic into a focused helper, domain validator, reducer, coordinator, or stateless child composable first.
- **Compose State Hoisting:** Split every screen into a stateful Route (`ScreenRoute(viewModel)`) and a pure stateless Content composable (`ScreenContent(state, onIntent)`) for instant `@Preview` and UI testing.

### 4. Persian RTL & Native Compose UI/UX Polish
- **Strict RTL & Persian Locale:** Wrap `MainActivity` with `PersianLocaleHelper` and `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)`. Keep phone numbers, OTPs, emails, URLs, and bank/card numbers in `LayoutDirection.Ltr`.
- **MIUI / Xiaomi Force-Dark Immunity:** Disable OS Force Dark (`ForceDarkGuard.disableForceDark(window)`) and sync window surface/system bar icons with explicit app theme (`Light` / `Dark` / `System`) so MIUI never inverts light-mode inputs to unreadable white-on-white.
- **Tabular Numerals (`tnum`):** Set `fontFeatureSettings = "tnum"` on `Typography` styles (with bundled `Vazirmatn`) so prices, OTP timers, stock counters, and phone inputs never jitter horizontally.
- **Fluid Directional RTL Motion:**
  - Use central `RtlMotionResolver` (Domain) + `RtlMotionSpec` (Compose) so forward transitions enter from the **left** (`-width / 6`) and backward transitions enter from the **right** (`+width / 6`) with `FastOutSlowInEasing` (`220ms` enter / `160ms` exit).
  - Always respect Android's `Settings.Global.ANIMATOR_DURATION_SCALE <= 0f` (collapse duration to `0ms` when reduced motion is enabled).
  - Reset scroll position (`scrollState.scrollTo(0)`) when switching tabs or wizard steps.
- **Native Sheets & Keyboard Safety:** Prefer Material 3 `ModalBottomSheet` (`skipPartiallyExpanded = true`, top radius `28dp`, drag pill) over cramped centered dialogs for multi-field mobile forms. Always apply `enableEdgeToEdge()`, `navigationBarsPadding()`, and `imePadding()` on scrollable form containers.
- **4-State Matrix:** Every async screen handles `Loading` (skeleton/shimmer), `Empty`, `Error` (clear Persian message + retry), and `Success`.
- **Recomposition Hygiene:** Use `collectAsStateWithLifecycle()`, `remember`, `derivedStateOf`, stable `key = { it.id }` in `LazyColumn`/`LazyGrid`, and never allocate regexes/formatters directly inside Composable bodies.

### 5. Coroutines, Security & Client Handover Hygiene
- **Threading:** Network, Room, file I/O, ML/Vision, and Bitmap compression MUST run on `Dispatchers.IO` or `Dispatchers.Default`. Never block `Dispatchers.Main`; never use `GlobalScope`; always rethrow `CancellationException`.
- **Zero Client-Side AI/Backend Secrets:** NEVER bundle `GAPGPT_API_KEY`, `GEMINI_API_KEY`, `sk-*`, or XOR-masked provider keys in Kotlin source, tests, or APK/AAB binaries. Route AI calls through a server-side BFF proxy authenticated with the user's session JWT.
- **Account-Switch Isolation:** On logout or account switch, atomically wipe cached Room tables, drafts, SharedPreferences/DataStore tokens, and in-memory ViewModel state so User A's data never leaks to User B.
- **Clean Client Handover:** Keep AI files (`AGENTS.md`, `.gemini/`, `.superpowers/`, `docs/superpowers/`, `metadata.json`), local configs (`.env`, `local.properties`), and caches (`.gradle/`, `build/`, `.idea/`) strictly excluded from any client delivery archive.

### 6. TDD & Verification Gate (Definition of Done)
- **Bugfixes (TDD):** Write a failing JUnit regression test first (Red), implement the minimal clean fix (Green), then verify the full suite.
- **No Unverified Claims:** NEVER declare Android work complete without running:
  1. `.\gradlew.bat :app:testDebugUnitTest --no-daemon` (exit code `0`)
  2. `.\gradlew.bat :app:assembleDebug --no-daemon` (exit code `0`, and `:app:assembleRelease` before delivery)
- **Automated Architecture Gate:** See [android-architecture-gate.md](./references/android-architecture-gate.md) for the drop-in `ArchitectureRulesTest.kt` + `detekt.yml`.

---

## Tier 2 — Greenfield Starter Defaults (New Projects Only)

| Dimension | Greenfield Default | Valid Overrides |
| :--- | :--- | :--- |
| **UI Toolkit** | Jetpack Compose + Material 3 + Navigation Compose Type-Safe Routes (`@Serializable`) | Existing Views/Fragments during incremental migration |
| **DI** | Hilt (or Koin for KMP/CMP readiness) | Manual Service Locator on tiny micro-apps |
| **Async & State** | Kotlin Coroutines + `StateFlow` / `Channel` + `BaseMviViewModel` | Orbit MVI / Molecule if team already standardized |
| **Networking & Storage** | Retrofit + OkHttp + Kotlinx Serialization / Moshi + Room + DataStore | Ktor Client + SQLDelight for CMP/KMP |
| **Typography & Theme** | Bundled `Vazirmatn` (`fontFeatureSettings = "tnum"`), Brand-agnostic semantic `ColorScheme` | Licensed Persian font (e.g., `IRANYekanX`) |
| **Quality Gates** | JUnit4 + Coroutines Test + Turbine + `ArchitectureRulesTest` + Detekt | Konsist for large multi-module teams |

---

## Red Flags & Common Mistakes

| Mistake | Fix |
| :--- | :--- |
| Storing `snackbarMessage: String?` in `UiState` | Emit one-off events via `Channel<UiEffect>` (`receiveAsFlow()`), never persistent state |
| Using `collectAsState()` instead of `collectAsStateWithLifecycle()` | Always use lifecycle-aware collection to stop upstream flows in background |
| Leaving hardcoded or XOR-masked API keys in `SecureKeyVault` or unit tests | Route AI via BFF server proxy; scan both `src/main` and `src/test` before release |
| Merging remote sync items without pruning deleted server rows | Run a pure `SyncReconciler` to delete stale `PUBLISHED` rows absent from server response |
| Forgetting MIUI Force Dark on light-theme inputs | Apply `ForceDarkGuard.disableForceDark(window)` in `onCreate` and `onResume` |
| Dumping new features into a 1,500-line legacy screen/ViewModel | Extract a dedicated composable, validator, or coordinator (`<= 300` LOC) first |
