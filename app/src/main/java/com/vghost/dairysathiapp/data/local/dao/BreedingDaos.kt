package com.vghost.dairysathiapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.CalvingRecordEntity
import com.vghost.dairysathiapp.data.local.entity.CalfDetailEntity
import com.vghost.dairysathiapp.data.local.entity.DataIntegrityLogEntity
import com.vghost.dairysathiapp.data.local.entity.DismissedAlertArchiveEntity
import com.vghost.dairysathiapp.data.local.entity.EditHistoryEntity
import com.vghost.dairysathiapp.data.local.entity.FinancialTransactionEntity
import com.vghost.dairysathiapp.data.local.entity.HeatRecordEntity
import com.vghost.dairysathiapp.data.local.entity.PregnancyTestEntity
import com.vghost.dairysathiapp.data.local.entity.ProductionStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductionStatusDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(status: ProductionStatusEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(status: ProductionStatusEntity)

    @Query("SELECT * FROM production_status WHERE animal_id = :animalId AND dimension = :dimension AND is_active = 1 AND is_deleted = 0 LIMIT 1")
    suspend fun getByAnimalDimension(animalId: String, dimension: String): ProductionStatusEntity?

    @Query("SELECT * FROM production_status WHERE animal_id = :animalId AND is_deleted = 0")
    suspend fun getAllForAnimal(animalId: String): List<ProductionStatusEntity>

    @Query("SELECT * FROM production_status WHERE farmer_id = :farmerId AND is_deleted = 0")
    suspend fun getAllForFarmer(farmerId: String): List<ProductionStatusEntity>

    @Query("UPDATE production_status SET is_active = 0 WHERE animal_id = :animalId AND dimension = :dimension AND is_deleted = 0")
    suspend fun deactivateDimension(animalId: String, dimension: String)

    @Query("DELETE FROM production_status WHERE animal_id = :animalId AND is_deleted = 0")
    suspend fun deleteAllForAnimal(animalId: String)
}

@Dao
interface HeatRecordDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(heat: HeatRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(heat: HeatRecordEntity)

    @Query("SELECT * FROM heat_records WHERE heat_id = :heatId LIMIT 1")
    suspend fun getById(heatId: String): HeatRecordEntity?

    @Query("SELECT * FROM heat_records WHERE animal_id = :animalId AND is_deleted = 0 ORDER BY heat_date_epoch_day DESC")
    suspend fun getForAnimal(animalId: String): List<HeatRecordEntity>

    @Query("SELECT * FROM heat_records WHERE farmer_id = :farmerId AND is_deleted = 0")
    suspend fun getAllForFarmer(farmerId: String): List<HeatRecordEntity>

    @Query("DELETE FROM heat_records WHERE heat_id IN (:heatIds)")
    suspend fun deleteByIds(heatIds: List<String>)
}

@Dao
interface AiRecordDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(ai: AiRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(ai: AiRecordEntity)

    @androidx.room.Update
    suspend fun update(ai: AiRecordEntity)

    @Query("SELECT * FROM ai_records WHERE ai_id = :aiId LIMIT 1")
    suspend fun getById(aiId: String): AiRecordEntity?

    @Query("SELECT * FROM ai_records WHERE animal_id = :animalId AND is_deleted = 0 ORDER BY ai_date_epoch_day DESC")
    suspend fun getForAnimal(animalId: String): List<AiRecordEntity>

    @Query("SELECT * FROM ai_records WHERE farmer_id = :farmerId AND is_deleted = 0")
    suspend fun getAllForFarmer(farmerId: String): List<AiRecordEntity>

    @Query("UPDATE ai_records SET is_deleted = 1 WHERE ai_id IN (:aiIds)")
    suspend fun softDeleteByIds(aiIds: List<String>)

    @Query("DELETE FROM ai_records WHERE ai_id IN (:aiIds)")
    suspend fun deleteByIds(aiIds: List<String>)
}

@Dao
interface PregnancyTestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(test: PregnancyTestEntity)

    @Query("SELECT * FROM pregnancy_tests WHERE test_id = :testId LIMIT 1")
    suspend fun getById(testId: String): PregnancyTestEntity?

    @Query("SELECT * FROM pregnancy_tests WHERE animal_id = :animalId AND is_deleted = 0 ORDER BY pd_date_epoch_day DESC")
    suspend fun getForAnimal(animalId: String): List<PregnancyTestEntity>

    @Query("SELECT * FROM pregnancy_tests WHERE linked_ai_id = :aiId AND is_deleted = 0 ORDER BY pd_date_epoch_day DESC")
    suspend fun getForAi(aiId: String): List<PregnancyTestEntity>

    @Query("SELECT * FROM pregnancy_tests WHERE farmer_id = :farmerId AND is_deleted = 0")
    suspend fun getAllForFarmer(farmerId: String): List<PregnancyTestEntity>

    @Query("DELETE FROM pregnancy_tests WHERE test_id IN (:testIds)")
    suspend fun deleteByIds(testIds: List<String>)
}

