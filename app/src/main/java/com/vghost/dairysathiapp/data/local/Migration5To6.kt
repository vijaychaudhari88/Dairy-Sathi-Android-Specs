package com.vghost.dairysathiapp.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

const val MIGRATION_5_6_VERSION = 6

val MIGRATION_5_6 = object : Migration(5, MIGRATION_5_6_VERSION) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val existingCols = mutableSetOf<String>()
        db.query("PRAGMA table_info(\"user_preferences\")").use { cursor ->
            val nameIdx = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) {
                existingCols.add(cursor.getString(nameIdx))
            }
        }

        val additiveColumns = listOf(
            "dashboard_layout_json" to "TEXT NOT NULL DEFAULT '[]'",
            "dashboard_view_mode" to "TEXT NOT NULL DEFAULT 'STANDARD'",
            "show_fertility_pct" to "INTEGER NOT NULL DEFAULT 1",
            "show_species_icons" to "INTEGER NOT NULL DEFAULT 1",
            "dashboard_alert_count" to "INTEGER NOT NULL DEFAULT 6",
            "fab_position" to "TEXT NOT NULL DEFAULT 'RIGHT'",
            "fab_context_awareness" to "INTEGER NOT NULL DEFAULT 1"
        )
        for ((col, def) in additiveColumns) {
            if (col !in existingCols) {
                db.execSQL("ALTER TABLE user_preferences ADD COLUMN $col $def")
            }
        }
    }
}
