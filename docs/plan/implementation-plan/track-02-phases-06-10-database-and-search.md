# Track 02 — Room SQLite Schema v3.5.0, Migrations, FTS5 & DAOs (Phases 06–10 · Steps 031–060)

> **Master Plan:** [Implementation Plan Index](README.md) · **Previous:** [← Track 01](track-01-phases-01-05-foundation-and-design.md) · **Next:** [Track 03: DataStore, Domain Math, FSMs & Repositories →](track-03-phases-11-15-data-and-domain-core.md)  
> **Architecture Layers (`2.4`):** Layer 3 · **Specs Covered:** `1.5` (`ADR-02`, `ADR-03`, `ADR-04`), `2.6`, `3.1`–`3.7`, `4.6` (archive tables)  
> **Exit Milestone:** Complete Room SQLite `v3.5.0` database (`WAL` mode + optional SQLCipher hook), 21 baseline + all `v3.3–v3.5` module/queue/cache entities, 20 compound `@Index` definitions, sequential `v1.0.0→v3.5.0` migration chain with rollback safety, SQLite **FTS5** cross-script search + Levenshtein `>=0.82` dedup, all DAOs, and `query_cache` TTL engine passing in-memory Room tests.

---

## Phase 06 — Common Sync Mixin, `ByosMediaObject` & Core Entities (Tables 1–10)

- **Track:** 02 · **Layer:** Layer 3 · **Depends On:** Phase 01, Phase 03 · **Unlocks:** Phases 07–08  
- **Parallelizable With:** Phase 04, Phase 05 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`3.1`](../../prd/03-database-schema/3.1-naming-common-fields-id-conventions.md), [`3.3`](../../prd/03-database-schema/3.3-core-entity-tables-21-baseline-tables.md), [`3.5`](../../prd/03-database-schema/3.5-byosmediaobject-embedded-descriptor-v3-5-0.md)  
- **Primary Packages:** `data/local/entity/`, `data/local/converter/`

**Objective:** Model exact `snake_case` Room `@Entity` definitions for the reusable sync/audit mixin, `ByosMediaObject`, Room `TypeConverters`, and baseline operational Tables `1–10` (`farmers` through `health_records`), locking down enum fidelity and `v3.5.0` additions (`Anthrax`, `Oxfendazole`, `Bolus`, `transition_diet_started_at`, `is_close_up_anomaly`, `earliest_rebreed_date`, `economic_flag`, `lactation_type`, `consecutive_ai_failures`, `quarantine_flag`).

### Steps 031–036

- **Step 031 — Implement `SyncAuditMixin` (`@Embedded`), `ByosMediaObject` & `RoomTypeConverters`**
  - **Action:** Create `@Embedded` data class `SyncAuditMeta` matching `3.1` (`farmer_id`, `created_at`, `updated_at`, `user_recorded_at`, `server_normalized_at`, `timestamp_confidence`, `device_last_modified`, `firebase_synced`, `sync_status` enum `Synced|Pending|Conflict|excluded`, `is_deleted`, `deleted_at`, `is_mock_data`, `skip_sync`, `schema_version = "3.5.0"`). Create `ByosMediaObject` (`3.5`: `provider`, `driveFileId`, `microThumbnail`, `isLocallyAvailable`, `localCacheKey`, `lastAccessedAt`, `fileSizeBytes`, `mimeType`). Build `RoomTypeConverters` (Kotlinx Serialization JSON converters for `List<String>`, `List<ByosMediaObject>`, enums stored as canonical strings).
  - **Target Path(s):** `data/local/entity/common/SyncAuditMeta.kt`, `data/local/entity/common/ByosMediaObject.kt`, `data/local/converter/RoomTypeConverters.kt`
  - **Depends On:** Step 013, Step 014
  - **Acceptance Check:** Unit test round-trips `ByosMediaObject` lists, `sync_status = "excluded"`, and `List<String>` through converters with zero data loss.

- **Step 032 — Create `FarmerEntity` (Table 1: `farmers`) & `AnimalEntity` (Table 2: `animals`)**
  - **Action:** Map every column from `3.3` §1–2 verbatim: `farmers` (`farmer_id` PK, unique `phone`/`email`, `farm_name`, `district`, `state="Gujarat"`, `country="India"`, `total_animals`, `cooperative_member`, `cooperative_name`, `preferred_language`, `timezone="Asia/Kolkata"`, `server_time_offset`, `ai_disclaimer_accepted`, `financial_ai_consent`, `byos_drive_enabled`, `byos_folder_id`). `animals` (`animal_id` PK, `name`, unique `tag_number` across active+archived, `short_code`, `rfid_uid`, `previous_tags`, `species`, `breed`, `gender`, `date_of_birth`, `dob_source`, `age_group`, `date_of_entry`, `how_acquired`, `grace_period_ends_at`, `is_grandfathered`, `purchase_price`, `current_weight_kg`, `weight_last_recorded`, `latest_bcs`, `color_markings`, `mother_id`, `father_id`, `status`, `status_change_date`, `status_change_reason`, `production_stage`, `reproductive_status`, `is_milking`, `days_in_milk`, `group_assignment`, `shed_id`, `notes`, `photo: ByosMediaObject?`, `manual_lactation_override`, `lactation_override_source`, `lactation_override_confidence`, `total_calvings`, `lactation_number`, `current_lactation_start_date`, `last_*_date`, `summary_last_updated`, `transition_diet_started_at`, `earliest_rebreed_date`, `economic_flag`, `lactation_type`, `consecutive_ai_failures`, `quarantine_flag`). Add `@ForeignKey` on `farmer_id` (`RESTRICT` delete to guard orphan loss).
  - **Target Path(s):** `data/local/entity/FarmerEntity.kt`, `data/local/entity/AnimalEntity.kt`, `data/local/entity/AnimalGroupMappingEntity.kt`
  - **Depends On:** Step 031
  - **Acceptance Check:** Also include `animal_group_mappings` join table (`5.1` Custom Groups); Room compiles both tables with `tag_number` uniqueness constraint.

