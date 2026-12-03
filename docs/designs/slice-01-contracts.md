# Slice 1 Kotlin & Room Contracts (`com.vghost.dairysathiapp`)

Compile-ready interface, model, Room `@Entity`/`@Fts4`/`@Dao`/`@Database`, `WorkManager`, and Compose MVI contracts for Slice 1 (`schema_v3.2.0`). All `domain/` types have **zero** Android/Room imports.

---

## 1. `domain/` Contracts (`com.vghost.dairysathiapp.domain`)

### 1.1 Core Enums & Value Models
```kotlin
package com.vghost.dairysathiapp.domain.model

@JvmInline value class FarmerId(val value: String) // "guest_<UUID>"
@JvmInline value class AnimalId(val value: String) // UUID
@JvmInline value class ShedId(val value: String)   // UUID
@JvmInline value class Paise(val value: Long)    // Integer currency (₹1 = 100L)

enum class Species(val standardGestationDays: Int, val minViableGestationDays: Int) {
    COW(standardGestationDays = 280, minViableGestationDays = 250),
    BUFFALO(standardGestationDays = 310, minViableGestationDays = 270)
}

enum class Sex { FEMALE, MALE }
enum class AgeEstimatorMode { ACTUAL, AGE_GROUP, LACTATION }
enum class AgeGroup { CALF, HEIFER, ADULT, SENIOR }
enum class AcquisitionType { BORN, PURCHASED }
enum class AnimalStatus { ACTIVE, ARCHIVED, TRASHED }
enum class ReproStatus { IN_HEAT, BRED_AI, PREGNANT, DRY, MILKING }

enum class BarnLocale(val tag: String) { GU("gu-IN"), HI("hi-IN"), EN("en-IN") }
enum class BarnThemeMode { SUNLIGHT_FLAT, NIGHT_VISION }
enum class FormMode { QUICK, DETAILED }
enum class FabSize { NORMAL, LARGE }

enum class DehorningEligibility { ELIGIBLE, BLOCKED_BUFFALO, BLOCKED_AGE_OVER_30D, UNKNOWN_REQUIRES_DOB }
enum class AlertSeverity(val rank: Int) { RED(0), ORANGE(1), YELLOW(2) }
```

### 1.2 Domain Entities & Validation Results
```kotlin
package com.vghost.dairysathiapp.domain.model

data class FarmerProfile(
    val farmerId: FarmerId,
    val ownerName: String, // trimmed length >= 2
    val farmName: String? = null,
    val village: String? = null,
    val coopName: String? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

data class Animal(
    val animalId: AnimalId,
    val farmerId: FarmerId,
    val tagNumber: String?,
    val previousTags: List<String>,
    val name: String,
    val species: Species,
    val breed: String,
    val sex: Sex,
    val ageEstimatorMode: AgeEstimatorMode,
    val dobEpochDay: Long?,
    val ageGroup: AgeGroup?,
    val lactationNumber: Int?,
    val motherId: AnimalId?,
    val fatherId: AnimalId?,
    val shedId: ShedId?,
    val reproStatus: ReproStatus?, // Always null when sex == Sex.MALE
    val isQuarantined: Boolean,
    val withdrawalEndEpochDay: Long?,
    val acquisitionType: AcquisitionType,
    val purchaseDateEpochDay: Long?,
    val isGrandfatheredStored: Boolean,
    val photoPath: String?,
    val status: AnimalStatus,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long
)

sealed interface TagConflict {
    data object None : TagConflict
    data class ExistsInActive(val existingAnimalId: AnimalId, val displayLabel: String) : TagConflict
    data class ExistsInArchived(val existingAnimalId: AnimalId, val displayLabel: String) : TagConflict
    data class ExistsInTrash(val existingAnimalId: AnimalId, val displayLabel: String) : TagConflict
}

sealed interface RestoreResult {
    data object Restored : RestoreResult
    data class NameCollision(val conflictingName: String, val suggestedName: String) : RestoreResult
}
```

