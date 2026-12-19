# 01 — Clean Architecture, SOLID & Modularity Rules

## 1. Strict 3-Tier Dependency Rule

Dependencies MUST point strictly **inward**:

```text
Presentation  --->  Domain  <---  Data
```

### Package Layout (Standard Feature / Layer Structure)
```text
com.example.app/
├── core/
│   ├── mvi/              # UiState, UiIntent, UiEffect, AsyncState, BaseMviViewModel
│   └── result/           # AppResult<T> / NetworkResult<T>
├── domain/
│   ├── model/            # Pure Kotlin business models
│   ├── repository/       # Repository interfaces (contracts only)
│   ├── usecase/          # Single-responsibility interactors
│   ├── validation/       # Pure form/business validators
│   ├── motion/           # Pure RTL transition direction resolvers
│   └── utils/            # Pure formatters, calculators, reconcilers
├── data/
│   ├── remote/           # Retrofit APIs, DTOs, OkHttp interceptors
│   ├── local/            # Room DB, DAOs, Entities, DataStore, EncryptedPrefs
│   ├── mapper/           # DTO <-> Entity <-> Domain adapters (Anti-Corruption Layer)
│   ├── repository/       # Concrete repository implementations
│   └── worker/           # WorkManager background jobs
├── presentation/
│   ├── navigation/       # Type-safe @Serializable routes & NavHost
│   ├── ui/               # Stateless Compose screens, components, motion specs
│   └── viewmodel/        # MVI ViewModels & feature coordinators
└── ui/theme/             # Semantic ColorScheme, Typography (Vazirmatn + tnum), Shapes
```

### Layer Boundary Rules (Enforced by `ArchitectureRulesTest`)
1. **`domain/` MUST BE 100% PURE KOTLIN:**
   - Forbidden imports: `androidx.compose.*`, `retrofit2.*`, `okhttp3.*`, `androidx.room.*`, `android.content.*`, `android.app.*`, `android.view.*`.
   - Every Domain validator, reducer, formatter, and reconciler must run on JVM JUnit in milliseconds.
2. **`data/` OWNS ALL I/O & SCHEMA ADAPTATION:**
   - Raw backend quirks (stringified numbers, null arrays, inconsistent field names) MUST be normalized in a Mapper before crossing into Domain.
3. **`presentation/` OWNS RENDERING & USER INTENTS ONLY:**
   - `@Composable` functions MUST NEVER import Retrofit services, Room DAOs, or OkHttp clients.

---

## 2. SOLID Discipline

- **SRP:** One file, one clear reason to change. Never mix networking, image processing, form validation, and UI rendering in a single file.
- **OCP:** Model states, intents, and strategies with `sealed interface` / `enum` + pure strategy maps instead of sprawling `if/else` chains across unrelated screens.
- **DIP:** ViewModels and UseCases depend on repository interfaces, not Retrofit or Room concrete classes.

---

## 3. File Size Caps & Boy Scout Rule

| Metric | Rule |
| :--- | :--- |
| **Soft Target** | `<= 300` lines per `.kt` file |
| **Hard Cap (New Files)** | `<= 400` lines per `.kt` file |
| **Legacy Files (`> 400` LOC)** | Freeze current line count in `ArchitectureRulesTest.LEGACY_FILE_LINE_CAPS`. **Never** grow a legacy monolith — extract every new feature into a dedicated composable, validator, or coordinator first |