- **Step 033 — Create Breeding Entities (Tables 3–6: `heat_records`, `ai_records`, `pregnancy_tests`, `calving_records`)**
  - **Action:** Map `3.3` §3–6 verbatim: `HeatRecordEntity` (`symptoms_observed`, `intensity`, `entry_method`, `is_auto_generated`, `generated_from_ai_id`), `AiRecordEntity` (`bull_type`, `semen_item_id`, `semen_batch_number`, `is_sexed_semen`, `semen_quality`, `ai_technician`, `cost`, `pd_test_scheduled`, `pd_test_date`, `pd_test_result`, `pd_result_method`, `outcome`, `is_successful`, `expected_calving_date`, `heat_record_missing`, `auto_generated_heat_id`, `linked_transaction_id`), `PregnancyTestEntity` (`days_post_ai`, `result`, `veterinarian`, `cost`, `expected_calving_date`), `CalvingRecordEntity` (`calving_type`, `calving_ease_level`, `calving_ease_label`, `calf_gender`, `calf_status`, `calf_name`, `calf_tag_number`, `calf_weight_kg`, `calf_health`, `complications_during_calving`, `colostrum_*`, `placenta_expelled/retained`, `mother_health_post_calving`, `veterinarian_involved`, `photos` max 5, `lactation_number`, `calf_animal_id`, `linked_transaction_id`).
  - **Target Path(s):** `data/local/entity/HeatRecordEntity.kt`, `data/local/entity/AiRecordEntity.kt`, `data/local/entity/PregnancyTestEntity.kt`, `data/local/entity/CalvingRecordEntity.kt`
  - **Depends On:** Step 032
  - **Acceptance Check:** All foreign keys reference `animals.animal_id` without destructive `CASCADE` (protects soft-delete retention `4.6`).

- **Step 034 — Create `VaccinationRecordEntity` (Table 7) & `DewormingRecordEntity` (Table 8)**
  - **Action:** Include all **13 vaccines** (`FMD`, `HS`, `BQ`, `Rabies`, `Brucellosis`, `PPR`, `IBR`, `TB`, `Mastitis`, `Anthrax`, `Lumpy Skin Disease`, `Theileriosis`, `Other`), routes (`SUBCUTANEOUS|INTRAMUSCULAR|INTRANASAL`), `dose_volume_ml`, `vaccination_site`, `adverse_reactions`, `next_due_interval_days`. Deworming includes `Albendazole`, `Ivermectin`, `Fenbendazole`, `Levamisole`, `Oxfendazole`, `Other`, administration methods (`Oral|Injectable|Topical|Drench|Bolus`), `milk_withdrawal_days`, `milk_withdrawal_until`.
  - **Target Path(s):** `data/local/entity/VaccinationRecordEntity.kt`, `data/local/entity/DewormingRecordEntity.kt`
  - **Depends On:** Step 032
  - **Acceptance Check:** Enum completeness matches `3.3` §7–8 and `5.5` (all 13 vaccines, `Oxfendazole`, `Bolus`).

- **Step 035 — Create `DehorningRecordEntity` (Table 9) & `HealthRecordEntity` (Table 10)**
  - **Action:** Map `DehorningRecordEntity` (`calf_age_weeks`, `dehorning_method`, `pain_management`, `performed_by`, `healing_time_days`, `photos`, `linked_transaction_id`). Map `HealthRecordEntity` with all 18 `condition_name` enums (incl. `Abortion`, `Pregnancy Prolapse`), `body_temperature_f`, `medication_given`, `milk_withdrawal_until`, `outcome` (`Resolved|Ongoing|Chronic|Died|Euthanized`), `is_close_up_anomaly` (V11.10), `photos` (max 10), `follow_up_*`, `linked_transaction_id`. Add `MedicineWithdrawalRuleEntity` lookup table referenced by `5.5` for antibiotic withdrawal mapping.
  - **Target Path(s):** `data/local/entity/DehorningRecordEntity.kt`, `data/local/entity/HealthRecordEntity.kt`, `data/local/entity/MedicineWithdrawalRuleEntity.kt`
  - **Depends On:** Step 032
  - **Acceptance Check:** `HealthRecordEntity` contains `is_close_up_anomaly` and zero redundant V11.5 daily close-up tables are created.

- **Step 036 — Add Override & Edit History Audit Columns (`Cat B/C/F`)**
  - **Action:** Add reusable embedded `@Embedded` validation override metadata (`has_date_override`, `date_override_reason`, `status_override`, `status_override_reason`, `orphaned`, `edit_history_json` supporting 24-hour Category F undo) on breeding, milk, health, and calving entities per `4.2`. Verify zero stored derived alert fields exist anywhere in entity classes.
  - **Target Path(s):** `data/local/entity/common/ValidationOverrideMeta.kt`, updates to Tables `3–10`
  - **Depends On:** Step 033, Step 034, Step 035
  - **Acceptance Check:** Automated grep test across `entity/` confirms 0 occurrences of `days_overdue`, `days_until_due`, or `is_overdue`.

**Phase 06 Exit Gate:** Tables `1–10` + mixins compile cleanly under KSP; 0 stored derived alert fields.  
**Key Guardrails:** Never add `ON DELETE CASCADE` on `animals` (orphan prevention `4.6`); always include `sync_status = 'excluded'` and `skip_sync` via `SyncAuditMeta`.

---

## Phase 07 — Core Entities Part 2 (Tables 11–21) & Extended `v3.3.0–v3.5.0` Tables

