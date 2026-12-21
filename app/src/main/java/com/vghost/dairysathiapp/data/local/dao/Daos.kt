package com.vghost.dairysathiapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.BackupRecordEntity
import com.vghost.dairysathiapp.data.local.entity.DeletionMetadataEntity
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(farmer: FarmerEntity)

    @Query("SELECT * FROM farmers WHERE farmer_id = :farmerId LIMIT 1")
    suspend fun getById(farmerId: String): FarmerEntity?

    @Query("SELECT * FROM farmers")
    suspend fun getAll(): List<FarmerEntity>
}

@Dao
interface UserPreferencesDao {
    @Deprecated("Use column-scoped update* methods or insertIfAbsent instead of REPLACE upsert")
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(prefs: UserPreferencesEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(prefs: UserPreferencesEntity): Long

    @Query("SELECT * FROM user_preferences WHERE pref_id = 1")
    fun observe(): Flow<UserPreferencesEntity?>

    @Query("SELECT * FROM user_preferences WHERE pref_id = 1")
    suspend fun get(): UserPreferencesEntity?

    @Query("UPDATE user_preferences SET theme_mode = :themeMode WHERE pref_id = 1")
    suspend fun updateThemeMode(themeMode: String): Int

    @Query("UPDATE user_preferences SET locale_code = :localeCode WHERE pref_id = 1")
    suspend fun updateLocaleCode(localeCode: String): Int

    @Query("UPDATE user_preferences SET fab_size = :fabSize WHERE pref_id = 1")
    suspend fun updateFabSize(fabSize: String): Int

    @Query("UPDATE user_preferences SET form_mode = :formMode WHERE pref_id = 1")
    suspend fun updateFormMode(formMode: String): Int

    @Query("UPDATE user_preferences SET pinned_quick_actions_json = :pinnedJson WHERE pref_id = 1")
    suspend fun updatePinnedQuickActions(pinnedJson: String): Int

    @Query("UPDATE user_preferences SET dashboard_layout_json = :layoutJson WHERE pref_id = 1")
    suspend fun updateDashboardLayoutJson(layoutJson: String): Int

    @Query("UPDATE user_preferences SET dashboard_view_mode = :viewMode WHERE pref_id = 1")
    suspend fun updateDashboardViewMode(viewMode: String): Int

    @Query("UPDATE user_preferences SET show_fertility_pct = :show WHERE pref_id = 1")
    suspend fun updateShowFertilityPct(show: Boolean): Int

    @Query("UPDATE user_preferences SET show_species_icons = :show WHERE pref_id = 1")
    suspend fun updateShowSpeciesIcons(show: Boolean): Int

    @Query("UPDATE user_preferences SET dashboard_alert_count = :count WHERE pref_id = 1")
    suspend fun updateDashboardAlertCount(count: Int): Int

    @Query("UPDATE user_preferences SET fab_position = :position WHERE pref_id = 1")
    suspend fun updateFabPosition(position: String): Int

    @Query("UPDATE user_preferences SET fab_context_awareness = :enabled WHERE pref_id = 1")
    suspend fun updateFabContextAwareness(enabled: Boolean): Int

    @Query(
        """
        UPDATE user_preferences
        SET dashboard_layout_json = :layoutJson,
            dashboard_view_mode = :viewMode,
            show_fertility_pct = :showFertilityPct,
            show_species_icons = :showSpeciesIcons,
            dashboard_alert_count = :alertCount,
            fab_position = :fabPosition,
            fab_context_awareness = :fabContextAwareness
        WHERE pref_id = 1
        """
    )
    suspend fun updateDashboardAndFabPreferences(
        layoutJson: String,
        viewMode: String,
        showFertilityPct: Boolean,
        showSpeciesIcons: Boolean,
        alertCount: Int,
        fabPosition: String,
        fabContextAwareness: Boolean
    ): Int

    @Query("UPDATE user_preferences SET backup_retention_count = :count WHERE pref_id = 1")
    suspend fun updateBackupRetentionCount(count: Int): Int

    @Query("UPDATE user_preferences SET drive_backup_enabled = :enabled WHERE pref_id = 1")
    suspend fun updateDriveBackupEnabled(enabled: Boolean): Int

    @Query(
        """
        UPDATE user_preferences
        SET active_farmer_id = :farmerId,
            locale_code = :localeCode,
            theme_mode = :themeMode,
            onboarding_completed = 1
        WHERE pref_id = 1
        """
    )
    suspend fun updateOnboardingCompleted(
        farmerId: String,
        localeCode: String,
        themeMode: String
    ): Int

    @Query(
        """
        UPDATE user_preferences
        SET pin_hash = :pinHash,
            pin_salt = :pinSalt,
            failed_pin_attempts = 0,
            lockout_until_epoch_ms = NULL,
            is_locked = 0,
            last_backgrounded_epoch_ms = NULL
        WHERE pref_id = 1
        """
    )
    suspend fun updatePinConfigured(pinHash: String, pinSalt: String): Int

    @Query("UPDATE user_preferences SET biometric_enabled = :enabled WHERE pref_id = 1")
    suspend fun updateBiometricEnabled(enabled: Boolean): Int

    @Query("UPDATE user_preferences SET last_backgrounded_epoch_ms = :epochMs WHERE pref_id = 1")
    suspend fun updateLastBackgrounded(epochMs: Long): Int

    @Query("UPDATE user_preferences SET is_locked = :locked WHERE pref_id = 1")
    suspend fun updateIsLocked(locked: Boolean): Int

    @Query(
        """
        UPDATE user_preferences
        SET is_locked = 0,
            failed_pin_attempts = 0,
            lockout_until_epoch_ms = NULL,
            last_backgrounded_epoch_ms = NULL
        WHERE pref_id = 1
        """
    )
    suspend fun updateUnlocked(): Int

    @Query(
        """
        UPDATE user_preferences
        SET is_locked = 1,
            failed_pin_attempts = :attempts,
            lockout_until_epoch_ms = :lockoutUntilEpochMs
        WHERE pref_id = 1
        """
    )
    suspend fun updateFailedPinAttempt(attempts: Int, lockoutUntilEpochMs: Long?): Int
}

@Dao
interface ShedDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(shed: ShedEntity)

