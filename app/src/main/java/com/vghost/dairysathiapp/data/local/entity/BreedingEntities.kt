package com.vghost.dairysathiapp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity

// Common audit columns shared by every v4 operational entity:
// farmer_id (FK), created_at, updated_at, user_recorded_at, server_normalized_at,
// firebase_synced, device_last_modified, is_deleted.

@Entity(
    tableName = "production_status",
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
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("farmer_id"),
        Index("animal_id"),
        Index(value = ["animal_id", "dimension"])
    ]
)
data class ProductionStatusEntity(
    @PrimaryKey @ColumnInfo(name = "production_id") val productionId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "animal_id") val animalId: String,
    @ColumnInfo(name = "dimension") val dimension: String,
    @ColumnInfo(name = "stage") val stage: String = "NA",
    @ColumnInfo(name = "is_active") val isActive: Boolean = false,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)

@Entity(
    tableName = "heat_records",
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
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("farmer_id"),
        Index("animal_id"),
        Index(value = ["farmer_id", "animal_id", "heat_date_epoch_day"])
    ]
)
data class HeatRecordEntity(
    @PrimaryKey @ColumnInfo(name = "heat_id") val heatId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "animal_id") val animalId: String,
    @ColumnInfo(name = "heat_date_epoch_day") val heatDateEpochDay: Long,
    @ColumnInfo(name = "intensity") val intensity: String,
    @ColumnInfo(name = "symptoms_json") val symptomsJson: String = "[]",
    @ColumnInfo(name = "entry_method") val entryMethod: String = "MANUAL",
    val notes: String? = null,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)

@Entity(
    tableName = "ai_records",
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
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = HeatRecordEntity::class,
            parentColumns = ["heat_id"],
            childColumns = ["heat_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("farmer_id"),
        Index("animal_id"),
        Index("heat_id"),
        Index(value = ["farmer_id", "animal_id", "ai_date_epoch_day"])
    ]
)
data class AiRecordEntity(
    @PrimaryKey @ColumnInfo(name = "ai_id") val aiId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "animal_id") val animalId: String,
    @ColumnInfo(name = "heat_id") val heatId: String?,
    @ColumnInfo(name = "ai_date_epoch_day") val aiDateEpochDay: Long,
    @ColumnInfo(name = "semen_type") val semenType: String,
    @ColumnInfo(name = "bull_type") val bullType: String?,
    @ColumnInfo(name = "sire_id") val sireId: String?,
    @ColumnInfo(name = "cost_paise") val costPaise: Long? = null,
    val notes: String? = null,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)

@Entity(
    tableName = "pregnancy_tests",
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
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AiRecordEntity::class,
            parentColumns = ["ai_id"],
            childColumns = ["linked_ai_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("farmer_id"),
        Index("animal_id"),
        Index("linked_ai_id")
    ]
)
data class PregnancyTestEntity(
    @PrimaryKey @ColumnInfo(name = "test_id") val testId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "animal_id") val animalId: String,
    @ColumnInfo(name = "linked_ai_id") val linkedAiId: String?,
    @ColumnInfo(name = "pd_date_epoch_day") val pdDateEpochDay: Long,
    @ColumnInfo(name = "days_post_ai") val daysPostAi: Int,
    @ColumnInfo(name = "outcome") val outcome: String,
    @ColumnInfo(name = "result") val result: String,
    val notes: String? = null,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)

@Entity(
    tableName = "calving_records",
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
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AiRecordEntity::class,
            parentColumns = ["ai_id"],
            childColumns = ["linked_ai_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("farmer_id"),
        Index("animal_id"),
        Index("linked_ai_id")
    ]
)
data class CalvingRecordEntity(
    @PrimaryKey @ColumnInfo(name = "calving_id") val calvingId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "animal_id") val animalId: String,
    @ColumnInfo(name = "linked_ai_id") val linkedAiId: String?,
    @ColumnInfo(name = "calving_date_epoch_day") val calvingDateEpochDay: Long,
    @ColumnInfo(name = "calving_type") val calvingType: String,
    @ColumnInfo(name = "calf_count_type") val calfCountType: String,
    @ColumnInfo(name = "calf_birth_status") val calfBirthStatus: String,
    @ColumnInfo(name = "post_calving_health") val postCalvingHealth: String,
    val notes: String? = null,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)

