# Dairy Sathi — Engineering Retrospective (`retro.md`)

## Slice 1 Retrospective: MVP Foundation & Animal Master (`2026-12-04`, `master` @ `f372f66`)

### What Went Well
- **Strict TDD (`T01`–`T08`) + Phase 4/5/6 Gates:** Writing failing Robolectric + Compose + Room tests before implementation caught real integration issues early (e.g., `BottomNavHeight` `56.dp` vs `60.dp`, `Scaffold` top padding overlap, `OnboardingScreen` step indexing).
- **Pure `domain/` Boundary:** Keeping `domain/` free of `android.*`/`androidx.*`/Room/Compose imports allowed deterministic testing of biological rules (`280d`/`310d`, `<30d` cattle dehorning, `Sex.MALE` exclusion, `AlertPrioritySorter`, `Long` paise).
- **Atomic Backup & WAL Hygiene:** `PRAGMA wal_checkpoint(TRUNCATE)` before export, `PRE_ACTION` rollback snapshots, and `db.withTransaction` prevented partial restore corruption.

### Key Engineering Lessons & Ratcheted Rules
1. **Bottom Navigation Touch Target (`60.dp`):** `BarnDimens.BottomNavHeight` was originally `56.dp` in design tokens, which failed the `>= 60.dp` Barn minimum touch target proof in `BarnVisualProofTest`. Raised to `60.dp` and reconciled in `GLOSSARY.md`.
2. **Room WAL + Robolectric Coroutine Tests:** In-memory Room tests driven by ViewModel coroutines require `.allowMainThreadQueries()`, `.setQueryExecutor(Runnable::run)`, and `.setTransactionExecutor(Runnable::run)` to avoid hangs or race conditions, while production builds keep `PRAGMA foreign_keys = ON` + `JournalMode.WRITE_AHEAD_LOGGING`.
3. **Indic Abugida `@Fts4` Search:** Gujarati/Devanagari Latin transliterations omit inherent `a` schwas (`gauri` vs `gori`, `kankrej` vs `knkrj`). Expanding query terms with consonant skeletons + bounded prefix Levenshtein (`<= 200` candidates) keeps offline search `< 50ms` across `1,500+` rows.
4. **Crash-Safe `ON_STOP` Draft Flushing:** `AnimalFormViewModel` flushes `form_drafts` inside `withContext(NonCancellable)` on `ON_STOP` / `onCleared()` so backgrounding or process death never drops unsaved barn entries.
5. **Screen `CoroutineScope` Disposal:** Route-scoped ViewModels (`HomeViewModel`, `AnimalDetailViewModel`, `SettingsViewModel`) must expose `close()` and cancel their `SupervisorJob` via `DisposableEffect` in `MainActivity.kt` when leaving a route.