    @Query("SELECT * FROM sheds WHERE farmer_id = :farmerId AND is_deleted = 0 ORDER BY sort_order ASC, name ASC")
    fun observeActiveSheds(farmerId: String): Flow<List<ShedEntity>>

    @Query("SELECT * FROM sheds WHERE shed_id = :shedId LIMIT 1")
    suspend fun getById(shedId: String): ShedEntity?

    @Query("SELECT * FROM sheds WHERE farmer_id = :farmerId ORDER BY sort_order ASC, name ASC")
    suspend fun getAllForFarmer(farmerId: String): List<ShedEntity>

    @Query("DELETE FROM sheds WHERE farmer_id = :farmerId")
    suspend fun deleteAllForFarmer(farmerId: String)

    @Query("UPDATE sheds SET is_deleted = 1 WHERE shed_id = :shedId")
    suspend fun markDeleted(shedId: String)
}

@Dao
interface AnimalDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(animal: AnimalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(animal: AnimalEntity)

    @androidx.room.Update
    suspend fun update(animal: AnimalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(animals: List<AnimalEntity>)

    @Query("SELECT * FROM animals WHERE farmer_id = :farmerId AND status != 'TRASHED' ORDER BY updated_at DESC")
    fun observeByFarmer(farmerId: String): Flow<List<AnimalEntity>>

    @Query("SELECT * FROM animals WHERE animal_id = :animalId AND farmer_id = :farmerId LIMIT 1")
    fun observeById(farmerId: String, animalId: String): Flow<AnimalEntity?>

    @Query("SELECT * FROM animals WHERE animal_id = :animalId AND farmer_id = :farmerId LIMIT 1")
    suspend fun getById(farmerId: String, animalId: String): AnimalEntity?

    @Query("SELECT * FROM animals WHERE farmer_id = :farmerId AND tag_number = :tagNumber LIMIT 1")
    suspend fun findByTagNumber(farmerId: String, tagNumber: String): AnimalEntity?

    @Query("SELECT COUNT(*) FROM animals WHERE farmer_id = :farmerId AND name = :name AND status = 'ACTIVE'")
    suspend fun countActiveByName(farmerId: String, name: String): Int

    @Query("SELECT COUNT(*) FROM animals WHERE shed_id = :shedId AND status = 'ACTIVE'")
    suspend fun countActiveInShed(shedId: String): Int

    @Query("UPDATE animals SET status = :status, updated_at = :updatedAt WHERE animal_id = :animalId AND farmer_id = :farmerId")
    suspend fun updateStatus(farmerId: String, animalId: String, status: String, updatedAt: Long)

    @Query("UPDATE animals SET status = 'ACTIVE', name = :name, updated_at = :updatedAt WHERE animal_id = :animalId AND farmer_id = :farmerId")
    suspend fun restoreActive(farmerId: String, animalId: String, name: String, updatedAt: Long)

    @Query(
        """
        UPDATE animals
        SET tag_number = :newTag,
            previous_tags_json = :previousTagsJson,
            previous_tags_search = :previousTagsSearch,
            phonetic_tokens = :phoneticTokens,
            updated_at = :updatedAt
        WHERE animal_id = :animalId AND farmer_id = :farmerId
        """
    )
    suspend fun replaceTagFields(
        farmerId: String,
        animalId: String,
        newTag: String,
        previousTagsJson: String,
        previousTagsSearch: String,
        phoneticTokens: String,
        updatedAt: Long
    )

    @Query(
        """
        SELECT animals.* FROM animals
        JOIN animals_fts ON animals.rowid = animals_fts.rowid
        WHERE animals_fts MATCH :ftsQuery
          AND animals.farmer_id = :farmerId
          AND animals.status != 'TRASHED'
        ORDER BY animals.updated_at DESC
        LIMIT :limit
        """
    )
    suspend fun searchFts(farmerId: String, ftsQuery: String, limit: Int = 200): List<AnimalEntity>

    @Query("SELECT * FROM animals WHERE farmer_id = :farmerId AND status != 'TRASHED' LIMIT :limit")
    suspend fun listNonTrashedBounded(farmerId: String, limit: Int = 200): List<AnimalEntity>

    @Query("SELECT * FROM animals WHERE farmer_id = :farmerId AND status != 'TRASHED' AND LOWER(phonetic_tokens) LIKE :prefixPattern LIMIT :limit")
    suspend fun listNonTrashedByPrefix(farmerId: String, prefixPattern: String, limit: Int = 200): List<AnimalEntity>

    @Query("SELECT * FROM animals WHERE farmer_id = :farmerId AND status = 'TRASHED' ORDER BY updated_at DESC")
    suspend fun getTrashedForFarmer(farmerId: String): List<AnimalEntity>

    @Query("SELECT * FROM animals WHERE farmer_id = :farmerId ORDER BY created_at ASC")
    suspend fun getAllForFarmer(farmerId: String): List<AnimalEntity>

    @Query("DELETE FROM animals WHERE farmer_id = :farmerId")
    suspend fun deleteAllForFarmer(farmerId: String)

    @Query(
        """
        UPDATE animals
        SET is_grandfathered = 1
        WHERE acquisition_type = 'PURCHASED'
          AND purchase_date_epoch_day IS NOT NULL
          AND purchase_date_epoch_day + 7 <= :todayEpochDay
          AND is_grandfathered = 0
        """
    )
    suspend fun ratchetGrandfathered(todayEpochDay: Long)

    @Query("DELETE FROM animals WHERE animal_id IN (:animalIds)")
    suspend fun deleteByIds(animalIds: List<String>)
}

@Dao
interface DeletionMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(metadata: DeletionMetadataEntity)

    @Query("SELECT * FROM deletion_metadata WHERE farmer_id = :farmerId AND restored_at IS NULL ORDER BY deleted_at DESC")
    suspend fun getPendingForFarmer(farmerId: String): List<DeletionMetadataEntity>

    @Query("SELECT * FROM deletion_metadata WHERE farmer_id = :farmerId")
    suspend fun getAllForFarmer(farmerId: String): List<DeletionMetadataEntity>

    @Query("UPDATE deletion_metadata SET restored_at = :restoredAt WHERE entity_id = :entityId AND restored_at IS NULL")
    suspend fun markRestored(entityId: String, restoredAt: Long)

    @Query("SELECT * FROM deletion_metadata WHERE entity_type = 'ANIMAL' AND restored_at IS NULL AND purge_after <= :nowEpochMs")
    suspend fun getExpiredAnimals(nowEpochMs: Long): List<DeletionMetadataEntity>

    @Query("DELETE FROM deletion_metadata WHERE deletion_id IN (:deletionIds)")
    suspend fun deleteByIds(deletionIds: List<String>)
}

