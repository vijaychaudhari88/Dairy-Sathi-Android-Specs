package com.vghost.dairysathiapp.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class Migration5To6Test {

    @Test
    fun `ALL_MIGRATIONS contains MIGRATION_3_4, MIGRATION_4_5, and MIGRATION_5_6`() {
        val migrations = DairySathiDatabase.ALL_MIGRATIONS
        assertTrue(migrations.any { it.startVersion == 3 && it.endVersion == 4 })
        assertTrue(migrations.any { it.startVersion == 4 && it.endVersion == 5 })
        assertTrue(migrations.any { it.startVersion == 5 && it.endVersion == 6 })
        assertEquals(6, DairySathiDatabase.SCHEMA_VERSION)
    }

    @Test
    fun `MIGRATION_5_6 adds 7 user_preferences columns with exact defaults and preserves v5 row`() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val dbFile = File(context.cacheDir, "mig_5_6_test_${System.nanoTime()}.db")
        if (dbFile.exists()) dbFile.delete()

        val helper = openHelper(context, dbFile, version = 5) { db ->
            createV5UserPreferences(db)
            db.execSQL(
                """
                INSERT INTO user_preferences (
                    pref_id, active_farmer_id, locale_code, theme_mode, form_mode, fab_size
                ) VALUES (1, 'farmer_1', 'hi-IN', 'NIGHT_VISION', 'DETAILED', 'LARGE')
                """.trimIndent()
            )
        }
        val db = helper.writableDatabase
        try {
            MIGRATION_5_6.migrate(db)

            val cols = readColumns(db, "user_preferences")
            assertTrue(cols.contains("dashboard_layout_json"))
            assertTrue(cols.contains("dashboard_view_mode"))
            assertTrue(cols.contains("show_fertility_pct"))
            assertTrue(cols.contains("show_species_icons"))
            assertTrue(cols.contains("dashboard_alert_count"))
            assertTrue(cols.contains("fab_position"))
            assertTrue(cols.contains("fab_context_awareness"))

            db.query("SELECT * FROM user_preferences WHERE pref_id = 1").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals("farmer_1", c.getString(c.getColumnIndexOrThrow("active_farmer_id")))
                assertEquals("hi-IN", c.getString(c.getColumnIndexOrThrow("locale_code")))
                assertEquals("NIGHT_VISION", c.getString(c.getColumnIndexOrThrow("theme_mode")))
                assertEquals("DETAILED", c.getString(c.getColumnIndexOrThrow("form_mode")))
                assertEquals("LARGE", c.getString(c.getColumnIndexOrThrow("fab_size")))

                assertEquals("[]", c.getString(c.getColumnIndexOrThrow("dashboard_layout_json")))
                assertEquals("STANDARD", c.getString(c.getColumnIndexOrThrow("dashboard_view_mode")))
                assertEquals(1, c.getInt(c.getColumnIndexOrThrow("show_fertility_pct")))
                assertEquals(1, c.getInt(c.getColumnIndexOrThrow("show_species_icons")))
                assertEquals(6, c.getInt(c.getColumnIndexOrThrow("dashboard_alert_count")))
                assertEquals("RIGHT", c.getString(c.getColumnIndexOrThrow("fab_position")))
                assertEquals(1, c.getInt(c.getColumnIndexOrThrow("fab_context_awareness")))
            }

            // Re-run must be idempotent (PRAGMA table_info guard)
            MIGRATION_5_6.migrate(db)

            // WAL checkpoint truncate must run safely
            db.query("PRAGMA wal_checkpoint(TRUNCATE)").use { c ->
                assertTrue(c.moveToFirst())
            }
        } finally {
            helper.close()
            dbFile.delete()
        }
    }

    private fun readColumns(db: SupportSQLiteDatabase, table: String): Set<String> {
        val out = mutableSetOf<String>()
        db.query("PRAGMA table_info(\"$table\")").use { cursor ->
            val idx = cursor.getColumnIndexOrThrow("name")
            while (cursor.moveToNext()) out.add(cursor.getString(idx))
        }
        return out
    }

    private fun openHelper(
        context: Context,
        dbFile: File,
        version: Int,
        onCreate: (SupportSQLiteDatabase) -> Unit
    ): SupportSQLiteOpenHelper {
        val config = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(dbFile.absolutePath)
            .callback(object : SupportSQLiteOpenHelper.Callback(version) {
                override fun onCreate(db: SupportSQLiteDatabase) = onCreate(db)
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            })
            .build()
        return FrameworkSQLiteOpenHelperFactory().create(config)
    }

    private fun createV5UserPreferences(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS user_preferences (
                pref_id INTEGER NOT NULL,
                active_farmer_id TEXT NOT NULL,
                locale_code TEXT NOT NULL,
                theme_mode TEXT NOT NULL,
                form_mode TEXT NOT NULL,
                fab_size TEXT NOT NULL,
                pinned_quick_actions_json TEXT NOT NULL DEFAULT '[]',
                alert_lead_days_json TEXT NOT NULL DEFAULT '{}',
                pin_hash TEXT,
                pin_salt TEXT,
                biometric_enabled INTEGER NOT NULL DEFAULT 0,
                auto_lock_minutes INTEGER NOT NULL DEFAULT 15,
                last_backgrounded_epoch_ms INTEGER,
                is_locked INTEGER NOT NULL DEFAULT 0,
                failed_pin_attempts INTEGER NOT NULL DEFAULT 0,
                lockout_until_epoch_ms INTEGER,
                backup_retention_count INTEGER NOT NULL DEFAULT 5,
                drive_backup_enabled INTEGER NOT NULL DEFAULT 0,
                onboarding_completed INTEGER NOT NULL DEFAULT 0,
                PRIMARY KEY(pref_id)
            )
            """.trimIndent()
        )
    }
}