### 1.3 Pure Domain Rules & Formatters
```kotlin
package com.vghost.dairysathiapp.domain.rules

object AnimalDomainRules {
    val TAG_REGEX = Regex("^[A-Z0-9-]{1,20}$")
    fun formatDisplayLabel(name: String, tagNumber: String?): String
    fun validateOwnerName(raw: String): Boolean // raw.trim().length >= 2
    fun validateAnimalName(raw: String): Boolean // raw.trim().length in 2..50
    fun validateTagFormat(tag: String?): Boolean // null or matches TAG_REGEX
    fun normalizeReproStatus(sex: Sex, requested: ReproStatus?): ReproStatus? // null if MALE
    fun isUnderActiveWithdrawal(withdrawalEndEpochDay: Long?, currentEpochDay: Long): Boolean
    fun evaluateDehorningEligibility(species: Species, dobEpochDay: Long?, currentEpochDay: Long): DehorningEligibility
    fun isGrandfathered(acquisitionType: AcquisitionType, purchaseDateEpochDay: Long?, storedFlag: Boolean, currentEpochDay: Long): Boolean
}

object AlertPrioritySorter : Comparator<BarnAlert> {
    // severity.rank ASC -> dueOrExpiryEpochDay ASC -> animalName ASC -> animalId.value ASC
    override fun compare(a: BarnAlert, b: BarnAlert): Int
}

object IndianLocaleFormatter {
    fun formatPaise(paise: Paise): String // "₹1,50,000", negative "-₹1,50,000", zero "₹0"
    fun formatEpochDay(epochDay: Long): String // "DD/MM/YYYY"
}

interface PhoneticSearchMatcher {
    fun buildPhoneticTokens(name: String, tagNumber: String?, previousTags: List<String>, breed: String): String
    fun transliterateLatinToIndicKeys(latinQuery: String): List<String>
    fun boundedLevenshteinDistance(a: String, b: String, maxDistance: Int): Int?
}

interface PinSecurityPolicy {
    fun hashPin(pin4Digits: String, saltHex: String): String // PBKDF2WithHmacSHA256
    fun verifyPin(pin4Digits: String, saltHex: String, expectedHash: String): Boolean
    fun evaluateAttempt(failedAttempts: Int, nowEpochMs: Long, lockoutUntilEpochMs: Long?): PinAttemptDecision
}
```

### 1.4 Repository Interfaces (`domain/repository`)
```kotlin
package com.vghost.dairysathiapp.domain.repository

interface PreferencesRepository {
    val preferences: kotlinx.coroutines.flow.Flow<UserPreferences>
    suspend fun completeOnboarding(profile: FarmerProfile, locale: BarnLocale)
    suspend fun updateTheme(theme: BarnThemeMode)
    suspend fun updateLocale(locale: BarnLocale)
    suspend fun updatePin(pinHash: String?, pinSalt: String?, biometricEnabled: Boolean)
    suspend fun recordBackgroundTimestamp(epochMs: Long)
    suspend fun evaluateAndUpdateLockState(nowEpochMs: Long): Boolean
}

interface AnimalRepository {
    fun observeAnimals(farmerId: FarmerId, filter: AnimalListFilter): kotlinx.coroutines.flow.Flow<List<Animal>>
    fun observeAnimalById(animalId: AnimalId): kotlinx.coroutines.flow.Flow<Animal?>
    suspend fun checkTagConflict(farmerId: FarmerId, tagNumber: String, excludeId: AnimalId? = null): TagConflict
    suspend fun upsertAnimal(animal: Animal): Result<Unit>
    suspend fun replaceTag(animalId: AnimalId, newTag: String, nowEpochMs: Long): Result<Unit>
    suspend fun softDeleteAnimal(animalId: AnimalId, nowEpochMs: Long): Result<Unit>
    suspend fun restoreFromTrash(animalId: AnimalId, overrideName: String? = null): RestoreResult
    suspend fun searchOffline(farmerId: FarmerId, query: String): List<Animal> // <50ms target
}

interface ShedRepository {
    fun observeSheds(farmerId: FarmerId): kotlinx.coroutines.flow.Flow<List<Shed>>
    suspend fun upsertShed(shed: Shed): Result<Unit>
    suspend fun softDeleteShed(shedId: ShedId, nowEpochMs: Long): Result<Unit> // Fails if active animals > 0
}

interface DraftRepository {
    suspend fun getDraft(farmerId: FarmerId, formType: String, targetEntityId: String = "NEW"): FormDraft?
    suspend fun upsertDraftNonCancellable(draft: FormDraft)
    suspend fun deleteDraft(farmerId: FarmerId, formType: String, targetEntityId: String = "NEW")
}

interface BackupRepository {
    suspend fun createLocalBackup(farmerId: FarmerId, type: BackupType): Result<BackupRecord>
    suspend fun restoreFromBundle(zipOrJsonUri: String, confirmationToken: String): Result<Unit>
}
```