- **Track:** 02 · **Layer:** Layer 3 · **Depends On:** Phase 06 · **Unlocks:** Phases 08, 16  
- **Parallelizable With:** Phase 04, Phase 05 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`3.3`](../../prd/03-database-schema/3.3-core-entity-tables-21-baseline-tables.md), [`3.4`](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md), [`4.6`](../../prd/04-business-rules-and-validation/4.6-lifecycle-retention-soft-delete-archiving.md), [`5.5`](../../prd/05-operational-modules/5.5-health-vaccination-deworming-dehorning-evp.md)  
- **Primary Packages:** `data/local/entity/`

**Objective:** Model remaining baseline Tables `11–21` (`production_records` through `cache_invalidation_rules`), ALL `v3.3.0–v3.5.0` module/queue/cache tables (`insurance_policies`, `insurance_claims`, `pregnancy_loss_records`, `milk_coop_ledger`, `milk_import_batches`, `individual_milk_logs`, `financial_categories`, `form_drafts`, `sync_queue`, `media_sync_queue`, `sync_conflicts_queue`, `incomplete_records_queue`, `help_content_cache`, `audit_log`, `data_integrity_log`, `ai_telemetry_logs`, `deferred_requests`, `migration_log`, Extended V12 tables, semantic/EVP caches, and cold `archived_*` tables).

### Steps 037–042

- **Step 037 — Create Milk, Finance & Alert Entities (Tables 11–13)**
  - **Action:** Map `ProductionRecordEntity` (`production_records`: `period_type`, `milk_sold_liters`, `calf/home/waste_spoilage_liters`, `waste_reason`, `entry_method`, `linked_import_batch_id`, `withdrawal_override`, `withdrawal_override_reason` — **Note:** store raw inputs plus optional cached calc snapshot marked strictly derived/recomputed or compute purely in Kotlin model). Map `FinancialTransactionEntity` (`transaction_type`, `category_id`, `category`, `subcategory`, `amount`, `hashtags`, `payment_method`, `payment_status`, `linked_record_id/type`, `linked_production_id`, `is_auto_generated`, `source_type`, `receipt_photo: ByosMediaObject?`, `sms_text_imported`, `vendor_*`, `is_split`, `is_transition_cost`, `items_json`, `is_anonymized`, `anonymized_summary_json`). Map `AlertEntity` (`alert_type 1..23`, static `priority`, `due_date`, `dismissible`, `dismissed`, `dismissal_date/reason`, `phase_1_dismissed`, `snoozed`, `snooze_until`, `cost_estimate` — **NO** `days_overdue`, `days_until_due`, `is_overdue`, `priority_color`, `status_text`).
  - **Target Path(s):** `data/local/entity/ProductionRecordEntity.kt`, `data/local/entity/FinancialTransactionEntity.kt`, `data/local/entity/AlertEntity.kt`
  - **Depends On:** Step 031, Step 032
  - **Acceptance Check:** `AlertEntity` strictly excludes all 5 computed fields specified in `3.3` §13; `FinancialTransactionEntity` supports `is_transition_cost` and `items_json`.

- **Step 038 — Create Supporting Baseline Entities (Tables 14–21)**
  - **Action:** Create `ActivityEntity` (`activity_type 1..16`, `details_json`, `source_record_id/type`, `source_type`, `is_auto_generated`, `linked_transaction_id`), `DismissedAlertArchiveEntity` (`retention_until = created_at + 1yr`), `UserPreferencesEntity` (all 26 fields from `3.3` §16 incl. `default_home_consumption_per_shift=1.0`, `individual_milk_tracking_enabled=false`, `insurance_*_lead_days=45`, `claim_followup_days=3`, `dry_period_alert_mode`, `ai_service_start/end_hour=7/19`, `byok_enabled=false`), `AppMetadataEntity`, `DeletionMetadataEntity` (`purge_scheduled_date=+30d`), `SearchIndexEntity`, `QueryCacheEntity`, `CacheInvalidationRuleEntity`.
  - **Target Path(s):** `data/local/entity/ActivityEntity.kt`, `DismissedAlertArchiveEntity.kt`, `UserPreferencesEntity.kt`, `AppMetadataEntity.kt`, `DeletionMetadataEntity.kt`, `SearchIndexEntity.kt`, `QueryCacheEntity.kt`, `CacheInvalidationRuleEntity.kt`
  - **Depends On:** Step 031
  - **Acceptance Check:** All 21 baseline tables match `3.3` field-for-field; `UserPreferencesEntity` defaults match `3.3` §16.

- **Step 039 — Create `v3.3.0` Insurance (`INS`) & `v3.4.0` PLM / Milk Audit / UX Entities**
  - **Action:** Map `InsurancePolicyEntity` (immutable `ear_tag_number` snapshot, `coverage_types`, `sum_insured_amount`, `policy_term_years`, `premium_*`, `policy_document_photo: ByosMediaObject?`, `status`), `InsuranceClaimEntity` (`claim_type`, `incident_date`, `incident_description`, `claim_amount_*`, `status`, `rejection_reason`, cert photos, `bank_account_number`, `bank_ifsc`, `status_history_json`), `PregnancyLossRecordEntity` (8 `loss_type` enums, `prolapse_subtype`, `retained_placenta*`, `brucellosis_test_*`, `quarantine_applied`, `government_reporting_required`, `cascade_id`), `MilkCoopLedgerEntity` (`pour_date`, `pour_shift M|E`, `species C|B`, `registered_liters`, `recorded_fat/snf`, `unit_rate_applied`, `gross_payout_amount`, `import_batch_id`, `reconciliation_status`), `MilkImportBatchEntity`, `IndividualMilkLogEntity` (`UUIDv7` PK), `FinancialCategoryEntity` (`UUIDv7` PK, `is_system_default`, `is_virtual_leaf`, `historical_hit_frequency`), and `FormDraftEntity` (composite PK `${form_preset}:${animal_id}`, `expires_at=+7d`).
  - **Target Path(s):** `data/local/entity/v33_34/*.kt`
  - **Depends On:** Step 032, Step 037
  - **Acceptance Check:** Zero legacy alias tables (`individual_milk_records`, `milk_sessions_log`, `transition_monitoring_logs`) exist (`3.4` footnote).