@Dao
interface FormDraftDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(draft: FormDraftEntity)

    @Query("SELECT * FROM form_drafts WHERE farmer_id = :farmerId AND form_type = :formType AND target_entity_id = :targetEntityId LIMIT 1")
    suspend fun getDraft(farmerId: String, formType: String, targetEntityId: String): FormDraftEntity?

    @Query("DELETE FROM form_drafts WHERE farmer_id = :farmerId AND form_type = :formType AND target_entity_id = :targetEntityId")
    suspend fun deleteDraft(farmerId: String, formType: String, targetEntityId: String)

    @Query("DELETE FROM form_drafts WHERE expires_at <= :nowEpochMs")
    suspend fun deleteExpired(nowEpochMs: Long)
}

@Dao
interface BackupRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: BackupRecordEntity)

    @Query("SELECT * FROM backup_records WHERE farmer_id = :farmerId ORDER BY created_at DESC")
    suspend fun getForFarmer(farmerId: String): List<BackupRecordEntity>

    @Query("SELECT * FROM backup_records WHERE farmer_id = :farmerId AND backup_type = :backupType ORDER BY created_at DESC")
    suspend fun getByTypeForFarmer(farmerId: String, backupType: String): List<BackupRecordEntity>

    @Query("DELETE FROM backup_records WHERE backup_id IN (:backupIds)")
    suspend fun deleteByIds(backupIds: List<String>)

    @Query("DELETE FROM backup_records WHERE expires_at IS NOT NULL AND expires_at <= :nowEpochMs")
    suspend fun deleteExpired(nowEpochMs: Long)
}

@Dao
interface FarmActivityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(activity: FarmActivityEntity)

    @Query("SELECT * FROM farm_activities WHERE farmer_id = :farmerId ORDER BY occurred_at DESC LIMIT :limit")
    fun observeRecent(farmerId: String, limit: Int = 50): Flow<List<FarmActivityEntity>>

    @Query("SELECT * FROM farm_activities WHERE farmer_id = :farmerId ORDER BY occurred_at DESC")
    suspend fun getForFarmer(farmerId: String): List<FarmActivityEntity>
}
