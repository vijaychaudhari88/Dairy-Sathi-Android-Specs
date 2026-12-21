package com.vghost.dairysathiapp.services

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.backup.BackupExportFormat
import com.vghost.dairysathiapp.data.backup.LocalBackupManager
import com.vghost.dairysathiapp.data.backup.RestoreBackupResult
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

@RunWith(RobolectricTestRunner::class)
class LocalBackupManagerV330Test {

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private lateinit var backupsDir: File
    private lateinit var photosDir: File
    private lateinit var manager: LocalBackupManager

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        backupsDir = File(context.cacheDir, "backups_${System.nanoTime()}").apply { mkdirs() }
        photosDir = File(context.cacheDir, "photos_${System.nanoTime()}").apply { mkdirs() }
        manager = LocalBackupManager(db, backupsDir, photosDir, clockMs = { 1_700_000_000_000L })
    }

    @After
    fun teardown() {
        db.close()
        backupsDir.deleteRecursively()
        photosDir.deleteRecursively()
    }

    @Test
    fun `exportBackup writes schema_version 3_3_0 and includes user_preferences`() = runBlocking {
        seedFarmerAndPrefs()
        db.preferencesDao().updateDashboardViewMode("COMPACT")
        db.preferencesDao().updateShowFertilityPct(false)
        db.preferencesDao().updateDashboardAlertCount(8)
        db.preferencesDao().updateFabPosition("LEFT")
        db.preferencesDao().updateFabContextAwareness(false)

        val record = manager.exportBackup("f1", LocalBackupManager.TYPE_MANUAL, BackupExportFormat.JSON).getOrThrow()
        assertEquals("3.3.0", LocalBackupManager.CURRENT_SCHEMA_VERSION)
        assertEquals("3.3.0", record.schemaVersion)
        assertTrue(manager.lastWalCheckpointExecuted)

        val root = JSONObject(File(record.filePath).readText())
        assertEquals("3.3.0", root.getString("schema_version"))
        val prefs = root.getJSONObject("user_preferences")
        assertEquals("COMPACT", prefs.getString("dashboard_view_mode"))
        assertEquals(false, prefs.getBoolean("show_fertility_pct"))
        assertEquals(8, prefs.getInt("dashboard_alert_count"))
        assertEquals("LEFT", prefs.getString("fab_position"))
        assertEquals(false, prefs.getBoolean("fab_context_awareness"))
    }

    @Test
    fun `restoreFromBackup 3_3_0 restores user_preferences even if pref_id 1 row missing`() = runBlocking {
        seedFarmerAndPrefs()
        val payload = JSONObject().apply {
            put("schema_version", "3.3.0")
            put("farmer_id", "f1")
            put("exported_at", 1_700_000_000_000L)
            put("sheds", org.json.JSONArray())
            put("animals", org.json.JSONArray())
            put("user_preferences", JSONObject().apply {
                put("dashboard_layout_json", """["HERD","FERTILITY"]""")
                put("dashboard_view_mode", "ANALYTICS_FOCUS")
                put("show_fertility_pct", false)
                put("show_species_icons", false)
                put("dashboard_alert_count", 4)
                put("fab_position", "LEFT")
                put("fab_context_awareness", false)
            })
        }
        val file = File(backupsDir, "restore_330.json").apply { writeText(payload.toString()) }
        db.openHelper.writableDatabase.execSQL("DELETE FROM user_preferences")

        val result = manager.restoreFromBackup("f1", file, expectedChecksumSha256 = null)
        assertEquals(RestoreBackupResult.Success, result)

        val restored = db.preferencesDao().get()
        assertNotNull(restored)
        assertEquals("ANALYTICS_FOCUS", restored!!.dashboardViewMode)
        assertEquals(false, restored.showFertilityPct)
        assertEquals(false, restored.showSpeciesIcons)
        assertEquals(4, restored.dashboardAlertCount)
        assertEquals("LEFT", restored.fabPosition)
        assertEquals(false, restored.fabContextAwareness)
    }

    @Test
    fun `restoreFromBackup 3_2_0 without user_preferences applies backward-compatible defaults`() = runBlocking {
        seedFarmerAndPrefs()
        db.preferencesDao().updateDashboardViewMode("COMPACT")
        db.preferencesDao().updateFabPosition("LEFT")

        val legacy = JSONObject().apply {
            put("schema_version", "3.2.0")
            put("farmer_id", "f1")
            put("exported_at", 1_700_000_000_000L)
            put("sheds", org.json.JSONArray())
            put("animals", org.json.JSONArray())
        }
        val file = File(backupsDir, "legacy_320.json").apply { writeText(legacy.toString()) }

        val result = manager.restoreFromBackup("f1", file, expectedChecksumSha256 = null)
        assertEquals(RestoreBackupResult.Success, result)

        val restored = db.preferencesDao().get()!!
        assertEquals("[]", restored.dashboardLayoutJson)
        assertEquals("STANDARD", restored.dashboardViewMode)
        assertEquals(true, restored.showFertilityPct)
        assertEquals(true, restored.showSpeciesIcons)
        assertEquals(6, restored.dashboardAlertCount)
        assertEquals("RIGHT", restored.fabPosition)
        assertEquals(true, restored.fabContextAwareness)
    }

    private suspend fun seedFarmerAndPrefs() {
        val now = 1_700_000_000_000L
        db.farmerDao().upsert(FarmerEntity("f1", "Ramesh", "Gokul", "Anand", "Amul", now, now))
        db.preferencesDao().insertIfAbsent(UserPreferencesEntity(activeFarmerId = "f1"))
    }
}
