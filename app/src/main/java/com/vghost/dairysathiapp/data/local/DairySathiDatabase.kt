package com.vghost.dairysathiapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.vghost.dairysathiapp.data.local.MIGRATION_3_4
import com.vghost.dairysathiapp.data.local.MIGRATION_4_5
import com.vghost.dairysathiapp.data.local.MIGRATION_5_6
import com.vghost.dairysathiapp.data.local.dao.DehorningDao
import com.vghost.dairysathiapp.data.local.dao.DewormingDao
import com.vghost.dairysathiapp.data.local.dao.EvpProtocolLogDao
import com.vghost.dairysathiapp.data.local.dao.MastitisDao
import com.vghost.dairysathiapp.data.local.dao.TreatmentDao
import com.vghost.dairysathiapp.data.local.dao.VaccinationDao
import com.vghost.dairysathiapp.data.local.dao.AiRecordDao
import com.vghost.dairysathiapp.data.local.dao.AnimalDao
import com.vghost.dairysathiapp.data.local.dao.BackupRecordDao
import com.vghost.dairysathiapp.data.local.dao.CalvingRecordDao
import com.vghost.dairysathiapp.data.local.dao.CalfDetailDao
import com.vghost.dairysathiapp.data.local.dao.DataIntegrityLogDao
import com.vghost.dairysathiapp.data.local.dao.DeletionMetadataDao
import com.vghost.dairysathiapp.data.local.dao.DismissedAlertArchiveDao
import com.vghost.dairysathiapp.data.local.dao.EditHistoryDao
import com.vghost.dairysathiapp.data.local.dao.FarmActivityDao
import com.vghost.dairysathiapp.data.local.dao.FarmerDao
import com.vghost.dairysathiapp.data.local.dao.FinancialTransactionDao
import com.vghost.dairysathiapp.data.local.dao.FormDraftDao
import com.vghost.dairysathiapp.data.local.dao.HeatRecordDao
import com.vghost.dairysathiapp.data.local.dao.PregnancyTestDao
import com.vghost.dairysathiapp.data.local.dao.ProductionStatusDao
import com.vghost.dairysathiapp.data.local.dao.ShedDao
import com.vghost.dairysathiapp.data.local.dao.UserPreferencesDao
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalFtsEntity
import com.vghost.dairysathiapp.data.local.entity.BackupRecordEntity
import com.vghost.dairysathiapp.data.local.entity.CalvingRecordEntity
import com.vghost.dairysathiapp.data.local.entity.CalfDetailEntity
import com.vghost.dairysathiapp.data.local.entity.DehorningRecordEntity
import com.vghost.dairysathiapp.data.local.entity.DewormingRecordEntity
import com.vghost.dairysathiapp.data.local.entity.EvpProtocolLogEntity
import com.vghost.dairysathiapp.data.local.entity.MastitisRecordEntity
import com.vghost.dairysathiapp.data.local.entity.TreatmentRecordEntity
import com.vghost.dairysathiapp.data.local.entity.VaccinationRecordEntity
import com.vghost.dairysathiapp.data.local.entity.DataIntegrityLogEntity
import com.vghost.dairysathiapp.data.local.entity.DeletionMetadataEntity
import com.vghost.dairysathiapp.data.local.entity.DismissedAlertArchiveEntity
import com.vghost.dairysathiapp.data.local.entity.EditHistoryEntity
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.FinancialTransactionEntity
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.local.entity.HeatRecordEntity
import com.vghost.dairysathiapp.data.local.entity.PregnancyTestEntity
import com.vghost.dairysathiapp.data.local.entity.ProductionStatusEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import java.io.File