- **Step 040 — Create Sync, Media, Conflict, Incomplete, Audit & AI Queue Entities**
  - **Action:** Map `SyncQueueEntity` (`queue_id`, `record_id`, `table_name`, `operation`, `priority_tier 1..4`, `payload`, `retry_count 0..5`, `next_retry_at`, `status`), `MediaSyncQueueEntity` (isolated BYOS Drive upload queue: `media_id`, `local_path`, `mime_type`, `retry_count`, `wifi_only`, `drive_file_id`, `status`), `SyncConflictQueueEntity` (`day7_frozen`, `auto_resolved_abandoned`, `conflicting_fields`, local/remote JSON snapshots), `IncompleteRecordQueueEntity` (`missing_fields`, `severity`, `resolved`), `HelpContentCacheEntity`, `AuditLogEntity` (16 action enums, `snapshot_before`/`snapshot_after` JSON diffs), `DataIntegrityLogEntity`, `AiTelemetryLogEntity` (`UUIDv7` PK, `provider`, `tier`, `tokens_in/out`, `latency_ms`, `cache_hit`, `date_ist`), `DeferredRequestEntity`, and `MigrationLogEntity`.
  - **Target Path(s):** `data/local/entity/infra/*.kt`
  - **Depends On:** Step 031
  - **Acceptance Check:** `media_sync_queue` is strictly separate from `sync_queue` (`3.4`, `10.4`).

- **Step 041 — Create `v3.5.0` Extended Farm Module Entities (Master PRD 2)**
  - **Action:** Map `InventoryItemEntity` (Categories A–D: Semen `bull_id`/`is_sexed`/`batch`, Medicine `generic_salt`/`default_withdrawal_days`/`open_vial_qty`, Feed `weighted_avg_cost`, Machinery `depreciation_annual`), `InventoryTransactionEntity`, `ShedEntity` (`dimensions`, `area_sqft`, `max_capacity`, `cooling`, `floor_type`, `hygiene_score 1..5`), `WaterTroughEntity` (`last_scrub_date`), `RationProfileEntity` (TMR ingredients JSON, `dm_percent`, `daily_cost`, `seasonal_tag`), `WeightLogEntity` (`girth_in`, `length_in`, `computed_weight_kg`), and `BcsLogEntity` (`score 1.0..5.0`, `trigger Dry_Off|Calving|Routine`).
  - **Target Path(s):** `data/local/entity/extended/*.kt`
  - **Depends On:** Step 032
  - **Acceptance Check:** `ai_records.semen_item_id` references `inventory_items` ID cleanly; `animals.shed_id` aligns with `sheds`.

- **Step 042 — Create Culling Snapshot, Static/AI Caches, Feedback & Cold Archive Entities**
  - **Action:** Create `BreedingSummarySnapshotEntity` (`5.5`), `CullingCandidateEntity` (`Barren|Low Milk|Chronic Illness|Aggressive`), `EvpProtocolCacheEntity` (30d SWR), `BreedingInsightCacheEntity` (14d), `AnimalAnalysisCacheEntity` (72h), `FinancialInsightCacheEntity` (7d/30d), `AiSemanticCacheEntity` (vector/token signature + response + disclaimer + cosine lookup), `AiLiabilityLogEntity` (`prompt`, `response`, `disclaimer`, 2-yr retention `8.4`), `TranslationFeedbackEntity`, `ArchiveActivityLogEntity`, and generic cold-archive table `ArchivedRecordEntity` (`original_table`, `record_id`, `payload_json`, `archived_at` covering `>2 yr` `archived_*` records per `4.6`).
  - **Target Path(s):** `data/local/entity/cache/*.kt`, `data/local/entity/culling/*.kt`
  - **Depends On:** Step 032, Step 038
  - **Acceptance Check:** Every table listed in `3.3`, `3.4`, `4.6`, `5.5`, and `8.4` is mapped to an `@Entity` class with zero unmapped spec fields.

**Phase 07 Exit Gate:** Complete entity catalog compiles cleanly; field-count checklist verified against `3.3` and `3.4`.  
**Key Guardrails:** Strictly keep `media_sync_queue` isolated from `sync_queue`; tag `UUIDv7` strictly on the 3 designated append-only tables (`ADR-03`).

---

## Phase 08 — `AppDatabase` `v3.5.0`, 20 Compound `@Index` Definitions, `@Relation` & Migrations

- **Track:** 02 · **Layer:** Layer 3 · **Depends On:** Phase 06, Phase 07, Phase 04 · **Unlocks:** Phases 09–10, 20, 45  
- **Parallelizable With:** None (DB centerpiece) · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`1.5` (ADR-02)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`2.6`](../../prd/02-architecture-and-stack/2.6-android-manifest-permissions-room-configuration.md), [`3.2`](../../prd/03-database-schema/3.2-complete-schema-history-v1-0-0-v3-5-0.md), [`3.6`](../../prd/03-database-schema/3.6-compound-indexes-20-total-room-sqlite-index.md)  
- **Primary Packages:** `data/local/AppDatabase.kt`, `data/local/migrations/`, `data/local/relation/`, `core/di/DatabaseModule.kt`

**Objective:** Wire `AppDatabase` (`version = 350` mapping semantically to `3.5.0`) with SQLite `WAL` mode, optional SQLCipher `SupportFactory`, ALL **20 canonical compound `@Index` definitions** + 3 auxiliary indexes, `@Relation getAnimalWithLineage`, sequential `Migration` chain (`v1.0.0→v3.5.0`), and the pre-migration JSON snapshot / rollback safety protocol (`max 3` retries + `migration_log`).