---

## 2. `data/` Contracts (`com.vghost.dairysathiapp.data.local`)

### 2.1 Room `@Entity` & `@Fts4` Definitions (`version = 3` / `schema_v3.2.0`)
```kotlin
package com.vghost.dairysathiapp.data.local.entity

@Entity(tableName = "farmers")
data class FarmerEntity(
    @PrimaryKey @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "owner_name") val ownerName: String,
    @ColumnInfo(name = "farm_name") val farmName: String?,
    val village: String?,
    @ColumnInfo(name = "coop_name") val coopName: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey @ColumnInfo(name = "pref_id") val prefId: Int = 1,
    @ColumnInfo(name = "active_farmer_id") val activeFarmerId: String,
    @ColumnInfo(name = "locale_code") val localeCode: String = "gu-IN",
    @ColumnInfo(name = "theme_mode") val themeMode: String = "SUNLIGHT_FLAT",
    @ColumnInfo(name = "form_mode") val formMode: String = "QUICK",
    @ColumnInfo(name = "fab_size") val fabSize: String = "NORMAL",
    @ColumnInfo(name = "pinned_quick_actions_json") val pinnedQuickActionsJson: String,
    @ColumnInfo(name = "alert_lead_days_json") val alertLeadDaysJson: String,
    @ColumnInfo(name = "pin_hash") val pinHash: String? = null,
    @ColumnInfo(name = "pin_salt") val pinSalt: String? = null,
    @ColumnInfo(name = "biometric_enabled") val biometricEnabled: Boolean = false,
    @ColumnInfo(name = "auto_lock_minutes") val autoLockMinutes: Int = 15,
    @ColumnInfo(name = "last_backgrounded_epoch_ms") val lastBackgroundedEpochMs: Long? = null,
    @ColumnInfo(name = "is_locked") val isLocked: Boolean = false,
    @ColumnInfo(name = "failed_pin_attempts") val failedPinAttempts: Int = 0,
    @ColumnInfo(name = "lockout_until_epoch_ms") val lockoutUntilEpochMs: Long? = null,
    @ColumnInfo(name = "backup_retention_count") val backupRetentionCount: Int = 5,
    @ColumnInfo(name = "drive_backup_enabled") val driveBackupEnabled: Boolean = false,
    @ColumnInfo(name = "onboarding_completed") val onboardingCompleted: Boolean = false
)

@Entity(
    tableName = "sheds",
    foreignKeys = [ForeignKey(entity = FarmerEntity::class, parentColumns = ["farmer_id"], childColumns = ["farmer_id"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("farmer_id"), Index(value = ["farmer_id", "name"], unique = true)] // enforced active-unique via DAO/partial index in migration
)
data class ShedEntity(
    @PrimaryKey @ColumnInfo(name = "shed_id") val shedId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    val name: String,
    val description: String?,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false
)

@Entity(
    tableName = "animals",
    foreignKeys = [
        ForeignKey(entity = FarmerEntity::class, parentColumns = ["farmer_id"], childColumns = ["farmer_id"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = AnimalEntity::class, parentColumns = ["animal_id"], childColumns = ["mother_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = AnimalEntity::class, parentColumns = ["animal_id"], childColumns = ["father_id"], onDelete = ForeignKey.SET_NULL),
        ForeignKey(entity = ShedEntity::class, parentColumns = ["shed_id"], childColumns = ["shed_id"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [
        Index(value = ["farmer_id", "status", "species"]),
        Index("shed_id"), Index("mother_id"), Index("father_id")
        // Partial unique indexes created in RoomDatabase.Callback / Migration:
        // CREATE UNIQUE INDEX idx_animals_tag_unique ON animals(farmer_id, tag_number) WHERE tag_number IS NOT NULL
        // CREATE UNIQUE INDEX idx_animals_active_name_unique ON animals(farmer_id, name) WHERE status = 'ACTIVE'
    ]
)
data class AnimalEntity(
    @PrimaryKey @ColumnInfo(name = "animal_id") val animalId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "tag_number") val tagNumber: String?,
    @ColumnInfo(name = "previous_tags_json") val previousTagsJson: String = "[]",
    @ColumnInfo(name = "previous_tags_search") val previousTagsSearch: String = "",
    @ColumnInfo(name = "phonetic_tokens") val phoneticTokens: String = "",
    val name: String,
    val species: String,
    val breed: String,
    val sex: String,
    @ColumnInfo(name = "age_estimator_mode") val ageEstimatorMode: String,
    @ColumnInfo(name = "dob_epoch_day") val dobEpochDay: Long?,
    @ColumnInfo(name = "age_group") val ageGroup: String?,
    @ColumnInfo(name = "lactation_number") val lactationNumber: Int?,
    @ColumnInfo(name = "mother_id") val motherId: String?,
    @ColumnInfo(name = "father_id") val fatherId: String?,
    @ColumnInfo(name = "shed_id") val shedId: String?,
    @ColumnInfo(name = "repro_status") val reproStatus: String?,
    @ColumnInfo(name = "is_quarantined") val isQuarantined: Boolean = false,
    @ColumnInfo(name = "withdrawal_end_epoch_day") val withdrawalEndEpochDay: Long?,
    @ColumnInfo(name = "acquisition_type") val acquisitionType: String,
    @ColumnInfo(name = "purchase_date_epoch_day") val purchaseDateEpochDay: Long?,
    @ColumnInfo(name = "is_grandfathered") val isGrandfathered: Boolean = false,
    @ColumnInfo(name = "photo_path") val photoPath: String?,
    val status: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

@Fts4(contentEntity = AnimalEntity::class)
@Entity(tableName = "animals_fts")
data class AnimalFtsEntity(
    @ColumnInfo(name = "animal_id") val animalId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    val name: String,
    @ColumnInfo(name = "tag_number") val tagNumber: String?,
    @ColumnInfo(name = "previous_tags_search") val previousTagsSearch: String,
    val breed: String,
    @ColumnInfo(name = "phonetic_tokens") val phoneticTokens: String
)
```
*(Plus `DeletionMetadataEntity`, `FormDraftEntity`, `BackupRecordEntity`, and `FarmActivityEntity` matching Section 1.3 columns, `farmer_id` FKs, and indexes.)*

