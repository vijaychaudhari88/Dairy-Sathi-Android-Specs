package com.vghost.dairysathiapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.vghost.dairysathiapp.data.local.entity.DehorningRecordEntity
import com.vghost.dairysathiapp.data.local.entity.DewormingRecordEntity
import com.vghost.dairysathiapp.data.local.entity.EvpProtocolLogEntity
import com.vghost.dairysathiapp.data.local.entity.MastitisRecordEntity
import com.vghost.dairysathiapp.data.local.entity.TreatmentRecordEntity
import com.vghost.dairysathiapp.data.local.entity.VaccinationRecordEntity

@Dao
interface VaccinationDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: VaccinationRecordEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(entities: List<VaccinationRecordEntity>)

    @Update
    suspend fun update(entity: VaccinationRecordEntity)

    @Query("SELECT * FROM vaccination_records WHERE farmer_id = :farmerId AND id = :id AND is_deleted = 0 LIMIT 1")
    suspend fun getById(farmerId: String, id: String): VaccinationRecordEntity?

    @Query("SELECT * FROM vaccination_records WHERE farmer_id = :farmerId AND animal_id = :animalId AND is_deleted = 0 ORDER BY administered_epoch_day DESC")
    suspend fun getByAnimal(farmerId: String, animalId: String): List<VaccinationRecordEntity>

    @Query("SELECT * FROM vaccination_records WHERE farmer_id = :farmerId AND is_deleted = 0 ORDER BY next_due_epoch_day ASC")
    suspend fun getAllByFarmer(farmerId: String): List<VaccinationRecordEntity>
}

@Dao
interface DewormingDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: DewormingRecordEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(entities: List<DewormingRecordEntity>)

    @Update
    suspend fun update(entity: DewormingRecordEntity)

    @Query("SELECT * FROM deworming_records WHERE farmer_id = :farmerId AND id = :id AND is_deleted = 0 LIMIT 1")
    suspend fun getById(farmerId: String, id: String): DewormingRecordEntity?

    @Query("SELECT * FROM deworming_records WHERE farmer_id = :farmerId AND animal_id = :animalId AND is_deleted = 0 ORDER BY administered_epoch_day DESC")
    suspend fun getByAnimal(farmerId: String, animalId: String): List<DewormingRecordEntity>

    @Query("SELECT * FROM deworming_records WHERE farmer_id = :farmerId AND is_deleted = 0 ORDER BY next_due_epoch_day ASC")
    suspend fun getAllByFarmer(farmerId: String): List<DewormingRecordEntity>
}

@Dao
interface DehorningDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: DehorningRecordEntity)

    @Update
    suspend fun update(entity: DehorningRecordEntity)

    @Query("SELECT * FROM dehorning_records WHERE farmer_id = :farmerId AND id = :id AND is_deleted = 0 LIMIT 1")
    suspend fun getById(farmerId: String, id: String): DehorningRecordEntity?

    @Query("SELECT * FROM dehorning_records WHERE farmer_id = :farmerId AND animal_id = :animalId AND is_deleted = 0 LIMIT 1")
    suspend fun getByAnimal(farmerId: String, animalId: String): DehorningRecordEntity?
}

@Dao
interface TreatmentDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: TreatmentRecordEntity)

    @Update
    suspend fun update(entity: TreatmentRecordEntity)

    @Query("SELECT * FROM treatment_records WHERE farmer_id = :farmerId AND id = :id AND is_deleted = 0 LIMIT 1")
    suspend fun getById(farmerId: String, id: String): TreatmentRecordEntity?

    @Query("SELECT * FROM treatment_records WHERE farmer_id = :farmerId AND animal_id = :animalId AND is_deleted = 0 ORDER BY treatment_epoch_day DESC")
    suspend fun getByAnimal(farmerId: String, animalId: String): List<TreatmentRecordEntity>

    @Query("SELECT * FROM treatment_records WHERE farmer_id = :farmerId AND outcome = 'UNDER_TREATMENT' AND is_deleted = 0 ORDER BY onset_epoch_day ASC")
    suspend fun getActiveTreatments(farmerId: String): List<TreatmentRecordEntity>
}

@Dao
interface MastitisDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: MastitisRecordEntity)

    @Update
    suspend fun update(entity: MastitisRecordEntity)

    @Query("SELECT * FROM mastitis_records WHERE farmer_id = :farmerId AND id = :id AND is_deleted = 0 LIMIT 1")
    suspend fun getById(farmerId: String, id: String): MastitisRecordEntity?

    @Query("SELECT * FROM mastitis_records WHERE farmer_id = :farmerId AND animal_id = :animalId AND is_deleted = 0 ORDER BY detected_epoch_day DESC")
    suspend fun getByAnimal(farmerId: String, animalId: String): List<MastitisRecordEntity>
}

@Dao
interface EvpProtocolLogDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entity: EvpProtocolLogEntity)

    @Update
    suspend fun update(entity: EvpProtocolLogEntity)

    @Query("SELECT * FROM evp_protocol_logs WHERE farmer_id = :farmerId AND id = :id AND is_deleted = 0 LIMIT 1")
    suspend fun getById(farmerId: String, id: String): EvpProtocolLogEntity?

    @Query("SELECT * FROM evp_protocol_logs WHERE farmer_id = :farmerId AND animal_id = :animalId AND is_deleted = 0 ORDER BY applied_epoch_day DESC")
    suspend fun getByAnimal(farmerId: String, animalId: String): List<EvpProtocolLogEntity>
}
