package com.vghost.dairysathiapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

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
    @ColumnInfo(name = "pinned_quick_actions_json") val pinnedQuickActionsJson: String = "[]",
    @ColumnInfo(name = "alert_lead_days_json") val alertLeadDaysJson: String = "{}",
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
    @ColumnInfo(name = "onboarding_completed") val onboardingCompleted: Boolean = false,
    @ColumnInfo(name = "dashboard_layout_json") val dashboardLayoutJson: String = "[]",
    @ColumnInfo(name = "dashboard_view_mode") val dashboardViewMode: String = "STANDARD",
    @ColumnInfo(name = "show_fertility_pct") val showFertilityPct: Boolean = true,
    @ColumnInfo(name = "show_species_icons") val showSpeciesIcons: Boolean = true,
    @ColumnInfo(name = "dashboard_alert_count") val dashboardAlertCount: Int = 6,
    @ColumnInfo(name = "fab_position") val fabPosition: String = "RIGHT",
    @ColumnInfo(name = "fab_context_awareness") val fabContextAwareness: Boolean = true
)

@Entity(
    tableName = "sheds",
    foreignKeys = [
        ForeignKey(
            entity = FarmerEntity::class,
            parentColumns = ["farmer_id"],
            childColumns = ["farmer_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("farmer_id")]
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
        ForeignKey(
            entity = FarmerEntity::class,
            parentColumns = ["farmer_id"],
            childColumns = ["farmer_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["animal_id"],
            childColumns = ["mother_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["animal_id"],
            childColumns = ["father_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = ShedEntity::class,
            parentColumns = ["shed_id"],
            childColumns = ["shed_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["farmer_id", "status", "species"]),
        Index(value = ["farmer_id", "status", "sex", "age_group"], name = "idx_animals_farmer_status_sex_age"),
        Index(value = ["farmer_id", "species", "breed", "status"], name = "idx_animals_farmer_species_breed_status"),
        Index("shed_id"),
        Index("mother_id"),
        Index("father_id")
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
    // ---------- v4 additive breeding columns ----------
    @ColumnInfo(name = "date_of_entry_epoch_day") val dateOfEntryEpochDay: Long? = null,
    @ColumnInfo(name = "total_calvings") val totalCalvings: Int = 0,
    @ColumnInfo(name = "days_in_milk") val daysInMilk: Int = 0,
    @ColumnInfo(name = "last_breeding_date_epoch_day") val lastBreedingDateEpochDay: Long? = null,
    @ColumnInfo(name = "last_heat_date_epoch_day") val lastHeatDateEpochDay: Long? = null,
    @ColumnInfo(name = "last_calving_date_epoch_day") val lastCalvingDateEpochDay: Long? = null,
    @ColumnInfo(name = "expected_calving_date_epoch_day") val expectedCalvingDateEpochDay: Long? = null,
    @ColumnInfo(name = "conception_date_epoch_day") val conceptionDateEpochDay: Long? = null,
    @ColumnInfo(name = "dry_date_epoch_day") val dryDateEpochDay: Long? = null,
    @ColumnInfo(name = "breeding_attempts") val breedingAttempts: Int = 0,
    @ColumnInfo(name = "consecutive_ai_failures") val consecutiveAiFailures: Int = 0,
    @ColumnInfo(name = "repeat_breeder_flag") val repeatBreederFlag: Boolean = false,
    @ColumnInfo(name = "lifetime_pregnancy_loss_count") val lifetimePregnancyLossCount: Int = 0,
    @ColumnInfo(name = "last_pregnancy_loss_date_epoch_day") val lastPregnancyLossDateEpochDay: Long? = null,
    @ColumnInfo(name = "last_pregnancy_loss_phase") val lastPregnancyLossPhase: String? = null,
    @ColumnInfo(name = "earliest_rebreed_date_epoch_day") val earliestRebreedDateEpochDay: Long? = null,
    @ColumnInfo(name = "economic_flag") val economicFlag: Int = 0,
    @ColumnInfo(name = "lactation_type") val lactationType: String? = null,
    @ColumnInfo(name = "dry_ended_early") val dryEndedEarly: Boolean = false,
    @ColumnInfo(name = "dry_ended_early_reason") val dryEndedEarlyReason: String? = null,
    @ColumnInfo(name = "exit_reason") val exitReason: String? = null,
    @ColumnInfo(name = "exit_date_epoch_day") val exitDateEpochDay: Long? = null,
    @ColumnInfo(name = "barren_reason") val barrenReason: String? = null,
    @ColumnInfo(name = "barren_marked_epoch_day") val barrenMarkedEpochDay: Long? = null,
    // ---------- v5 additive health, withdrawal & quarantine columns ----------
    @ColumnInfo(name = "meat_withdrawal_until_epoch_day") val meatWithdrawalUntilEpochDay: Long? = null,
    @ColumnInfo(name = "quarantine_reason") val quarantineReason: String? = null,
    @ColumnInfo(name = "quarantine_start_epoch_day") val quarantineStartEpochDay: Long? = null,
    @ColumnInfo(name = "quarantine_cleared_epoch_day") val quarantineClearedEpochDay: Long? = null,
    @ColumnInfo(name = "quarantine_clearance_note") val quarantineClearanceNote: String? = null,
    @ColumnInfo(name = "health_score") val healthScore: Int = 100,
    @ColumnInfo(name = "last_health_check_epoch_day") val lastHealthCheckEpochDay: Long? = null,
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

@Entity(
    tableName = "deletion_metadata",
    foreignKeys = [
        ForeignKey(
            entity = FarmerEntity::class,
            parentColumns = ["farmer_id"],
            childColumns = ["farmer_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["farmer_id", "purge_after"])]
)
data class DeletionMetadataEntity(
    @PrimaryKey @ColumnInfo(name = "deletion_id") val deletionId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "entity_type") val entityType: String,
    @ColumnInfo(name = "entity_id") val entityId: String,
    @ColumnInfo(name = "parent_entity_id") val parentEntityId: String?,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long,
    @ColumnInfo(name = "purge_after") val purgeAfter: Long,
    @ColumnInfo(name = "cascade_payload_json") val cascadePayloadJson: String,
    @ColumnInfo(name = "restored_at") val restoredAt: Long? = null
)

@Entity(
    tableName = "form_drafts",
    foreignKeys = [
        ForeignKey(
            entity = FarmerEntity::class,
            parentColumns = ["farmer_id"],
            childColumns = ["farmer_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["farmer_id", "form_type", "target_entity_id"], unique = true)]
)
data class FormDraftEntity(
    @PrimaryKey @ColumnInfo(name = "draft_id") val draftId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "form_type") val formType: String,
    @ColumnInfo(name = "target_entity_id") val targetEntityId: String = "NEW",
    @ColumnInfo(name = "payload_json") val payloadJson: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "expires_at") val expiresAt: Long
)

@Entity(
    tableName = "backup_records",
    foreignKeys = [
        ForeignKey(
            entity = FarmerEntity::class,
            parentColumns = ["farmer_id"],
            childColumns = ["farmer_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["farmer_id", "backup_type", "created_at"])]
)
data class BackupRecordEntity(
    @PrimaryKey @ColumnInfo(name = "backup_id") val backupId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "backup_type") val backupType: String,
    @ColumnInfo(name = "file_path") val filePath: String,
    @ColumnInfo(name = "schema_version") val schemaVersion: String,
    @ColumnInfo(name = "checksum_sha256") val checksumSha256: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "expires_at") val expiresAt: Long? = null
)

@Entity(
    tableName = "farm_activities",
    foreignKeys = [
        ForeignKey(
            entity = FarmerEntity::class,
            parentColumns = ["farmer_id"],
            childColumns = ["farmer_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AnimalEntity::class,
            parentColumns = ["animal_id"],
            childColumns = ["animal_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["farmer_id", "occurred_at"]),
        Index("animal_id")
    ]
)
data class FarmActivityEntity(
    @PrimaryKey @ColumnInfo(name = "activity_id") val activityId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "animal_id") val animalId: String?,
    @ColumnInfo(name = "activity_type") val activityType: String,
    @ColumnInfo(name = "summary_key") val summaryKey: String,
    @ColumnInfo(name = "summary_args_json") val summaryArgsJson: String?,
    @ColumnInfo(name = "occurred_at") val occurredAt: Long
)
