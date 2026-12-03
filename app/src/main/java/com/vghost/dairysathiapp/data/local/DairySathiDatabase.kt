package com.vghost.dairysathiapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.vghost.dairysathiapp.data.local.dao.AnimalDao
import com.vghost.dairysathiapp.data.local.dao.BackupRecordDao
import com.vghost.dairysathiapp.data.local.dao.DeletionMetadataDao
import com.vghost.dairysathiapp.data.local.dao.FarmActivityDao
import com.vghost.dairysathiapp.data.local.dao.FarmerDao
import com.vghost.dairysathiapp.data.local.dao.FormDraftDao
import com.vghost.dairysathiapp.data.local.dao.ShedDao
import com.vghost.dairysathiapp.data.local.dao.UserPreferencesDao
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalFtsEntity
import com.vghost.dairysathiapp.data.local.entity.BackupRecordEntity
import com.vghost.dairysathiapp.data.local.entity.DeletionMetadataEntity
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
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
        FarmActivityEntity::class
    ],
    version = 3,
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

    companion object {
        const val DB_NAME = "dairy_sathi.db"

        fun build(context: Context): DairySathiDatabase =
            Room.databaseBuilder(context.applicationContext, DairySathiDatabase::class.java, DB_NAME)
                .setJournalMode(JournalMode.WRITE_AHEAD_LOGGING)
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
        }
    }
}
