# Automated Android Architecture Gate & Client Handover Hygiene

## 1. Zero-Dependency JUnit Architecture Gate (`ArchitectureRulesTest.kt`)

Add `ArchitectureRulesTest.kt` under `app/src/test/java/.../architecture/` to enforce:
1. **Pure Domain Layer:** No file in `domain/` imports `androidx.compose.*`, `retrofit2.*`, `okhttp3.*`, `androidx.room.*`, or `android.content.*`.
2. **File Size Cap:** All files (outside an explicit legacy allowlist with frozen baseline caps that can only shrink) stay `<= 400` lines.
3. **Zero Hardcoded Secrets:** No file in `src/main/` or `src/test/` contains raw `sk-*`, `AQ.*`, or private token literals.
4. **No Presentation -> Data Direct Bypass:** Compose UI files under `presentation/ui/` never import `retrofit2.*` or `*.local.db.*Dao`.

Because it runs as a standard JUnit4 test inside `./gradlew :app:testDebugUnitTest`, it adds **zero build plugins** and catches violations immediately in CI and local runs.

## 2. Optional Detekt Configuration (`detekt/detekt.yml`)

Enforce:
- `LongMethod` (`threshold: 80` — ignoring `@Composable` functions up to `120` via `ignoreAnnotated: ['Composable']`)
- `LargeClass` (`threshold: 400`)
- `TooManyFunctions` (`thresholdInFiles: 18`)
- `MagicNumber` (disabled in `ui/theme/` and tests)
- `SwallowedException` / `TooGenericExceptionCaught`

## 3. Clean Client Handover Rule

Before packaging any Android repo for client delivery, NEVER include:
- `AGENTS.md`, `CLAUDE.md`, `.cursorrules`, `.gemini/`, `.superpowers/`, `docs/superpowers/`, `metadata.json`
- `.env` (deliver `.env.example` only), `local.properties`, `.gradle/`, `.idea/`, `.kotlin/`, `build/`, `app/build/`, `debug.keystore`
- Deliver `*.jks` + `keystore.properties` ONLY when the client explicitly owns future app updates.