@Database(
    entities = [
        FarmerEntity::class,
        UserPreferencesEntity::class,
        ShedEntity::class,
        AnimalEntity::class,
        AnimalFtsEntity::class,
        DeletionMetadataEntity::class,
        FormDraftEntity::class,
        BackupRecordEntity::class,
        FarmActivityEntity::class,
        ProductionStatusEntity::class,
        HeatRecordEntity::class,
        AiRecordEntity::class,
        PregnancyTestEntity::class,
        CalvingRecordEntity::class,
        CalfDetailEntity::class,
        DataIntegrityLogEntity::class,
        DismissedAlertArchiveEntity::class,
        FinancialTransactionEntity::class,
        EditHistoryEntity::class,
        VaccinationRecordEntity::class,
        DewormingRecordEntity::class,
        DehorningRecordEntity::class,
        TreatmentRecordEntity::class,
        EvpProtocolLogEntity::class,
        MastitisRecordEntity::class
    ],
    version = 6,
    exportSchema = true
)
abstract class DairySathiDatabase : RoomDatabase() {
    abstract fun farmerDao(): FarmerDao
    abstract fun preferencesDao(): UserPreferencesDao
    abstract fun shedDao(): ShedDao
    abstract fun animalDao(): AnimalDao
    abstract fun deletionMetadataDao(): DeletionMetadataDao
    abstract fun formDraftDao(): FormDraftDao
    abstract fun backupRecordDao(): BackupRecordDao
    abstract fun farmActivityDao(): FarmActivityDao
    abstract fun productionStatusDao(): ProductionStatusDao
    abstract fun heatRecordDao(): HeatRecordDao
    abstract fun aiRecordDao(): AiRecordDao
    abstract fun pregnancyTestDao(): PregnancyTestDao
    abstract fun calvingRecordDao(): CalvingRecordDao
    abstract fun calfDetailDao(): CalfDetailDao
    abstract fun dataIntegrityLogDao(): DataIntegrityLogDao
    abstract fun dismissedAlertArchiveDao(): DismissedAlertArchiveDao
    abstract fun financialTransactionDao(): FinancialTransactionDao
    abstract fun editHistoryDao(): EditHistoryDao
    abstract fun vaccinationDao(): VaccinationDao
    abstract fun dewormingDao(): DewormingDao
    abstract fun dehorningDao(): DehorningDao
    abstract fun treatmentDao(): TreatmentDao
    abstract fun mastitisDao(): MastitisDao
    abstract fun evpProtocolLogDao(): EvpProtocolLogDao

    companion object {
        const val DB_NAME = "dairy_sathi.db"
        const val SCHEMA_VERSION = 6

        val ALL_MIGRATIONS: Array<Migration> = arrayOf(
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6
        )

        fun build(context: Context): DairySathiDatabase =
            Room.databaseBuilder(context.applicationContext, DairySathiDatabase::class.java, DB_NAME)
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .addMigrations(*ALL_MIGRATIONS)
                .addCallback(IntegrityCallback())
                .build()

        internal fun buildForTest(context: Context, dbFile: File): DairySathiDatabase =
            Room.databaseBuilder(context, DairySathiDatabase::class.java, dbFile.absolutePath)
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
                .allowMainThreadQueries()
                .addCallback(IntegrityCallback())
                .build()
    }

    private class IntegrityCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            ensurePartialUniqueIndexes(db)
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            db.execSQL("PRAGMA foreign_keys = ON")
            ensurePartialUniqueIndexes(db)
        }

        private fun ensurePartialUniqueIndexes(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_sheds_active_name_unique " +
                    "ON sheds(farmer_id, name) WHERE is_deleted = 0"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_animals_tag_unique " +
                    "ON animals(farmer_id, tag_number) WHERE tag_number IS NOT NULL"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_animals_active_name_unique " +
                    "ON animals(farmer_id, name) WHERE status = 'ACTIVE'"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_production_status_active_dim " +
                    "ON production_status(animal_id, dimension) WHERE is_active = 1 AND is_deleted = 0"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_heat_records_unique_day " +
                    "ON heat_records(farmer_id, animal_id, heat_date_epoch_day) WHERE is_deleted = 0"
            )
            db.execSQL(
                "CREATE UNIQUE INDEX IF NOT EXISTS idx_ai_records_unique_day " +
                    "ON ai_records(farmer_id, animal_id, ai_date_epoch_day) WHERE is_deleted = 0"
            )
        }
    }
}
