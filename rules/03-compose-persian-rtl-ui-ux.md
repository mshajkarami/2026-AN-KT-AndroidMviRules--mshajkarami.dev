# 03 — Jetpack Compose Persian RTL & Native UI/UX Rules

## 1. Persian RTL & Typography Discipline

- **Locale & Layout Direction:**
  - Wrap `Activity.attachBaseContext()` with `PersianLocaleHelper.wrapContext(newBase)` and apply RTL in `onCreate` and `onConfigurationChanged`.
  - Wrap root Compose content in `CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl)`.
  - Force `LayoutDirection.Ltr` on phone numbers, OTP codes, emails, URLs, subdomains, SKU codes, and bank/card numbers.
- **Bundled Font & Tabular Numerals (`tnum`):**
  - Bundle `Vazirmatn` (or licensed brand Persian font) locally in `res/font/` — zero remote font downloads.
  - Set `fontFeatureSettings = "tnum"` on `AppTypography` styles so prices, timers, counters, and numeric inputs never jitter horizontally.

---

## 2. Theme Integrity & Xiaomi / MIUI Force-Dark Protection

- **Brand-Agnostic Semantic Tokens:** Never hardcode raw `Color(0xFF...)` scatterings inside feature screens; consume semantic `MaterialTheme.colorScheme` or a dedicated `AppThemeTokens` object with `>= 4.5:1` WCAG AA contrast in both Light and Dark themes.
- **MIUI Force-Dark Immunity:**
  - Xiaomi/MIUI Force Dark aggressively inverts Light-mode text fields into unreadable white-on-white when OS dark mode is ON.
  - Call `ForceDarkGuard.disableForceDark(window)` in `MainActivity.onCreate()` AND `onResume()`, and sync `enableEdgeToEdge(statusBarStyle, navigationBarStyle)` + window background surface with the resolved app theme.

---

## 3. Fluid Directional RTL Motion

- **Consistent RTL Direction:**
  - Moving **Forward** (e.g., Step 1 → Step 2, Login → OTP, Tab 0 → Tab 1): new content enters from the **left** (`-width / 6`), old content exits toward the **right** (`+width / 6`).
  - Moving **Backward** (e.g., Step 3 → Step 2, Pop): new content enters from the **right** (`+width / 6`), old content exits toward the **left** (`-width / 6`).
  - Use `FastOutSlowInEasing`, `220ms` enter / `160ms` exit, and `SizeTransform(clip = false)`.
- **Reduced-Motion Compliance:** Read `Settings.Global.ANIMATOR_DURATION_SCALE`; when `<= 0f`, collapse transition durations to `0ms`.
- **Scroll Reset:** When switching segmented tabs or multi-step wizard bodies, reset `scrollState.scrollTo(0)` in `LaunchedEffect(activeStep)`.

---

## 4. Sheets, Edge-to-Edge, Keyboard & Recomposition Hygiene

- **Native Bottom Sheets:** Use Material 3 `ModalBottomSheet` (`rememberModalBottomSheetState(skipPartiallyExpanded = true)`, `RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)`, clear drag handle pill) for multi-field mobile forms instead of cramped centered `Dialog` boxes.
- **Edge-to-Edge & IME:** Call `enableEdgeToEdge()`, apply `navigationBarsPadding()` on bottom bars/sheets, and apply `imePadding()` on every scrollable form container so the soft keyboard never covers submit buttons or lower fields.
- **Mandatory 4-State Matrix:** Every async screen handles `Loading` (shimmer/skeleton), `Empty` (actionable illustration/CTA), `Error` (human Persian message + retry button), and `Success`.
- **Recomposition Hygiene:** Always pass stable `key = { it.id }` to `LazyColumn`/`LazyVerticalGrid`, memoize derived calculations with `remember`/`derivedStateOf`, and never allocate regexes or `DecimalFormat` instances directly inside `@Composable` bodies.
