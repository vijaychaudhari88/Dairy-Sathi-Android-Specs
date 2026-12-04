# T04: `02:00 AM` `WorkManager` Lifecycle Clock, 8-Category Integrity Audit & `730d` Archival

**Prerequisites:** `T02`, `T03`
**Contracts:** [slice-02-contracts.md §3](../../designs/slice-02-contracts.md#3-services-workmanager-workers)

## Target Files
- `app/src/main/java/com/vghost/dairysathiapp/services/DailyLifeClockAndIntegrityWorker.kt`
- `app/src/main/java/com/vghost/dairysathiapp/services/WorkScheduler.kt`
- `app/src/test/java/com/vghost/dairysathiapp/services/DailyLifeClockWorkerTest.kt`

## Formal Invariants & Verification
- Scheduled daily at `02:00 AM` local flex + triggered on foreground launch if `nowUtcMs - lastDailyClockRunUtcMs > 24h`.
- Chunks catch-up persistence into `50`-row `db.withTransaction` batches with `yield()` between chunks so foreground writes stay `< 10ms`.
- Persists `age_group`, `48m` nulliparous Heifer advisories (`farm_activities`), Day-8 `RECENTLY_CALVED` expiry, Day-8 `is_grandfathered = 1` ratchet, Day-60 `OPEN` promotion, Barren watchlist scans (`365d`/`730d`), 8-category `data_integrity_log` scan, `>30d` Trash purge, and `730d` cold archive migration (exempting `animals`, Dams/Sires, and `financial_transactions`).
