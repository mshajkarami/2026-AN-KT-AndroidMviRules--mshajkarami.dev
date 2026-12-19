# 04 — Data Layer, Networking & Offline-First Sync Rules

## 1. Repository Single Source of Truth (SSOT)

- Each domain aggregate has one Repository (`AuthRepository`, `CatalogRepository`, `SettingsRepository`, etc.).
- Repositories expose reactive `Flow<T>` streams backed by local persistence (Room / DataStore) and refresh asynchronously from remote Retrofit APIs.
- Presentation NEVER inspects raw HTTP codes, Gson/Moshi DTOs, or Room `@Entity` classes directly.

---

## 2. Anti-Corruption Layer (DTO ↔ Domain Mappers)

- Keep all server payload parsing quirks inside `data/mapper/`:
  - Stringified numbers (`"125000"` vs `125000`)
  - Mixed array/object JSON shapes
  - Persian/Arabic digit normalization (`۰-۹` / `٠-٩` → `0-9`)
  - Missing/null optional fields with safe defaults
- If the backend changes a field name, only **one** Mapper file should change.

---

## 3. Authoritative Remote Sync & Stale-Cache Reconciliation

Whenever a full catalog/list sync from the server succeeds:
1. **Upsert** all remote items while preserving non-authoritative local enrichments (e.g., cached local thumbnail paths).
2. **Reconcile & Prune Deleted Remote Items:** Compare locally cached `PUBLISHED` server rows against the returned remote ID set using a pure domain reconciler. Delete any cached `PUBLISHED` row (plus its disk cache files) that no longer exists on the server — **including when the server returns an empty list (`0` items)**!
3. **Preserve Local-Only Work:** NEVER prune local `DRAFT`, `PENDING_PUBLISH`, or `FAILED` rows during remote sync.
4. **SQLite Bind-Param Safety:** Chunk bulk `DELETE ... WHERE id IN (:ids)` calls in batches of `<= 500` IDs to stay well below SQLite's `999` bind parameter limit.

---

## 4. Coroutines & Threading Discipline

- Run all Retrofit, Room, disk I/O, JSON parsing, ML, and Bitmap operations on `Dispatchers.IO` or `Dispatchers.Default`.
- **NEVER** call `Thread.sleep()` or blocking I/O on `Dispatchers.Main`.
- **NEVER** use `GlobalScope` — scope work to `viewModelScope`, `lifecycleScope`, or `WorkManager`.
- **NEVER** swallow `CancellationException` in `catch (e: Exception)` blocks: always catch `CancellationException` first and rethrow it (`catch (e: CancellationException) { throw e }`).
- Wrap external calls in a typed `NetworkResult<T>` (`Success` / `Error(message, cause)`), mapping low-level socket/HTTP errors to calm, actionable Persian user messages.