### Steps 043–048

- **Step 043 — Apply all 20 compound `@Index` definitions & 4 auxiliary indexes**
  - **Action:** Annotate Room `@Entity(indices = [...])` matching `3.6` exactly: (1) `[farmer_id, created_at]` on core ops, (2) `[farmer_id, animal_id, record_type]` on `activities`, (3) `[farmer_id, alert_type, due_date]` on `alerts`, (4) `[animal_id, health_record_type, date]` on health summary/records, (5) `[farmer_id, transaction_type, transaction_date]` on `financial_transactions`, (6) `[animal_id, status, production_stage]` on `animals`, (7) `[farmer_id, species, breed, status]` on `animals`, (8) `[heat_date, animal_id]`, (9) `[ai_date, pd_test_result]`, (10) `[vaccination_date, next_due_date, farmer_id]`, (11) unique `[farmer_id, query_key]` on `query_cache`, (12) `[farmer_id, expires_at]` on `query_cache`, (13) `[farmer_id, animal_id, status]` on `insurance_policies`, (14) `[farmer_id, status, policy_end_date]`, (15) `[farmer_id, next_premium_due_date, status]`, (16) `[farmer_id, policy_id]` on `insurance_claims`, (17) `[farmer_id, animal_id, claim_status]`, (18) `[farmer_id, animal_id, loss_date]` on `pregnancy_loss_records`, (19) `[farmer_id, loss_date, loss_type]`, (20) `[farmer_id, brucellosis_test_result, loss_date]`. Plus auxiliary: `financial_categories [type, parent_id]`, `milk_coop_ledger [farmer_id, pour_date, pour_shift]`, `individual_milk_logs [farmer_id, log_date, shift]`, and duplicate guard `[category_id, amount, transaction_date]` (`7.3`).
  - **Target Path(s):** Entity files updated in `data/local/entity/`, `data/local/IndexAuditNotes.kt` (optional SQL test fixture)
  - **Depends On:** Phase 07
  - **Acceptance Check:** `EXPLAIN QUERY PLAN` tests against exported schema prove index hits (`USING INDEX ...`) on all 20 queries with zero full-table scans.

- **Step 044 — Implement `@Relation` POJO `AnimalWithLineage` (`getAnimalWithLineage`)**
  - **Action:** Per `2.6`, define `AnimalWithLineage` joining `animals.mother_id` and `animals.father_id` (plus active shed/group) using `@Relation` so parentage survives sale/death of dam/sire cleanly without circular FK drops. Add `@Transaction` DAO query interface contract in `AnimalRelationQuery`.
  - **Target Path(s):** `data/local/relation/AnimalWithLineage.kt`
  - **Depends On:** Step 032
  - **Acceptance Check:** In-memory Room test verifies dam marked `Sold`/`Deceased` still resolves inside calf's `getAnimalWithLineage()`.

- **Step 045 — Implement sequential Room `Migration` chain (`v1.0.0 → v3.5.0`)**
  - **Action:** Define explicit integer Room version mapping (`100`=`v1.0.0`, `200`=`v2.0.0`, `210`=`v2.1.0`, `300`=`v3.0.0`, `310`=`v3.1.0`, `320`=`v3.2.0`, `330`=`v3.3.0`, `340`=`v3.4.0`, `350`=`v3.5.0` — `ADR-02` zero collision). Write clean SQL `Migration` objects for every hop: `100→200` (denorm animal summaries), `200→210` (`query_cache` + invalidation rules), `210→300` (milk normalization split), `300→310` (`linked_production_id`), `310→320` (drop computed alert columns), `320→330` (`INS` + Transition V11.10 cols), `330→340` (`PLM` + Milk PDF Audit + `individual_milk_logs` + `form_drafts` + `financial_categories`), `340→350` (`ByosMediaObject` + `ai_telemetry_logs` + Extended V12 tables). Never call `fallbackToDestructiveMigration()`.
  - **Target Path(s):** `data/local/migrations/DairySathiMigrations.kt`
  - **Depends On:** Step 043
  - **Acceptance Check:** Exported schema JSONs saved in `app/schemas/`; zero `fallbackToDestructiveMigration` anywhere in repo.

- **Step 046 — Build `MigrationSafetyRunner.kt` (Pre-migration JSON backup, invariant check & 3-retry rollback)**
  - **Action:** Before opening Room with a version bump, snapshot DB tables to `Auto_DairySathi_PreMigration_v{from}_to_v{to}.json`, run migrations, verify row counts + core FK invariants, update `app_metadata.schema_version = "3.5.0"`, set `migration_pending_sync = true`, and write `migration_log` (version, duration ms, rollback flag, error stack). On exception: restore snapshot & rollback automatically (max **3** retries) before alerting user safely.
  - **Target Path(s):** `data/local/migrations/MigrationSafetyRunner.kt`
  - **Depends On:** Step 045, Step 023
  - **Acceptance Check:** Unit test simulating failed SQL mid-migration confirms snapshot restores identically, retry counter caps at 3, and `migration_log` records error stack.

- **Step 047 — Implement `AppDatabase.kt` & `DatabaseModule.kt` (`WAL` + optional SQLCipher hook)**
  - **Action:** Declare `@Database(entities = [...], version = 350, exportSchema = true)` with `JournalMode.WRITE_AHEAD_LOGGING`, foreign keys enabled (`PRAGMA foreign_keys = ON` in `onOpen` callback), `busy_timeout = 5000`, and `DatabaseModule` reading `sqlcipher_enabled` from `SecurePrefsStore` to attach `net.zetetic.database.sqlcipher.SupportOpenHelperFactory(passphrase)` (`System.loadLibrary("sqlcipher")`, 16 KB page-aligned) when opted in (`10.2`), keeping zero-latency standard SQLite when disabled.
  - **Target Path(s):** `data/local/AppDatabase.kt`, `core/di/DatabaseModule.kt`
  - **Depends On:** Step 045, Step 020
  - **Acceptance Check:** Opening `AppDatabase` validates `PRAGMA journal_mode` returns `"wal"` and `PRAGMA foreign_keys` returns `1`.