### 2.2 `DairySathiDatabase` & Media/Backup Adapters
```kotlin
@Database(
    entities = [
        FarmerEntity::class, UserPreferencesEntity::class, ShedEntity::class,
        AnimalEntity::class, AnimalFtsEntity::class, DeletionMetadataEntity::class,
        FormDraftEntity::class, BackupRecordEntity::class, FarmActivityEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class DairySathiDatabase : RoomDatabase() {
    // Configured with setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
    // Callback executes PRAGMA foreign_keys = ON and partial unique indexes
    abstract fun farmerDao(): FarmerDao
    abstract fun preferencesDao(): UserPreferencesDao
    abstract fun shedDao(): ShedDao
    abstract fun animalDao(): AnimalDao
    abstract fun deletionMetadataDao(): DeletionMetadataDao
    abstract fun formDraftDao(): FormDraftDao
    abstract fun backupRecordDao(): BackupRecordDao
    abstract fun farmActivityDao(): FarmActivityDao
}

interface PhotoCompressor {
    // Strips EXIF, scales, compresses JPEG/WebP to < 200 KB target (500 KB hard cap)
    suspend fun compressAndSave(sourceUri: android.net.Uri, animalId: AnimalId): Result<String>
}
```

---

## 3. `services/` (`WorkManager` Workers)
- `DailyBackupWorker(context, params)` — `PeriodicWorkRequest` (24h interval, `02:00 AM` flex window, `setRequiresBatteryNotLow(true)`). Runs `PRAGMA wal_checkpoint(TRUNCATE)`, writes ZIP/JSON, prunes beyond `1..10` retention, and if `driveBackupEnabled` enqueues `DriveUploadWorker`.
- `DriveUploadWorker(context, params)` — `OneTimeWorkRequest` with `NetworkType.CONNECTED`, uploads `backup_id` using `drive.file` scope.
- `TrashPurgeAndMaintenanceWorker(context, params)` — Purges `deletion_metadata` + `TRASHED` rows where `purge_after <= now`, deletes expired `form_drafts` (`>7d`) and `PRE_ACTION` backups (`>7d`), and ratchets `animals.is_grandfathered = 1` where `purchase_date_epoch_day + 7 <= today`.

