# 06 — Testing, TDD & Automated Quality Gates

## 1. TDD Workflow for Every Bugfix & Business Rule

1. **Red:** Write a focused JUnit4 test reproducing the exact bug or specifying the new domain behavior. Run it and verify it fails for the right reason.
2. **Green:** Implement the minimal, clean fix in Domain/Data/Presentation.
3. **Refactor & Verify:** Clean up naming/duplication and run the entire test suite to verify zero regressions.

---

## 2. What Must Always Have Unit Tests

- **Domain Validators & Formatters:** 100% branch coverage (empty inputs, Persian digits, boundary lengths, invalid formats).
- **MVI Reducers & ViewModels:** Verify `onIntent(intent)` produces the exact expected `UiState` transitions and `UiEffect` emissions (using `kotlinx-coroutines-test` / Turbine).
- **Sync Reconcilers & Mappers:** Verify partial updates, `0`-item remote wipes, draft preservation, and malformed server payload tolerance.
- **Security Invariants:** Verify `SecureKeyVault` / `Config` bundle zero hardcoded API keys and route to the expected BFF proxy URL.

---

## 3. Automated Architecture Gate (`ArchitectureRulesTest.kt`)

Copy `templates/tests/ArchitectureRulesTest.kt` into `app/src/test/java/<package>/architecture/`. On every `./gradlew :app:testDebugUnitTest` run, it automatically enforces:
1. **Pure Domain Layer:** Fails if any file under `domain/` imports `androidx.compose.*`, `retrofit2.*`, `okhttp3.*`, `androidx.room.*`, or `android.content.*`.
2. **UI Isolation:** Fails if any file under `presentation/ui/` imports `retrofit2.*` or `*.local.db.*Dao`.
3. **File Size Cap (`<= 400` LOC):** Fails if any new Kotlin file exceeds `400` lines (existing legacy monoliths are pinned in `LEGACY_FILE_LINE_CAPS` so they can never grow).
4. **Zero Hardcoded Secrets:** Fails if any `.kt` file in `src/main/` or `src/test/` matches raw provider key patterns (`sk-*`, `AQ.*`, etc.).

---

## 4. Definition of Done (Verification Gate)

Never declare an Android task complete without running and observing exit code **`0`** on:
```bash
./gradlew :app:testDebugUnitTest --no-daemon
./gradlew :app:assembleDebug --no-daemon
```
And before any client release or handover:
```bash
./gradlew :app:assembleRelease --no-daemon
```