@Entity(
    tableName = "calf_details",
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
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CalvingRecordEntity::class,
            parentColumns = ["calving_id"],
            childColumns = ["calving_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("farmer_id"),
        Index("animal_id"),
        Index("calving_id")
    ]
)
data class CalfDetailEntity(
    @PrimaryKey @ColumnInfo(name = "calf_detail_id") val calfDetailId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "animal_id") val animalId: String,
    @ColumnInfo(name = "calving_id") val calvingId: String?,
    @ColumnInfo(name = "calf_animal_id") val calfAnimalId: String?,
    @ColumnInfo(name = "calf_name") val calfName: String?,
    @ColumnInfo(name = "calf_birth_status") val calfBirthStatus: String?,
    val notes: String? = null,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)

@Entity(
    tableName = "data_integrity_log",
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
data class DataIntegrityLogEntity(
    @PrimaryKey @ColumnInfo(name = "log_id") val logId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "entity_type") val entityType: String,
    @ColumnInfo(name = "entity_id") val entityId: String?,
    @ColumnInfo(name = "check_category") val checkCategory: String,
    @ColumnInfo(name = "severity") val severity: String,
    @ColumnInfo(name = "description_json") val descriptionJson: String = "{}",
    @ColumnInfo(name = "detected_at_epoch_day") val detectedAtEpochDay: Long,
    @ColumnInfo(name = "resolved_at_epoch_day") val resolvedAtEpochDay: Long? = null,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)

@Entity(
    tableName = "dismissed_alerts_archive",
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
data class DismissedAlertArchiveEntity(
    @PrimaryKey @ColumnInfo(name = "archive_id") val archiveId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "alert_id") val alertId: String,
    @ColumnInfo(name = "animal_id") val animalId: String?,
    @ColumnInfo(name = "dismissed_at_epoch_day") val dismissedAtEpochDay: Long,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)

@Entity(
    tableName = "financial_transactions",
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
        Index("farmer_id"),
        Index("animal_id")
    ]
)
data class FinancialTransactionEntity(
    @PrimaryKey @ColumnInfo(name = "transaction_id") val transactionId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "animal_id") val animalId: String?,
    @ColumnInfo(name = "transaction_type") val transactionType: String,
    @ColumnInfo(name = "amount_paise") val amountPaise: Long,
    @ColumnInfo(name = "is_auto_generated") val isAutoGenerated: Boolean = false,
    @ColumnInfo(name = "transaction_date_epoch_day") val transactionDateEpochDay: Long,
    @ColumnInfo(name = "reference_json") val referenceJson: String = "{}",
    val notes: String? = null,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)

@Entity(
    tableName = "edit_history",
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
data class EditHistoryEntity(
    @PrimaryKey @ColumnInfo(name = "history_id") val historyId: String,
    @ColumnInfo(name = "farmer_id") val farmerId: String,
    @ColumnInfo(name = "entity_type") val entityType: String,
    @ColumnInfo(name = "entity_id") val entityId: String,
    @ColumnInfo(name = "field_name") val fieldName: String,
    @ColumnInfo(name = "old_value_json") val oldValueJson: String = "{}",
    @ColumnInfo(name = "new_value_json") val newValueJson: String = "{}",
    @ColumnInfo(name = "edited_at_epoch_day") val editedAtEpochDay: Long,
    @ColumnInfo(name = "is_deleted") val isDeleted: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "user_recorded_at") val userRecordedAt: Long,
    @ColumnInfo(name = "server_normalized_at") val serverNormalizedAt: Long? = null,
    @ColumnInfo(name = "firebase_synced") val firebaseSynced: Boolean = false,
    @ColumnInfo(name = "device_last_modified") val deviceLastModified: Long
)
