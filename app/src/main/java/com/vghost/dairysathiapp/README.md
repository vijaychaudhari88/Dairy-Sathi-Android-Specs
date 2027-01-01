# `com.vghost.dairysathiapp`

Root Kotlin package for the Dairy Sathi Android app.

## Entry Points
- **Interface:** `[DairySathiApp.kt:DairySathiApp]` (`Application`, `Configuration.Provider`), `[MainActivity.kt:MainActivity]` (`FragmentActivity`, `@AndroidEntryPoint`, `deepLinkUri`, `consumeDeepLink()`), `resolveEffectiveLocale()`.
- **Invariants:**
  - `DairySathiApp.onCreate` installs `StrictMode` in `BuildConfig.DEBUG` and wires `HiltWorkerFactory`.
  - `MainActivity` applies `AppLockWindowPolicy.applyRecentsPrivacy` when PIN is configured, gates UI as `lockState.isLocked` → `!effectiveOnboardingCompleted` → `BarnScaffold`, and caps lineage navigation hops via `LineageLoopGuard.resolve` (max `5`).
- **Side Effects:** Opens `DairySathiDatabase`, reads `BarnDisplayCacheProvider` (`150ms` `runBlocking` timeout), registers `ProcessLifecycleOwner` and `ThemeClockLifecycleObserver`, schedules `DailyLifecycleScheduler`, configures `FLAG_SECURE`, and calls `enableEdgeToEdge()`.

## Subpackages
- `core/` — `common/` (`AppDispatchers`, `AppResult`, `DualTimestampProvider`, `IdGenerator`, `safeDisplayNumber`), `di/` (`AppModule`, `NetworkModule` with `MODERN_TLS` + `SensitiveDataRedactor`), `i18n/` (`DateFormats`, `IndianCurrencyFormatter`, `UnicodeNormalizer`), `security/` (`KeystoreCrypto` AES-256-GCM).
- [domain/](./domain/README.md) — Pure Kotlin domain models, repositories, safety locks, and deterministic rules.
- [data/](./data/README.md) — Room v6 persistence, migrations, backups, media compression, preferences, and repository implementations.
- `services/` — WorkManager workers (`DailyBackupWorker`, `DailyLifecycleAndIntegrityWorker`, `HealthAndWithdrawalAuditWorker`, `TrashPurgeAndMaintenanceWorker`, `DriveUploadWorker` defaulting to `NoOpOfflineDriveVaultClient`), `DailyLifecycleScheduler`, and `EvpFormularyLoader`.
- `ui/` — Compose screens & ViewModels across `alerts/`, `animals/`, `applock/`, `breeding/`, `chrome/`, `health/`, `home/`, `i18n/`, `navigation/`, `onboarding/`, `search/`, `settings/`, `stubs/`, `theme/`, and `trash/`.

## Key UI Invariants
- Zero hardcoded colors outside `ui/theme/Color.kt` (verified `0` hits).
- `BarnDimens.MinTouchTarget = 60.dp`, `PrimaryCtaHeight = 72.dp`, `ZeroElevation = 0.dp`.
- `DairySathiTheme` forces `LayoutDirection.Ltr` and chains Indic/mono fonts for `₹` glyph safety.
- `NightVisionRedTintMatrix` zeros green and blue channels.
- `BarnText` renders an inline `EN` badge on English fallback strings.