---

## 4. `ui/` Contracts (`com.vghost.dairysathiapp.ui`)

### 4.1 Barn Theme & Chrome Scaffolding
```kotlin
data class BarnColors(
    val canvas: Color,           // #FFFFFF (Sunlight) | #000000 (Night)
    val cardSurface: Color,      // #F8FAFC | #1A0505
    val primaryText: Color,      // #111827 | #FCA5A5 (>= 7:1)
    val secondaryText: Color,    // #374151 | #FCA5A5
    val structuralBorder: Color, // #111827 | #7F1D1D (2.dp)
    val dividerBorder: Color,    // #CBD5E1 | #7F1D1D (1.dp)
    val fabContainer: Color,     // #111827 | #F59E0B (Amber)
    val fabContent: Color,       // #FFFFFF | #000000
    val isNightVision: Boolean
)

data class BottomNavDestination(
    val route: String,
    val labelResKey: String,
    val icon: ImageVector,
    val isReadOnlyStub: Boolean = false // True for Tab 3 Breeding & Health in Slice 1
)
// 4 items in Slice 1 MVP; V2 appends 5th item cleanly with Modifier.weight(1f)
```

### 4.2 MVI Screen Contracts (`Screen` + stateless `ScreenContent` + `ViewModel`)
Every Slice 1 screen follows `State` (`@Immutable`), `Action` (`sealed interface`), and `Event` (`Channel<Event>`):
- **Onboarding (`OnboardingViewModel`):** `OnboardingState(step: Int, selectedLocale: BarnLocale, ownerName: String, farmName: String, village: String, coopName: String, showSpotlight: Boolean, canProceed: Boolean)`
- **App Lock (`AppLockViewModel`):** `AppLockState(isLocked: Boolean, biometricAvailable: Boolean, remainingAttempts: Int, lockoutRemainingSec: Long)`
- **Home (`HomeViewModel`):** `HomeState(census: HerdCensusSummary, reproMatrix: ReproMatrixSummary, alerts: List<BarnAlert>, activities: List<FarmActivityItem>, isNightVision: Boolean)`
- **Animal List (`AnimalListViewModel`):** `AnimalListState(selectedTab: AnimalTab, searchQuery: String, activeFilters: AnimalListFilter, animals: List<AnimalListItem>, searchLatencyMs: Long)`
- **Animal Form (`AnimalFormViewModel`):** `AnimalFormState(mode: FormMode, draftRestorable: Boolean, speciesLocked: Boolean, tagConflict: TagConflict, nameError: String?, ...)` — triggers `NonCancellable` draft flush on `ON_STOP` / `onCleared()`.
- **Animal Profile (`AnimalDetailViewModel`):** `AnimalDetailState(animal: Animal?, dehorningEligibility: DehorningEligibility, isReadOnlyArchived: Boolean, isMaleExcluded: Boolean, activities: List<FarmActivityItem>)`
- **Trash (`TrashViewModel`):** `TrashState(items: List<TrashedAnimalItem>, pendingRestoreCollision: RestoreResult.NameCollision?)`
- **Settings (`SettingsViewModel`):** `SettingsState(profile: FarmerProfile, prefs: UserPreferences, sheds: List<Shed>, backupRecords: List<BackupRecord>)`
