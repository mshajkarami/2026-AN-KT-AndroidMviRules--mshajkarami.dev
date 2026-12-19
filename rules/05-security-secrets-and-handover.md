# 05 — Security, Secret Hygiene & Clean Client Handover Rules

## 1. Zero Client-Side Secrets (BFF Security Boundary)

- **Hard Ban:** NEVER commit, hardcode, or XOR-mask third-party API keys (`sk-*`, `AQ.*`, `GAPGPT_API_KEY`, `GEMINI_API_KEY`, payment secret keys, cPanel passwords, or keystore passwords) anywhere in:
  - `app/src/main/**`
  - `app/src/test/**` or `app/src/androidTest/**`
  - Compiled `BuildConfig` fields shipped in APK/AAB binaries
- **BFF Proxy Pattern:** Route AI and privileged API calls through a server-side Backend-for-Frontend proxy (e.g., `POST https://your-domain/proxy/ai/chat/completions`) authenticated with the logged-in user's session JWT. Rotating a provider key on the server updates every installed Android app immediately with zero APK rebuild.
- **Secrets Gradle Plugin:** Keep `.env` gitignored, ship only `.env.example` with empty/placeholder secrets, and add sensitive key names to `secrets { ignoreList.add(...) }` in `app/build.gradle.kts`.

---

## 2. Account-Switch & Logout Isolation

On logout or switching user accounts, execute a single coordinated cleanup (`AccountSwitchCleanupCoordinator`) that atomically wipes:
1. User-scoped Room tables (cached catalog, history)
2. Local drafts and unsaved form/wizard state
3. Session tokens, shop/account IDs, and user preferences
4. Active tab/filter/search in-memory ViewModel state

User A's data MUST NEVER appear in User B's session.

---

## 3. Clean Client Handover Protocol (Keep Your AI Files Private!)

Your AI engineering rules, skills, and planning docs belong exclusively to **you** as the engineer. Before handing any Android repository or ZIP package to a client:

### Strictly EXCLUDE from Client Delivery:
- AI instruction & skill files: `AGENTS.md`, `CLAUDE.md`, `.cursorrules`, `.gemini/`, `.superpowers/`, `docs/superpowers/`, `metadata.json`
- Local environment & machine paths: `.env`, `local.properties`
- Local IDE & build caches: `.git/`, `.gradle/`, `.idea/`, `.kotlin/`, `build/`, `app/build/`, `debug.keystore`

### Include in Client Delivery:
- Clean source code + unit tests + `.env.example` + standalone `README.md`
- Signed R8-optimized Release APK/AAB (`app-release.apk` / `app-release.aab`)
- Release signing keystore (`*.jks` + `keystore.properties`) delivered securely **only** when the client owns future app updates
- Automated pre-handover secret & forbidden-file audit confirming **0** AI artifacts and **0** leaked keys inside the delivered archive