@Dao
interface CalvingRecordDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(calving: CalvingRecordEntity)

    @Query("SELECT * FROM calving_records WHERE calving_id = :calvingId LIMIT 1")
    suspend fun getById(calvingId: String): CalvingRecordEntity?

    @Query("SELECT * FROM calving_records WHERE animal_id = :animalId AND is_deleted = 0 ORDER BY calving_date_epoch_day DESC")
    suspend fun getForAnimal(animalId: String): List<CalvingRecordEntity>

    @Query("SELECT * FROM calving_records WHERE linked_ai_id = :aiId AND is_deleted = 0 LIMIT 1")
    suspend fun getByLinkedAi(aiId: String): CalvingRecordEntity?

    @Query("SELECT * FROM calving_records WHERE farmer_id = :farmerId AND is_deleted = 0")
    suspend fun getAllForFarmer(farmerId: String): List<CalvingRecordEntity>

    @Query("DELETE FROM calving_records WHERE calving_id IN (:calvingIds)")
    suspend fun deleteByIds(calvingIds: List<String>)
}

@Dao
interface CalfDetailDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(detail: CalfDetailEntity)

    @Query("SELECT * FROM calf_details WHERE calf_detail_id = :detailId LIMIT 1")
    suspend fun getById(detailId: String): CalfDetailEntity?

    @Query("SELECT * FROM calf_details WHERE calving_id = :calvingId AND is_deleted = 0")
    suspend fun getByCalving(calvingId: String): List<CalfDetailEntity>

    @Query("DELETE FROM calf_details WHERE calving_id IN (:calvingIds)")
    suspend fun deleteByCalvingIds(calvingIds: List<String>)
}

@Dao
interface DataIntegrityLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: DataIntegrityLogEntity)

    @Query("SELECT * FROM data_integrity_log WHERE farmer_id = :farmerId AND resolved_at_epoch_day IS NULL ORDER BY detected_at_epoch_day DESC")
    suspend fun getUnresolvedForFarmer(farmerId: String): List<DataIntegrityLogEntity>

    @Query("SELECT * FROM data_integrity_log WHERE farmer_id = :farmerId ORDER BY detected_at_epoch_day DESC")
    suspend fun getAllForFarmer(farmerId: String): List<DataIntegrityLogEntity>

    @Query("UPDATE data_integrity_log SET resolved_at_epoch_day = :resolvedAt WHERE entity_id = :entityId AND resolved_at_epoch_day IS NULL")
    suspend fun markResolved(entityId: String, resolvedAt: Long)

    @Query("DELETE FROM data_integrity_log WHERE log_id IN (:logIds)")
    suspend fun deleteByIds(logIds: List<String>)
}

@Dao
interface DismissedAlertArchiveDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(archive: DismissedAlertArchiveEntity)

    @Query("SELECT * FROM dismissed_alerts_archive WHERE farmer_id = :farmerId AND is_deleted = 0")
    suspend fun getAllForFarmer(farmerId: String): List<DismissedAlertArchiveEntity>

    @Query("DELETE FROM dismissed_alerts_archive WHERE farmer_id = :farmerId AND dismissed_at_epoch_day <= :cutoffEpochDay")
    suspend fun purgeExpiredForFarmer(farmerId: String, cutoffEpochDay: Long)

    @Query("DELETE FROM dismissed_alerts_archive WHERE archive_id IN (:archiveIds)")
    suspend fun deleteByIds(archiveIds: List<String>)
}

@Dao
interface FinancialTransactionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: FinancialTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(transaction: FinancialTransactionEntity)

    @androidx.room.Update
    suspend fun update(transaction: FinancialTransactionEntity)

    @Query("SELECT * FROM financial_transactions WHERE transaction_id = :transactionId LIMIT 1")
    suspend fun getById(transactionId: String): FinancialTransactionEntity?

    @Query("SELECT * FROM financial_transactions WHERE farmer_id = :farmerId AND is_auto_generated = 1 AND is_deleted = 0 ORDER BY transaction_date_epoch_day DESC")
    suspend fun getAutoGeneratedForFarmer(farmerId: String): List<FinancialTransactionEntity>

    @Query("SELECT * FROM financial_transactions WHERE farmer_id = :farmerId AND is_deleted = 0")
    suspend fun getAllForFarmer(farmerId: String): List<FinancialTransactionEntity>

    @Query("SELECT * FROM financial_transactions WHERE animal_id = :animalId AND is_auto_generated = 1 AND is_deleted = 0")
    suspend fun getAutoGeneratedForAnimal(animalId: String): List<FinancialTransactionEntity>

    @Query("UPDATE financial_transactions SET is_deleted = 1, updated_at = :updatedAt WHERE transaction_id IN (:transactionIds)")
    suspend fun softDeleteByIds(transactionIds: List<String>, updatedAt: Long)

    @Query("DELETE FROM financial_transactions WHERE transaction_id IN (:transactionIds)")
    suspend fun deleteByIds(transactionIds: List<String>)
}

@Dao
interface EditHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(history: EditHistoryEntity)

    @Query("SELECT * FROM edit_history WHERE history_id = :historyId LIMIT 1")
    suspend fun getById(historyId: String): EditHistoryEntity?

    @Query("SELECT * FROM edit_history WHERE entity_id = :entityId AND is_deleted = 0 ORDER BY edited_at_epoch_day DESC")
    suspend fun getForEntity(entityId: String): List<EditHistoryEntity>

    @Query("DELETE FROM edit_history WHERE history_id IN (:historyIds)")
    suspend fun deleteByIds(historyIds: List<String>)
}
