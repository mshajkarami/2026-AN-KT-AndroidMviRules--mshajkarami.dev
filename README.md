# 🚀 **AndroidMviRules**
> **Android Architecture Constitution, MVI Blueprints & AI-Importable Rule Library | Kotlin & Jetpack Compose**  
> _by [mshajkarami.dev](https://mshajkarami.dev)_

---

## 🧠 Overview

**AndroidMviRules** is a standalone, AI-ready engineering library and rulebook for building production-grade **Android Kotlin + Jetpack Compose** applications with strict **Clean Architecture**, **MVI (Unidirectional Data Flow)**, **Persian RTL UI/UX polish**, **offline-safe Room synchronization**, **zero client-side secret leakage**, and **automated Gradle quality gates**.

It is specifically engineered for **AI-assisted development**: drop this repository's GitHub URL into any AI coding agent (Antigravity, Claude Code, Cursor, Codex, Windsurf) and instruct it to read `AI_IMPORT_PROTOCOL.md` — the agent will automatically audit your Android project (Greenfield vs. Retrofit), import the exact rulebook, install the MVI starter templates, and wire the automated JUnit Architecture Gate without disrupting your existing brand or live users.

---

## 🤖 Instant AI Import (Copy-Paste Prompt)

Give this prompt + repository link to any AI assistant inside your Android project:

```text
قوانین این ریپوزیتوری را از روی فایل AI_IMPORT_PROTOCOL.md و AGENTS.md دریافت کن،
پروژه اندروید فعلی را در حالت Greenfield یا Retrofit بررسی کن و قبل از هر تغییر،
گزارش بده کدام قوانین قابل اعمال هستند و کدام فایل‌ها (تمپلیت MVI / گیت معماری) باید ایمپورت شوند:
https://github.com/mshajkarami/2026-AN-KT-AndroidMviRules--mshajkarami.dev
```

Or import directly via CLI inside any Android repository:
- **Windows (PowerShell):**
  ```powershell
  .\scripts\import-rules.ps1 -TargetProject "D:\Path\To\MyAndroidApp" -BasePackage "com.example.myapp"
  ```
- **macOS / Linux (Bash):**
  ```bash
  ./scripts/import-rules.sh /path/to/MyAndroidApp com.example.myapp
  ```

---

## ⚙️ Tech Stack & Standards

| Category | Standard / Tooling |
| :--- | :--- |
| **Language** | Kotlin 2.x + Coroutines + Flow |
| **UI Framework** | Jetpack Compose + Material 3 + Navigation Compose (Type-Safe Routes) |
| **Architecture** | 3-Tier Clean Architecture (`Presentation -> Domain <- Data`) + Strict MVI |
| **Localization & UI** | Persian RTL (`fa-IR`), `Vazirmatn` + `tabular-nums`, MIUI `ForceDarkGuard`, Directional RTL Motion |
| **Quality Gates** | Zero-Dependency JUnit `ArchitectureRulesTest` + Preconfigured `detekt.yml` |
| **AI Interoperability** | `AGENTS.md` + `AI_IMPORT_PROTOCOL.md` + Antigravity Global Skill |

---

## 💡 Key Features

- ✅ **Two-Tier Mode Selection (Greenfield vs. Retrofit):** Safely audits existing live apps without overwriting brand colors, fonts, or breaking production flows.
- ⚡ **Canonical MVI Boilerplate:** Drop-in `MviContract.kt` (`UiState`, `UiIntent`, `UiEffect`, `AsyncState`) and `BaseMviViewModel.kt`.
- 🎨 **Battle-Tested Persian RTL Compose Polish:** MIUI Force-Dark immunity (`ForceDarkGuard`), RTL directional transitions (`RtlMotionSpec`) honoring `ANIMATOR_DURATION_SCALE`, `tnum` tabular numerals, and native Material 3 `ModalBottomSheet` patterns.
- 🔒 **Zero-Secret BFF Security & Clean Client Handover:** Bans hardcoded/masked API keys in both `src/main` and `src/test`, enforces account-switch data wipes, and includes a strict handover checklist so AI rule files stay yours and never leak to clients.
- 🧩 **Automated Gradle Architecture Gate:** Drop-in `ArchitectureRulesTest.kt` fails `./gradlew test` if `domain/` imports Android/Retrofit/Room, if new files exceed 400 LOC, or if a raw API key enters the codebase.

---

## 📂 Project Structure

```text
2026-AN-KT-AndroidMviRules--mshajkarami.dev/
├── README.md                                  # Brand overview & AI Quick-Import Prompt
├── LICENSE                                    # mshajkarami.dev License v1.0
├── AGENTS.md                                  # Master concise AI entrypoint (Tier 1 & Tier 2)
├── AI_IMPORT_PROTOCOL.md                      # Step-by-step AI ingestion & retrofit audit guide
├── rules/
│   ├── 01-clean-architecture-and-solid.md     # Dependency rule, pure domain, SOLID, LOC caps
│   ├── 02-mvi-udf-state-management.md         # UiState, UiIntent, UiEffect, Reducer, Flow hygiene
│   ├── 03-compose-persian-rtl-ui-ux.md        # Material 3 RTL, tnum, MIUI ForceDark, RTL motion
│   ├── 04-data-network-offline-sync.md        # Repository SSOT, mappers, stale-cache reconciliation
│   ├── 05-security-secrets-and-handover.md    # BFF AI proxy, zero APK secrets, clean handover
│   └── 06-testing-tdd-and-quality-gates.md    # TDD workflow, Architecture Gate, Detekt, DoD
├── templates/
│   ├── mvi/
│   │   ├── MviContract.kt
│   │   └── BaseMviViewModel.kt
│   ├── ui/
│   │   ├── ForceDarkGuard.kt
│   │   ├── PersianLocaleHelper.kt
│   │   ├── RtlMotionDirection.kt
│   │   └── RtlMotionSpec.kt
│   └── tests/
│       └── ArchitectureRulesTest.kt
├── detekt/
│   └── detekt.yml                             # Ready-to-use Detekt ruleset for Compose + Clean Arch
├── scripts/
│   ├── import-rules.ps1                       # Windows importer into any Android project
│   └── import-rules.sh                        # macOS/Linux importer into any Android project
└── skills/
    └── android-compose-mvi-clean-architecture/
        └── SKILL.md                           # Global AI agent skill mirror
```

---

## 🌐 Live Source & Companion Ecosystem

- **Repository:** https://github.com/mshajkarami/2026-AN-KT-AndroidMviRules--mshajkarami.dev
- **Companion Web/PWA Starter:** https://github.com/mshajkarami/2026-FE-TS-PersianPwaStarter--mshajkarami.dev

---

## 🧩 Implementation Highlights

| Dimension | Guarantee |
| :--- | :--- |
| **Architecture Purity** | Automated JUnit gate checks `domain/` has zero `android.*` / `androidx.*` / `retrofit2.*` imports |
| **State Predictability** | Single `@Immutable` `StateFlow`, single `onIntent(I)` entrypoint, buffered `Channel<E>` for effects |
| **RTL & Device Compatibility** | Verified against Xiaomi/MIUI Force Dark, Edge-to-Edge IME overlap, and system reduced-motion settings |
| **Code Modularity** | `<= 300` LOC soft target, `<= 400` LOC hard cap for all new Kotlin files, Boy Scout Rule for legacy code |
| **Security & Delivery** | Automated regex scan for leaked keys + strict separation of AI rules from client handover packages |

---

## 🧱 Future Improvements

- [ ] Add Compose Multiplatform (CMP) + Ktor + Koin variant templates
- [ ] Add GitHub Actions CI workflow template (`testDebugUnitTest` + `detekt` + `assembleDebug`)
- [ ] Add Turbine + MockK MVI ViewModel unit test template

---

## 👨‍💻 About the Developer

**Mohammad Saleh Hajkarami** — _Mobile & Multiplatform Engineer_  
📍 Isfahan, Iran  
💻 Specializing in Kotlin & Compose Multiplatform (CMP) • Ktor • On-Device AI  
🚀 Founder of **[mshajkarami.dev](https://mshajkarami.dev)**  
🐙 [GitHub Profile](https://github.com/mshajkarami) • 💼 [LinkedIn](https://linkedin.com/in/mshajkarami)

> Passionate about building robust, scalable architectures and production-grade cross-platform systems.

---

## 🪄 License

Released under the **[mshajkarami.dev License (v1.0)](./LICENSE)**.  
Based on software by Mohammad Saleh Hajkarami (`mshajkarami.dev`).

> _“Code is temporary, but structure is forever.”_  
> — **mshajkarami.dev**