- **Step 048 — Author `AppDatabase` Schema Integrity & Migration Smoke Test**
  - **Action:** Create `MigrationTestHelper` android/Robolectric (`4.16.0`, Java 21) test walking `v100 → v200 → v210 → v300 → v310 → v320 → v330 → v340 → v350` **after seeding synthetic `100.json`–`340.json` schema fixtures from `3.2`** *(or start greenfield Room at `version = 1` representing `v3.5.0` and test forward migrations only, keeping zero legacy PWA baggage)*. Complements — does not replace — the standalone API 26 emulator/USB migration run in Phase 45 Step 266.
  - **Target Path(s):** `app/src/androidTest/java/com/dairysathi/app/data/local/MigrationTest.kt`
  - **Depends On:** Step 047
  - **Acceptance Check:** All 8 sequential hops pass with zero `IllegalStateException: Migration didn't properly handle` errors.

**Phase 08 Exit Gate:** Exported `350.json` schema tracked in `app/schemas/`; all 20 compound indexes verified via `EXPLAIN QUERY PLAN`; migration chain green.  
**Key Guardrails:** Never enable `fallbackToDestructiveMigration()` (instant farmer data loss!); keep SQLCipher passphrase strictly inside Android Keystore.

---

## Phase 09 — SQLite FTS5 Virtual Tables, Triggers, Transliteration & Fuzzy Dedup

- **Track:** 02 · **Layer:** Layer 3 · **Depends On:** Phase 03, Phase 08 · **Unlocks:** Phases 10, 23, 33  
- **Parallelizable With:** Phase 11 · **Effort Band:** 1.0 dev day  
- **PRD Specs:** [`1.5` (ADR-04)](../../prd/01-product-and-adrs/1.5-canonical-architecture-decision-records-adrs.md), [`3.7`](../../prd/03-database-schema/3.7-search-query-cache-eviction-targets.md), [`7.3`](../../prd/07-finance-milk-and-pdf/7.3-no-wallet-financial-core-dynamic-categories-v12-0-fi.md), [`12.2`](../../prd/12-android-nfrs-qa-and-release/12.2-non-functional-requirements-performance-slas.md)  
- **Primary Packages:** `data/local/fts/`, `domain/search/`

**Objective:** Replace JS search engines completely with native **SQLite FTS5** virtual tables + triggers indexing animals, insurance policies, and financial categories, enriched with **Kotlin EN ↔ GU ↔ HI phonetic transliteration** (`"Ganga"` ↔ `"ગંગા"` ↔ `"गंगा"`) targeting `<20–50ms` across 10k+ rows, plus **Levenshtein fuzzy category dedup** (`>=0.82` in `<=15ms`).

### Steps 049–054

- **Step 049 — Implement `IndicTransliterator.kt` (EN ↔ GU ↔ HI phonetic tokens)**
  - **Action:** Build zero-dependency deterministic Kotlin transliterator converting common Gujarati (`\u0A80-\u0AFF`) and Devanagari (`\u0900-\u097F`) livestock/category phonemes to normalized Latin tokens and reverse phonetic keys (Soundex-lite + consonant skeleton: e.g., `"ગંગા"` / `"गंगा"` / `"Ganga"` → `"ganga gng"`; `"કાળી"` / `"Kali"` → `"kali kl"`). Pre-populate dairy vocabulary map for breeds (`ગીર/Gir`, `મુર્રા/Murrah`, `સુરતી/Surti`, etc.) and common feed/vet terms.
  - **Target Path(s):** `data/local/fts/IndicTransliterator.kt`
  - **Depends On:** Step 017
  - **Acceptance Check:** Unit tests confirm `"Ganga"`, `"ગંગા"`, and `"गंगा"` share identical search token; 10,000 invocations execute `<100ms`.

- **Step 050 — Implement `LevenshteinDedup.kt` (`>=0.82` threshold, `<=15ms`)**
  - **Action:** Implement normalized Levenshtein similarity scorer (`1.0 - distance / maxLen`) preceded by `UnicodeNormalizer.nfcAndCollapse()`. Return `DedupMatch(existingId, existingName, score)` for all candidates `>= 0.82` sorted descending. Optimize with length-diff pruning and reused `IntArray` rows (zero GC churn on budget 3 GB phones).
  - **Target Path(s):** `data/local/fts/LevenshteinDedup.kt`
  - **Depends On:** Step 017
  - **Acceptance Check:** Unit tests verify `"Kapasya khol"` vs `"Kapasiya khol"` >= `0.82`, `"Cattle Feed"` vs `"Green Fodder"` < `0.50`, and 500-category scan runs **`<= 15 ms`**.

