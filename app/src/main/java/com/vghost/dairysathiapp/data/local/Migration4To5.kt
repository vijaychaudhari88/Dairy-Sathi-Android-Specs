package com.vghost.dairysathiapp.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

const val MIGRATION_4_5_VERSION = 5

val MIGRATION_4_5 = object : Migration(4, MIGRATION_4_5_VERSION) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val existingCols = mutableSetOf<String>()
        db.query("PRAGMA table_info(animals)").use { cursor ->
            val nameIdx = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                existingCols.add(cursor.getString(nameIdx))
            }
        }

        val additiveColumns = listOf(
            "meat_withdrawal_until_epoch_day" to "INTEGER",
            "is_quarantined" to "INTEGER NOT NULL DEFAULT 0",
            "quarantine_reason" to "TEXT",
            "quarantine_start_epoch_day" to "INTEGER",
            "quarantine_cleared_epoch_day" to "INTEGER",
            "quarantine_clearance_note" to "TEXT",
            "health_score" to "INTEGER NOT NULL DEFAULT 100",
            "economic_flag" to "INTEGER NOT NULL DEFAULT 0",
            "last_health_check_epoch_day" to "INTEGER"
        )
        for ((col, def) in additiveColumns) {
            if (col !in existingCols) {
                db.execSQL("ALTER TABLE animals ADD COLUMN $col $def")
            }
        }

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS vaccination_records (
                id TEXT PRIMARY KEY NOT NULL,
                farmer_id TEXT NOT NULL,
                animal_id TEXT NOT NULL,
                vaccine_name TEXT NOT NULL,
                disease_target TEXT NOT NULL,
                dose_number INTEGER NOT NULL DEFAULT 1,
                administered_epoch_day INTEGER NOT NULL,
                next_due_epoch_day INTEGER,
                batch_number TEXT,
                batch_id TEXT,
                expiry_epoch_day INTEGER,
                override_reason TEXT,
                is_dismissed INTEGER NOT NULL DEFAULT 0,
                dismissal_type TEXT,
                cost_paise INTEGER NOT NULL DEFAULT 0,
                is_auto_generated INTEGER NOT NULL DEFAULT 0,
                linked_transaction_id TEXT,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(animal_id) REFERENCES animals(animal_id) ON DELETE RESTRICT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_vaccination_records_farmer_id_id ON vaccination_records(farmer_id, id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_vaccination_records_farmer_id_animal_id_administered_epoch_day ON vaccination_records(farmer_id, animal_id, administered_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_vaccination_records_farmer_id_next_due_epoch_day ON vaccination_records(farmer_id, next_due_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_vaccination_records_animal_id ON vaccination_records(animal_id)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS deworming_records (
                id TEXT PRIMARY KEY NOT NULL,
                farmer_id TEXT NOT NULL,
                animal_id TEXT NOT NULL,
                anthelmintic_name TEXT NOT NULL,
                chemical_class TEXT NOT NULL,
                dose_ml REAL,
                administered_epoch_day INTEGER NOT NULL,
                next_due_epoch_day INTEGER NOT NULL,
                batch_id TEXT,
                expiry_epoch_day INTEGER,
                override_reason TEXT,
                withdrawal_days INTEGER NOT NULL DEFAULT 0,
                withdrawal_end_epoch_day INTEGER,
                meat_withdrawal_until_epoch_day INTEGER,
                cost_paise INTEGER NOT NULL DEFAULT 0,
                is_auto_generated INTEGER NOT NULL DEFAULT 0,
                linked_transaction_id TEXT,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(animal_id) REFERENCES animals(animal_id) ON DELETE RESTRICT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_deworming_records_farmer_id_id ON deworming_records(farmer_id, id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_deworming_records_farmer_id_animal_id_administered_epoch_day ON deworming_records(farmer_id, animal_id, administered_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_deworming_records_farmer_id_next_due_epoch_day ON deworming_records(farmer_id, next_due_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_deworming_records_animal_id ON deworming_records(animal_id)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS dehorning_records (
                id TEXT PRIMARY KEY NOT NULL,
                farmer_id TEXT NOT NULL,
                animal_id TEXT NOT NULL,
                method TEXT NOT NULL,
                performed_epoch_day INTEGER NOT NULL,
                animal_age_days_at_event INTEGER NOT NULL,
                anesthesia_used INTEGER NOT NULL DEFAULT 0,
                cost_paise INTEGER NOT NULL DEFAULT 0,
                is_auto_generated INTEGER NOT NULL DEFAULT 0,
                linked_transaction_id TEXT,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(animal_id) REFERENCES animals(animal_id) ON DELETE RESTRICT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_dehorning_records_farmer_id_id ON dehorning_records(farmer_id, id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_dehorning_records_farmer_id_animal_id ON dehorning_records(farmer_id, animal_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_dehorning_records_animal_id ON dehorning_records(animal_id)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS treatment_records (
                id TEXT PRIMARY KEY NOT NULL,
                farmer_id TEXT NOT NULL,
                animal_id TEXT NOT NULL,
                issue_type TEXT NOT NULL,
                onset_epoch_day INTEGER NOT NULL,
                severity TEXT NOT NULL,
                symptoms_json TEXT NOT NULL DEFAULT '[]',
                body_temperature_f REAL,
                diagnosis TEXT NOT NULL,
                treatment_type TEXT NOT NULL,
                drug_name TEXT,
                dosage TEXT,
                route TEXT,
                is_evp INTEGER NOT NULL DEFAULT 0,
                treatment_epoch_day INTEGER NOT NULL,
                treatment_end_epoch_day INTEGER,
                withdrawal_days INTEGER NOT NULL DEFAULT 0,
                withdrawal_end_epoch_day INTEGER,
                meat_withdrawal_until_epoch_day INTEGER,
                vet_name TEXT,
                vet_contact_type TEXT,
                vet_phone TEXT,
                outcome TEXT NOT NULL DEFAULT 'UNDER_TREATMENT',
                follow_up_required INTEGER NOT NULL DEFAULT 0,
                follow_up_epoch_day INTEGER,
                photos_json TEXT NOT NULL DEFAULT '[]',
                economic_flag INTEGER NOT NULL DEFAULT 0,
                government_reporting_done INTEGER NOT NULL DEFAULT 0,
                cost_paise INTEGER NOT NULL DEFAULT 0,
                is_auto_generated INTEGER NOT NULL DEFAULT 0,
                linked_transaction_id TEXT,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(animal_id) REFERENCES animals(animal_id) ON DELETE RESTRICT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_treatment_records_farmer_id_id ON treatment_records(farmer_id, id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_treatment_records_farmer_id_animal_id_treatment_epoch_day ON treatment_records(farmer_id, animal_id, treatment_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_treatment_records_farmer_id_withdrawal_end_epoch_day ON treatment_records(farmer_id, withdrawal_end_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_treatment_records_animal_id ON treatment_records(animal_id)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS evp_protocol_logs (
                id TEXT PRIMARY KEY NOT NULL,
                farmer_id TEXT NOT NULL,
                animal_id TEXT NOT NULL,
                protocol_code TEXT NOT NULL,
                condition_key TEXT NOT NULL,
                ingredients_summary TEXT NOT NULL,
                applied_epoch_day INTEGER NOT NULL,
                outcome_status TEXT NOT NULL,
                escalated_to_vet INTEGER NOT NULL DEFAULT 0,
                vet_escalation_due_epoch_ms INTEGER NOT NULL,
                red_flag_triggered INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(animal_id) REFERENCES animals(animal_id) ON DELETE RESTRICT
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_evp_protocol_logs_farmer_id_id ON evp_protocol_logs(farmer_id, id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_evp_protocol_logs_farmer_id_animal_id_applied_epoch_day ON evp_protocol_logs(farmer_id, animal_id, applied_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_evp_protocol_logs_animal_id ON evp_protocol_logs(animal_id)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS mastitis_records (
                id TEXT PRIMARY KEY NOT NULL,
                farmer_id TEXT NOT NULL,
                animal_id TEXT NOT NULL,
                detected_epoch_day INTEGER NOT NULL,
                mastitis_severity TEXT NOT NULL,
                quarter_lf_grade TEXT NOT NULL,
                quarter_rf_grade TEXT NOT NULL,
                quarter_lh_grade TEXT NOT NULL,
                quarter_rh_grade TEXT NOT NULL,
                cmt_score TEXT NOT NULL,
                linked_treatment_id TEXT,
                linked_evp_log_id TEXT,
                trigger_milk_drop_id TEXT,
                resolved_epoch_day INTEGER,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                user_recorded_at INTEGER NOT NULL,
                server_normalized_at INTEGER,
                firebase_synced INTEGER NOT NULL DEFAULT 0,
                device_last_modified INTEGER NOT NULL,
                is_deleted INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(animal_id) REFERENCES animals(animal_id) ON DELETE RESTRICT,
                FOREIGN KEY(linked_treatment_id) REFERENCES treatment_records(id) ON DELETE SET NULL,
                FOREIGN KEY(linked_evp_log_id) REFERENCES evp_protocol_logs(id) ON DELETE SET NULL
            )
        """.trimIndent())
        db.execSQL("CREATE INDEX IF NOT EXISTS index_mastitis_records_farmer_id_id ON mastitis_records(farmer_id, id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_mastitis_records_farmer_id_animal_id_detected_epoch_day ON mastitis_records(farmer_id, animal_id, detected_epoch_day)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_mastitis_records_animal_id ON mastitis_records(animal_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_mastitis_records_linked_treatment_id ON mastitis_records(linked_treatment_id)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_mastitis_records_linked_evp_log_id ON mastitis_records(linked_evp_log_id)")
    }
}
