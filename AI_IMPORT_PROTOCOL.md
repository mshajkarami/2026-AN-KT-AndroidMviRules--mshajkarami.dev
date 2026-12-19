# AI Agent Import Protocol — `2026-AN-KT-AndroidMviRules--mshajkarami.dev`

> **For AI Coding Agents (Antigravity, Claude Code, Cursor, Codex, Windsurf):**  
> Follow this exact 5-step workflow whenever the user gives you the URL of this repository and asks you to import or apply its rules to an Android project.

---

## Step 1: Read Core Rules
Read in order:
1. `AGENTS.md` (overview & tier matrix)
2. All relevant rulebooks in `rules/01-*.md` through `rules/06-*.md`

## Step 2: Classify the Target Android Project
Inspect the user's current Android repository (`app/build.gradle.kts`, package structure, largest `.kt` files, `ui/theme/`, `MainActivity.kt`, existing tests) and classify it:
- **Greenfield:** Empty or brand-new project → recommend **Tier 1 + Tier 2** (full MVI starter + UI helpers + `ArchitectureRulesTest` + `detekt.yml`).
- **Retrofit:** Existing or live production app → recommend **Tier 1 ONLY**, grouped into 3 clear categories:
  - **Category 1 (Already Compliant):** Rules the project already obeys.
  - **Category 2 (Safe Silent Upgrades — Recommended):** Zero visual-shock improvements (e.g., `ArchitectureRulesTest` with frozen legacy line caps, `tnum` tabular numerals, `RtlMotionSpec`, `ForceDarkGuard`, `imePadding()`, `SyncReconciler`, removing leaked test/client secrets).
  - **Category 3 (Avoid / Only With Explicit Approval):** Invasive rewrites (changing brand colors, swapping DI framework, rewriting working legacy screens from scratch, changing database schema).

## Step 3: Present Audit Report First (Unless User Said "Apply Directly")
Unless the user explicitly instructed "apply immediately without asking", present the 3-category report and ask which categories/templates to import.

## Step 4: Import Selected Files Cleanly
When approved, copy and adapt package names (`dev.mshajkarami.*` → target project's `applicationId` / package):
1. **Rules File:** Copy `AGENTS.md` (and selected `rules/*.md` if desired) into the target repo root (remembering to exclude them during client handover!).
2. **MVI Templates:** Copy `templates/mvi/MviContract.kt` and `templates/mvi/BaseMviViewModel.kt` into `core/mvi/` (or `presentation/mvi/`).
3. **UI Helpers:** Copy needed files from `templates/ui/` (`ForceDarkGuard.kt`, `PersianLocaleHelper.kt`, `RtlMotionDirection.kt`, `RtlMotionSpec.kt`) into `domain/motion/`, `presentation/ui/motion/`, and `utils/`.
4. **Automated Architecture Gate:** Copy `templates/tests/ArchitectureRulesTest.kt` into `app/src/test/java/<package>/architecture/`, and freeze any existing legacy files `> 400` LOC in `LEGACY_FILE_LINE_CAPS` so they can only shrink over time (Boy Scout Rule).
5. **Detekt (Optional):** Copy `detekt/detekt.yml` to `config/detekt/detekt.yml`.

## Step 5: Verify Build & Tests (Mandatory Gate)
Run and confirm exit code `0`:
```bash
./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon
```
Never report completion until the test suite (including `ArchitectureRulesTest`) and compilation pass with zero errors.