- **Step 051 — Define FTS5 virtual tables & SQLite triggers (`animals_fts`, `policies_fts`, `categories_fts`)**
  - **Action:** Define Room `@Fts4`/`CREATE VIRTUAL TABLE IF NOT EXISTS ... USING fts5(...)` DDL inside `AppDatabase` `onCreate` + migration `350` helper (note: Android Room's built-in annotation supports FTS4, so execute native **FTS5** DDL cleanly via `SupportSQLiteDatabase.execSQL` verified supported on API 26+; add safe SQLite version check falling back to FTS4 only if a vendor ROM omits FTS5!). Index `tag_number`, `name`, `breed`, `group_assignment`, `insurer_name`, `scheme_name`, `policy_number`, `name_en/gu/hi`, plus `translit_tokens` column maintained by `AFTER INSERT/UPDATE/DELETE` triggers + Kotlin token sync helper.
  - **Target Path(s):** `data/local/fts/FtsSchema.kt`, `data/local/AppDatabase.kt` (callback hook)
  - **Depends On:** Step 047, Step 049
  - **Acceptance Check:** Querying `animals_fts MATCH 'ganga*'` returns both `"Ganga"` and `"ગંગા"` rows in SQLite test.

- **Step 052 — Implement `FtsSearchDao.kt` & safe query sanitizer**
  - **Action:** Build raw/typed Room `@RawQuery` DAO escaping FTS5 special operators (`"`, `*`, `NEAR`, `-`, `:`), appending prefix wildcard (`*`) for instant typeahead, supporting compound `JOIN` back to `animals` (`is_deleted = 0`) and `insurance_policies` with `LIMIT 50`. Record `recent_searches` ring (top 10) for Pre-Search empty state (`9.4`).
  - **Target Path(s):** `data/local/fts/FtsSearchDao.kt`, `data/local/fts/FtsQuerySanitizer.kt`
  - **Depends On:** Step 051
  - **Acceptance Check:** Malformed input like `"GJ-101* \"OR"` never throws `SQLiteException`; prefix match `"GJ-1"` returns matching tags instantaneously.

- **Step 053 — Build `FtsIndexRebuilder.kt` (stale `>24h` rebuild & `search_index` metadata)**
  - **Action:** Implement incremental token sync on animal/policy/category writes and full transactional rebuild (`INSERT INTO ... VALUES('rebuild')` + token refresh) updating `search_index.last_rebuild` & `record_count`. Exposes `rebuildIfStale(nowUtc)` called by `CacheCleanupWorker` (03:00 AM) and Settings Data Health.
  - **Target Path(s):** `data/local/fts/FtsIndexRebuilder.kt`
  - **Depends On:** Step 052
  - **Acceptance Check:** Full rebuild across 10,000 synthetic animal rows completes `<2s` and updates `search_index.record_count == 10000`.

- **Step 054 — Write 10,000-Row FTS5 Latency Benchmark Test**
  - **Action:** Seed 10,000 mixed EN/GU/HI animal + policy + category rows in memory/on-disk temp SQLite, run 50 varied prefix/transliteration queries, assert p95 latency **`< 50 ms`** (`<20ms` target on warm page cache per `12.2`).
  - **Target Path(s):** `app/src/test/java/com/dairysathi/app/data/local/FtsBenchmarkTest.kt`
  - **Depends On:** Step 053
  - **Acceptance Check:** Benchmark asserts p95 `< 50 ms` and Levenshtein 500-item dedup `<= 15 ms`.

**Phase 09 Exit Gate:** FTS5 cross-script search + Levenshtein dedup tests pass under SLA; zero JS search deps.  
**Key Guardrails:** Always sanitize user search input before `MATCH`; test vendor FTS5 availability on API 26 emulators (`SupportSQLiteDatabase`).

---

## Phase 10 — Complete Room DAO Layer & `query_cache` / Invalidation Engine

- **Track:** 02 · **Layer:** Layer 3 · **Depends On:** Phase 08, Phase 09 · **Unlocks:** Phases 11, 15, 36, 39  
- **Parallelizable With:** Phase 11, Phase 12, Phase 13, Phase 14 · **Effort Band:** 1.5 dev days  
- **PRD Specs:** [`3.3`](../../prd/03-database-schema/3.3-core-entity-tables-21-baseline-tables.md), [`3.4`](../../prd/03-database-schema/3.4-module-infrastructure-tables-added-in-v3-3-0-v3-5-0.md), [`3.7`](../../prd/03-database-schema/3.7-search-query-cache-eviction-targets.md), [`5.8`](../../prd/05-operational-modules/5.8-in-place-mock-data-generator-utility.md)  
- **Primary Packages:** `data/local/dao/`, `data/local/cache/`

**Objective:** Implement all reactive (`Flow<List<T>>`), paginated (`LIMIT/OFFSET` batch `30 + 20`), and transactional Room DAOs covering every table in `AppDatabase` — strictly enforcing `is_deleted = 0` filtering, `sync_status != 'excluded'` isolation in `SyncQueueDao`, and building the `query_cache` TTL + `cache_invalidation_rules` engine targeting `70–80%` hit rate (`50 MB → <40 MB` LRU).

### Steps 055–060

- **Step 055 — Implement `FarmerDao`, `AnimalDao`, `AnimalGroupDao` & Pagination Queries**
  - **Action:** Expose `Flow` observers for active animals (initial 30 / load-more 20 paging per `9.4`), tag uniqueness check **across active + archived**, name uniqueness **among active only**, `getAnimalWithLineage(animalId)` (`@Transaction`), bulk summary-field updates (`total_calvings`, `lactation_number`, `days_in_milk`, `last_*_date`, `transition_diet_started_at`, `economic_flag`), and soft-delete / archived queries.
  - **Target Path(s):** `data/local/dao/FarmerDao.kt`, `data/local/dao/AnimalDao.kt`, `data/local/dao/AnimalGroupDao.kt`
  - **Depends On:** Step 047
  - **Acceptance Check:** Room tests verify duplicate `tag_number` hits even when animal is `Archived`/`Deceased`, whereas duplicate `name` allows reusing an archived animal's name.

- **Step 056 — Implement Breeding, PLM & Health DAOs**
  - **Action:** Build `HeatDao` (last N heats for WMA, heat-after-AI lookup), `AiDao` (pending AI lookup for 36h split / Universal Auto-Fail `ΔT >= 36h`), `PregnancyTestDao`, `CalvingDao` (with `@Transaction` helper slot for 4-write atomic calving), `PregnancyLossDao` (rolling 30d loss count for Alert 19 epidemic check, Brucellosis queries), `VaccinationDao` (batch 500-row `@Insert` `<2s`, last vaccine `<7d` dedup), `DewormingDao` (active `milk_withdrawal_until >= today`), `DehorningDao` (duplicate block), `HealthDao` (`is_close_up_anomaly = 1`, `Severe/Critical` untreated `>=24h`), `MedicineWithdrawalDao`, and `CullingDao`.
  - **Target Path(s):** `data/local/dao/BreedingDaos.kt`, `data/local/dao/PlmDao.kt`, `data/local/dao/HealthDaos.kt`
  - **Depends On:** Step 047
  - **Acceptance Check:** Batch insert of 500 vaccination records finishes `<2s` in Room test; active withdrawal query matches date boundaries accurately.

- **Step 057 — Implement Milk, Finance, Insurance & Extended V12 DAOs**
  - **Action:** Build `ProductionDao` (bi-monthly range, 3-day hidden-loss scan), `MilkCoopLedgerDao` (fingerprint duplicate batch check via `milk_import_batches`, reconciliation joins), `IndividualMilkDao` (Morning/Evening sums), `FinancialTransactionDao` (type/date/category/animal filters, 24h dup check on `[category_id, amount, transaction_date]`, transition cost corridor query), `FinancialCategoryDao` (`is_virtual_leaf`, 90d frequency top-4, local `>10×` promo), `InsurancePolicyDao`, `InsuranceClaimDao`, and Extended V12 DAOs (`InventoryDao` zero-stock guard & open-vial update, `ShedDao`, `WaterTroughDao`, `RationProfileDao`, `WeightLogDao`, `BcsLogDao`).
  - **Target Path(s):** `data/local/dao/MilkDaos.kt`, `data/local/dao/FinanceDaos.kt`, `data/local/dao/InsuranceDaos.kt`, `data/local/dao/ExtendedDaos.kt`
  - **Depends On:** Step 047
  - **Acceptance Check:** 24h duplicate finance query and `file_fingerprint` batch lookup hit indexed paths cleanly.

- **Step 058 — Implement Alert, Activity, Queue, Audit & AI Telemetry DAOs**
  - **Action:** Build `AlertDao` (active non-dismissed/non-snoozed count for badge, `alert_type` + `animal_id` dedup, Phase 1 dry-dismiss lookups), `DismissedAlertArchiveDao` (`retention_until < now` purge), `ActivityDao` (`source_type = 'auto_generated'` guard), `FormDraftDao` (upsert/expire `>7d`), `SyncQueueDao` (hard query filter `WHERE is_mock_data = 0`, priority tier sort, `deleteMockRows()` for Mock Gen cleanup, **RAG pending mutations reader** per `8.3`), `MediaSyncQueueDao`, `SyncConflictsDao`, `IncompleteRecordsDao`, `AuditLogDao` (retain local last 1,000), `DataIntegrityLogDao`, `AiTelemetryDao` (today IST sum for BYOK `100 req / 500K tok`), `DeferredRequestDao`, `MigrationLogDao`, `DeletionMetadataDao`, `HelpContentDao`, and `ArchiveDao`.
  - **Target Path(s):** `data/local/dao/AlertDaos.kt`, `data/local/dao/QueueAndAuditDaos.kt`, `data/local/dao/AiAndCacheDaos.kt`
  - **Depends On:** Step 047
  - **Acceptance Check:** `SyncQueueDao.getPending()` test proves rows with `is_mock_data = 1` or `skip_sync = 1` are NEVER returned.

- **Step 059 — Implement `QueryCacheManager.kt` & Seed `cache_invalidation_rules`**
  - **Action:** Encode exact TTL map from `3.7`: Alert counts `2 min`, Recent activities `2 min`, Dashboard stats `5 min`, Search results `5 min`, Animal list `10 min`, Production charts `30 min`, Financial summaries `1 hr`. Seed `cache_invalidation_rules` table (`collection → query_types`). Implement `getOrCompute(farmerId, key, queryType, ttl, compute)`, `invalidateForTable(tableName)`, and `evictLruIfOverLimit(limitBytes = 50MB, targetBytes = 40MB)` using `last_accessed` & `cache_size_kb`.
  - **Target Path(s):** `data/local/cache/QueryCacheManager.kt`, `data/local/cache/CacheTtls.kt`
  - **Depends On:** Step 058
  - **Acceptance Check:** Unit test asserts cache hit returns `<20ms`, writing `animals` invalidates Dashboard/AnimalList/Search caches, and LRU trims `55 MB` down to `<40 MB`.

- **Step 060 — Expose all DAOs via `AppDatabase` & Hilt `DaoModule.kt` + Read-Latency SLA Check**
  - **Action:** Wire abstract DAO getters on `AppDatabase` and `@Provides` bindings inside `DaoModule`. Run single-record read/write (`<50ms` / `<=8ms` insert target) and 50-animal list (`<200ms`) benchmark assertions against seeded DB.
  - **Target Path(s):** `data/local/AppDatabase.kt`, `core/di/DaoModule.kt`, `app/src/test/java/com/dairysathi/app/data/local/DaoLatencyTest.kt`
  - **Depends On:** Step 055, Step 056, Step 057, Step 058, Step 059
  - **Acceptance Check:** Hilt compiles all DAO bindings cleanly; insert `<=8ms` (p50) / single read `<50ms` / 50-row list `<200ms` pass.

**Phase 10 Exit Gate:** All DAOs bound in Hilt, `query_cache` TTL & invalidation green, FTS5 + Room latency SLAs pass.  
**Key Guardrails:** Hard-filter `is_mock_data = 0` inside `SyncQueueDao`; never persist raw SMS texts into `ActivityDao` or `production_records` (`7.2`).
