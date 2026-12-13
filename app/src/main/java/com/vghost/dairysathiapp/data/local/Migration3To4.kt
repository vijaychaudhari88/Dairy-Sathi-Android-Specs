package com.vghost.dairysathiapp.data.local

import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

const val MIGRATION_3_4_VERSION = 4

val MIGRATION_3_4 = object : Migration(3, MIGRATION_3_4_VERSION) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // 1. Additive animals columns (v4). lactation_number already exists; backfill default 0.
        db.execSQL("ALTER TABLE animals ADD COLUMN date_of_entry_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN total_calvings INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE animals ADD COLUMN days_in_milk INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE animals ADD COLUMN last_breeding_date_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN last_heat_date_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN last_calving_date_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN expected_calving_date_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN conception_date_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN dry_date_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN breeding_attempts INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE animals ADD COLUMN consecutive_ai_failures INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE animals ADD COLUMN repeat_breeder_flag INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE animals ADD COLUMN lifetime_pregnancy_loss_count INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE animals ADD COLUMN last_pregnancy_loss_date_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN last_pregnancy_loss_phase TEXT")
        db.execSQL("ALTER TABLE animals ADD COLUMN earliest_rebreed_date_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN economic_flag INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE animals ADD COLUMN lactation_type TEXT")
        db.execSQL("ALTER TABLE animals ADD COLUMN dry_ended_early INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE animals ADD COLUMN dry_ended_early_reason TEXT")
        db.execSQL("ALTER TABLE animals ADD COLUMN exit_reason TEXT")
        db.execSQL("ALTER TABLE animals ADD COLUMN exit_date_epoch_day INTEGER")
        db.execSQL("ALTER TABLE animals ADD COLUMN barren_reason TEXT")
        db.execSQL("ALTER TABLE animals ADD COLUMN barren_marked_epoch_day INTEGER")

        // Backfill additive columns from existing v3 data.
        db.execSQL("UPDATE animals SET lactation_number = COALESCE(lactation_number, 0)")
        db.execSQL(
            "UPDATE animals SET date_of_entry_epoch_day = COALESCE(purchase_date_epoch_day, created_at / 86400000)"
        )

        // 2. New composite indexes on animals.
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS idx_animals_farmer_status_sex_age " +
                "ON animals(farmer_id, status, sex, age_group)"
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS idx_animals_farmer_species_breed_status " +
                "ON animals(farmer_id, species, breed, status)"
        )

        // 3. Create 10 v4 tables.
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS production_status (
                production_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                animal_id TEXT NOT NULL REFERENCES animals(animal_id) ON DELETE CASCADE,
                dimension TEXT NOT NULL,
                stage TEXT NOT NULL DEFAULT 'NA',
                is_active INTEGER NOT NULL DEFAULT 0,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(production_id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS heat_records (
                heat_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                animal_id TEXT NOT NULL REFERENCES animals(animal_id) ON DELETE CASCADE,
                heat_date_epoch_day INTEGER NOT NULL,
                intensity TEXT NOT NULL,
                symptoms_json TEXT NOT NULL DEFAULT '[]',
                entry_method TEXT NOT NULL DEFAULT 'MANUAL',
                notes TEXT,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(heat_id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS ai_records (
                ai_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                animal_id TEXT NOT NULL REFERENCES animals(animal_id) ON DELETE CASCADE,
                heat_id TEXT REFERENCES heat_records(heat_id) ON DELETE SET NULL,
                ai_date_epoch_day INTEGER NOT NULL,
                semen_type TEXT NOT NULL,
                bull_type TEXT,
                sire_id TEXT,
                cost_paise INTEGER,
                notes TEXT,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(ai_id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS pregnancy_tests (
                test_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                animal_id TEXT NOT NULL REFERENCES animals(animal_id) ON DELETE CASCADE,
                linked_ai_id TEXT REFERENCES ai_records(ai_id) ON DELETE SET NULL,
                pd_date_epoch_day INTEGER NOT NULL,
                days_post_ai INTEGER NOT NULL,
                outcome TEXT NOT NULL,
                result TEXT NOT NULL,
                notes TEXT,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(test_id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS calving_records (
                calving_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                animal_id TEXT NOT NULL REFERENCES animals(animal_id) ON DELETE CASCADE,
                linked_ai_id TEXT REFERENCES ai_records(ai_id) ON DELETE SET NULL,
                calving_date_epoch_day INTEGER NOT NULL,
                calving_type TEXT NOT NULL,
                calf_count_type TEXT NOT NULL,
                calf_birth_status TEXT NOT NULL,
                post_calving_health TEXT NOT NULL,
                notes TEXT,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(calving_id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS calf_details (
                calf_detail_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                animal_id TEXT NOT NULL REFERENCES animals(animal_id) ON DELETE CASCADE,
                calving_id TEXT REFERENCES calving_records(calving_id) ON DELETE CASCADE,
                calf_animal_id TEXT,
                calf_name TEXT,
                calf_birth_status TEXT,
                notes TEXT,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(calf_detail_id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS data_integrity_log (
                log_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                entity_type TEXT NOT NULL,
                entity_id TEXT,
                check_category TEXT NOT NULL,
                severity TEXT NOT NULL,
                description_json TEXT NOT NULL DEFAULT '{}',
                detected_at_epoch_day INTEGER NOT NULL,
                resolved_at_epoch_day INTEGER,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(log_id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS dismissed_alerts_archive (
                archive_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                alert_id TEXT NOT NULL,
                animal_id TEXT,
                dismissed_at_epoch_day INTEGER NOT NULL,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(archive_id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS financial_transactions (
                transaction_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                animal_id TEXT REFERENCES animals(animal_id) ON DELETE SET NULL,
                transaction_type TEXT NOT NULL,
                amount_paise INTEGER NOT NULL,
                is_auto_generated INTEGER NOT NULL DEFAULT 0,
                transaction_date_epoch_day INTEGER NOT NULL,
                reference_json TEXT NOT NULL DEFAULT '{}',
                notes TEXT,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(transaction_id)
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS edit_history (
                history_id TEXT NOT NULL,
                farmer_id TEXT NOT NULL REFERENCES farmers(farmer_id) ON DELETE CASCADE,
                entity_type TEXT NOT NULL,
                entity_id TEXT NOT NULL,
                field_name TEXT NOT NULL,
                old_value_json TEXT NOT NULL DEFAULT '{}',
                new_value_json TEXT NOT NULL DEFAULT '{}',
                edited_at_epoch_day INTEGER NOT NULL,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                PRIMARY KEY(history_id)
            )
        """.trimIndent())

        // 4. Create Room-expected indexes for all 10 v4 tables.
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_production_status_farmer_id` ON `production_status` (`farmer_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_production_status_animal_id` ON `production_status` (`animal_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_production_status_animal_id_dimension` ON `production_status` (`animal_id`, `dimension`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_heat_records_farmer_id` ON `heat_records` (`farmer_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_heat_records_animal_id` ON `heat_records` (`animal_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_heat_records_farmer_id_animal_id_heat_date_epoch_day` ON `heat_records` (`farmer_id`, `animal_id`, `heat_date_epoch_day`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_records_farmer_id` ON `ai_records` (`farmer_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_records_animal_id` ON `ai_records` (`animal_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_records_heat_id` ON `ai_records` (`heat_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ai_records_farmer_id_animal_id_ai_date_epoch_day` ON `ai_records` (`farmer_id`, `animal_id`, `ai_date_epoch_day`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_pregnancy_tests_farmer_id` ON `pregnancy_tests` (`farmer_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_pregnancy_tests_animal_id` ON `pregnancy_tests` (`animal_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_pregnancy_tests_linked_ai_id` ON `pregnancy_tests` (`linked_ai_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_calving_records_farmer_id` ON `calving_records` (`farmer_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_calving_records_animal_id` ON `calving_records` (`animal_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_calving_records_linked_ai_id` ON `calving_records` (`linked_ai_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_calf_details_farmer_id` ON `calf_details` (`farmer_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_calf_details_animal_id` ON `calf_details` (`animal_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_calf_details_calving_id` ON `calf_details` (`calving_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_data_integrity_log_farmer_id` ON `data_integrity_log` (`farmer_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_dismissed_alerts_archive_farmer_id` ON `dismissed_alerts_archive` (`farmer_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_financial_transactions_farmer_id` ON `financial_transactions` (`farmer_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_financial_transactions_animal_id` ON `financial_transactions` (`animal_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_edit_history_farmer_id` ON `edit_history` (`farmer_id`)")
    }
}

/** Pre-open backup guard: copies the checkpointed v3 DB before MIGRATION_3_4 runs. */
object DatabaseMigrationGuard {
    private const val BACKUP_SUBDIR = "DairySathi/Backups"
    private const val PRE_MIGRATION_PREFIX = "pre_migration_v3_v4_"

    fun ensurePreMigrationBackup(context: Context): File {
        val dbFile = context.getDatabasePath(DairySathiDatabase.DB_NAME)
        if (!dbFile.exists()) return dbFile

        // Checkpoint WAL on the existing v3 DB using a raw SQLite connection
        // (must NOT go through Room.databaseBuilder, which would trigger MIGRATION_3_4).
        val db = android.database.sqlite.SQLiteDatabase.openDatabase(
            dbFile.absolutePath, null,
            android.database.sqlite.SQLiteDatabase.OPEN_READWRITE
        )
        db.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }
        db.close()

        val backupsDir = File(context.filesDir, BACKUP_SUBDIR).apply { mkdirs() }
        val timestamp = System.currentTimeMillis()
        val backupFile = File(backupsDir, "$PRE_MIGRATION_PREFIX$timestamp.db")

        copyFile(dbFile, backupFile)
        verifyChecksum(dbFile, backupFile)
        return backupFile
    }

    fun rollbackFromBackup(context: Context, backupFile: File) {
        val dbFile = context.getDatabasePath(DairySathiDatabase.DB_NAME)
        if (!backupFile.exists()) {
            throw IllegalStateException("Backup file missing for rollback: ${backupFile.absolutePath}")
        }
        File("${dbFile.path}-wal").delete()
        File("${dbFile.path}-shm").delete()
        copyFile(backupFile, dbFile)
        verifyChecksum(backupFile, dbFile)
    }

    private fun copyFile(src: File, dst: File) {
        java.io.FileInputStream(src).use { input ->
            java.io.FileOutputStream(dst).use { output ->
                input.copyTo(output, 8192)
            }
        }
    }

    private fun verifyChecksum(original: File, copy: File) {
        val originalDigest = sha256Hex(original)
        val copyDigest = sha256Hex(copy)
        if (originalDigest != copyDigest) {
            copy.delete()
            throw IllegalStateException("Pre-migration backup checksum mismatch: $originalDigest vs $copyDigest")
        }
    }

    private fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buf = ByteArray(8192)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    @JvmStatic fun defaultForContext(context: Context): DatabaseMigrationGuard = this
}
