package com.vghost.dairysathiapp.data.backup

import android.content.Context
import androidx.room.withTransaction
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.BackupRecordEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

enum class BackupExportFormat(val extension: String) {
    JSON("json"),
    CSV("csv"),
    ZIP("zip")
}

sealed interface RestoreBackupResult {
    data object Success : RestoreBackupResult
    data class SchemaTooNew(val message: String = "Update app first") : RestoreBackupResult
    data object ChecksumMismatch : RestoreBackupResult
    data class RolledBack(val cause: Throwable) : RestoreBackupResult
    data class InvalidFormat(val message: String) : RestoreBackupResult
}

class LocalBackupManager(
    private val db: DairySathiDatabase,
    private val backupsRootDir: File,
    private val photosRootDir: File,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) {
    @Volatile
    var lastWalCheckpointExecuted: Boolean = false
        private set

    fun executeWalCheckpointTruncate() {
        db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { cursor ->
            cursor.moveToFirst()
        }
        lastWalCheckpointExecuted = true
    }

    suspend fun exportBackup(
        farmerId: String,
        backupType: String,
        format: BackupExportFormat = BackupExportFormat.ZIP
    ): Result<BackupRecordEntity> = runCatching {
        executeWalCheckpointTruncate()
        backupsRootDir.mkdirs()

        val now = clockMs()
        val backupId = UUID.randomUUID().toString()
        val sheds = db.shedDao().getAllForFarmer(farmerId)
        val animals = db.animalDao().getAllForFarmer(farmerId)
        val prefs = db.preferencesDao().get()
        val jsonPayload = buildJsonPayload(farmerId, now, sheds, animals, prefs)
        val csvPayload = buildAnimalsCsv(animals)

        val outFile = File(backupsRootDir, "dairy_sathi_${backupType.lowercase()}_$now.${format.extension}")
        when (format) {
            BackupExportFormat.JSON -> outFile.writeText(jsonPayload)
            BackupExportFormat.CSV -> outFile.writeText(csvPayload)
            BackupExportFormat.ZIP -> writeZipBundle(outFile, jsonPayload, csvPayload)
        }

        val checksum = sha256Hex(outFile)
        val expiresAt = if (backupType == TYPE_PRE_ACTION) {
            now + PRE_ACTION_RETENTION_MS
        } else {
            null
        }
        val record = BackupRecordEntity(
            backupId = backupId,
            farmerId = farmerId,
            backupType = backupType,
            filePath = outFile.absolutePath,
            schemaVersion = CURRENT_SCHEMA_VERSION,
            checksumSha256 = checksum,
            createdAt = now,
            expiresAt = expiresAt
        )
        db.backupRecordDao().insert(record)
        record
    }

    suspend fun pruneScheduledBackups(farmerId: String, retentionCount: Int) {
        val keepCount = retentionCount.coerceIn(1, 10)
        val scheduled = db.backupRecordDao().getByTypeForFarmer(farmerId, TYPE_SCHEDULED)
        if (scheduled.size <= keepCount) return

        val toDelete = scheduled.drop(keepCount)
        toDelete.forEach { record ->
            runCatching { File(record.filePath).delete() }
        }
        db.backupRecordDao().deleteByIds(toDelete.map { it.backupId })
    }

    suspend fun restoreFromBackup(
        farmerId: String,
        backupFile: File,
        expectedChecksumSha256: String?,
        simulateMidRestoreError: Boolean = false
    ): RestoreBackupResult {
        if (!backupFile.exists()) {
            return RestoreBackupResult.InvalidFormat("Backup file not found")
        }
        if (expectedChecksumSha256 != null) {
            val actualChecksum = sha256Hex(backupFile)
            if (!actualChecksum.equals(expectedChecksumSha256, ignoreCase = true)) {
                return RestoreBackupResult.ChecksumMismatch
            }
        }

        val rootJson = runCatching { readJsonFromBackupFile(backupFile) }
            .getOrElse { return RestoreBackupResult.InvalidFormat(it.message ?: "Corrupt backup") }

        val schemaVersion = rootJson.optString("schema_version", "")
        if (compareSemver(schemaVersion, CURRENT_SCHEMA_VERSION) > 0) {
            return RestoreBackupResult.SchemaTooNew("Update app first")
        }

        val preAction = exportBackup(farmerId, TYPE_PRE_ACTION, BackupExportFormat.ZIP)
            .getOrElse { return RestoreBackupResult.RolledBack(it) }

        return try {
            applyJsonToDatabase(farmerId, rootJson, simulateMidRestoreError)
            RestoreBackupResult.Success
        } catch (t: Throwable) {
            val preActionJson = readJsonFromBackupFile(File(preAction.filePath))
            applyJsonToDatabase(farmerId, preActionJson, simulateMidRestoreError = false)
            cleanupStaleSidecars(backupsRootDir)
            RestoreBackupResult.RolledBack(t)
        }
    }

    private suspend fun applyJsonToDatabase(
        farmerId: String,
        rootJson: JSONObject,
        simulateMidRestoreError: Boolean
    ) {
        val sheds = parseSheds(farmerId, rootJson.optJSONArray("sheds") ?: JSONArray())
        val animals = parseAnimals(farmerId, rootJson.optJSONArray("animals") ?: JSONArray())
        val prefsJson = rootJson.optJSONObject("user_preferences")

        db.withTransaction {
            db.animalDao().deleteAllForFarmer(farmerId)
            db.shedDao().deleteAllForFarmer(farmerId)

            sheds.forEach { db.shedDao().upsert(it) }
            if (simulateMidRestoreError) {
                error("Simulated mid-restore failure")
            }
            if (animals.isNotEmpty()) {
                db.animalDao().insertAll(animals)
            }
            restoreUserPreferences(farmerId, prefsJson)
        }
    }

    private suspend fun restoreUserPreferences(farmerId: String, prefsJson: JSONObject?) {
        db.preferencesDao().insertIfAbsent(UserPreferencesEntity(activeFarmerId = farmerId))
        val layoutJson = prefsJson?.optString("dashboard_layout_json", "[]").takeUnless { it.isNullOrBlank() } ?: "[]"
        val viewMode = prefsJson?.optString("dashboard_view_mode", "STANDARD").takeUnless { it.isNullOrBlank() } ?: "STANDARD"
        val showFertilityPct = prefsJson?.optBoolean("show_fertility_pct", true) ?: true
        val showSpeciesIcons = prefsJson?.optBoolean("show_species_icons", true) ?: true
        val alertCount = (prefsJson?.optInt("dashboard_alert_count", 6) ?: 6).coerceIn(3, 10)
        val fabPosition = prefsJson?.optString("fab_position", "RIGHT").takeUnless { it.isNullOrBlank() } ?: "RIGHT"
        val fabContextAwareness = prefsJson?.optBoolean("fab_context_awareness", true) ?: true

        db.preferencesDao().updateDashboardAndFabPreferences(
            layoutJson = layoutJson,
            viewMode = viewMode,
            showFertilityPct = showFertilityPct,
            showSpeciesIcons = showSpeciesIcons,
            alertCount = alertCount,
            fabPosition = fabPosition,
            fabContextAwareness = fabContextAwareness
        )
    }

    private fun readJsonFromBackupFile(file: File): JSONObject {
        val text = if (file.extension.equals("zip", ignoreCase = true)) {
            ZipFile(file).use { zip ->
                val entry = zip.getEntry("backup.json") ?: error("Missing backup.json in ZIP")
                zip.getInputStream(entry).bufferedReader().readText()
            }
        } else {
            file.readText()
        }
        return JSONObject(text)
    }

    private fun writeZipBundle(outFile: File, jsonPayload: String, csvPayload: String) {
        ZipOutputStream(FileOutputStream(outFile)).use { zos ->
            zos.putNextEntry(ZipEntry("backup.json"))
            zos.write(jsonPayload.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            zos.putNextEntry(ZipEntry("animals.csv"))
            zos.write(csvPayload.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            photosRootDir.listFiles()?.filter { it.isFile }?.forEach { photo ->
                zos.putNextEntry(ZipEntry("animal_photos/${photo.name}"))
                photo.inputStream().use { it.copyTo(zos) }
                zos.closeEntry()
            }
        }
    }

    private fun buildJsonPayload(
        farmerId: String,
        exportedAtMs: Long,
        sheds: List<ShedEntity>,
        animals: List<AnimalEntity>,
        prefs: UserPreferencesEntity?
    ): String {
        val shedsArray = JSONArray().apply {
            sheds.forEach { s ->
                put(
                    JSONObject().apply {
                        put("shed_id", s.shedId)
                        put("name", s.name)
                        put("description", s.description ?: JSONObject.NULL)
                        put("sort_order", s.sortOrder)
                        put("is_deleted", s.isDeleted)
                    }
                )
            }
        }
        val animalsArray = JSONArray().apply {
            animals.forEach { a ->
                put(
                    JSONObject().apply {
                        put("animal_id", a.animalId)
                        put("tag_number", a.tagNumber ?: JSONObject.NULL)
                        put("previous_tags_json", a.previousTagsJson)
                        put("previous_tags_search", a.previousTagsSearch)
                        put("phonetic_tokens", a.phoneticTokens)
                        put("name", a.name)
                        put("species", a.species)
                        put("breed", a.breed)
                        put("sex", a.sex)
                        put("age_estimator_mode", a.ageEstimatorMode)
                        put("dob_epoch_day", a.dobEpochDay ?: JSONObject.NULL)
                        put("age_group", a.ageGroup ?: JSONObject.NULL)
                        put("lactation_number", a.lactationNumber ?: JSONObject.NULL)
                        put("mother_id", a.motherId ?: JSONObject.NULL)
                        put("father_id", a.fatherId ?: JSONObject.NULL)
                        put("shed_id", a.shedId ?: JSONObject.NULL)
                        put("repro_status", a.reproStatus ?: JSONObject.NULL)
                        put("is_quarantined", a.isQuarantined)
                        put("withdrawal_end_epoch_day", a.withdrawalEndEpochDay ?: JSONObject.NULL)
                        put("acquisition_type", a.acquisitionType)
                        put("purchase_date_epoch_day", a.purchaseDateEpochDay ?: JSONObject.NULL)
                        put("is_grandfathered", a.isGrandfathered)
                        put("photo_path", a.photoPath ?: JSONObject.NULL)
                        put("status", a.status)
                        put("created_at", a.createdAt)
                        put("updated_at", a.updatedAt)
                    }
                )
            }
        }
        return JSONObject().apply {
            put("schema_version", CURRENT_SCHEMA_VERSION)
            put("farmer_id", farmerId)
            put("exported_at", exportedAtMs)
            put("sheds", shedsArray)
            put("animals", animalsArray)
            if (prefs != null) {
                put(
                    "user_preferences",
                    JSONObject().apply {
                        put("dashboard_layout_json", prefs.dashboardLayoutJson)
                        put("dashboard_view_mode", prefs.dashboardViewMode)
                        put("show_fertility_pct", prefs.showFertilityPct)
                        put("show_species_icons", prefs.showSpeciesIcons)
                        put("dashboard_alert_count", prefs.dashboardAlertCount)
                        put("fab_position", prefs.fabPosition)
                        put("fab_context_awareness", prefs.fabContextAwareness)
                    }
                )
            }
        }.toString()
    }

    private fun buildAnimalsCsv(animals: List<AnimalEntity>): String = buildString {
        appendLine("animal_id,tag_number,name,species,breed,sex,status")
        animals.forEach { a ->
            appendLine("${a.animalId},${a.tagNumber.orEmpty()},${a.name},${a.species},${a.breed},${a.sex},${a.status}")
        }
    }

    private fun parseSheds(farmerId: String, array: JSONArray): List<ShedEntity> =
        (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            ShedEntity(
                shedId = obj.getString("shed_id"),
                farmerId = farmerId,
                name = obj.getString("name"),
                description = obj.optString("description").takeIf { !obj.isNull("description") && it.isNotEmpty() },
                sortOrder = obj.optInt("sort_order", 0),
                isDeleted = obj.optBoolean("is_deleted", false)
            )
        }

    private fun parseAnimals(farmerId: String, array: JSONArray): List<AnimalEntity> =
        (0 until array.length()).map { i ->
            val obj = array.getJSONObject(i)
            AnimalEntity(
                animalId = obj.getString("animal_id"),
                farmerId = farmerId,
                tagNumber = obj.optString("tag_number").takeIf { !obj.isNull("tag_number") && it.isNotEmpty() },
                previousTagsJson = obj.optString("previous_tags_json", "[]"),
                previousTagsSearch = obj.optString("previous_tags_search", ""),
                phoneticTokens = obj.optString("phonetic_tokens", ""),
                name = obj.getString("name"),
                species = obj.getString("species"),
                breed = obj.getString("breed"),
                sex = obj.getString("sex"),
                ageEstimatorMode = obj.getString("age_estimator_mode"),
                dobEpochDay = if (obj.isNull("dob_epoch_day")) null else obj.getLong("dob_epoch_day"),
                ageGroup = obj.optString("age_group").takeIf { !obj.isNull("age_group") && it.isNotEmpty() },
                lactationNumber = if (obj.isNull("lactation_number")) null else obj.getInt("lactation_number"),
                motherId = obj.optString("mother_id").takeIf { !obj.isNull("mother_id") && it.isNotEmpty() },
                fatherId = obj.optString("father_id").takeIf { !obj.isNull("father_id") && it.isNotEmpty() },
                shedId = obj.optString("shed_id").takeIf { !obj.isNull("shed_id") && it.isNotEmpty() },
                reproStatus = obj.optString("repro_status").takeIf { !obj.isNull("repro_status") && it.isNotEmpty() },
                isQuarantined = obj.optBoolean("is_quarantined", false),
                withdrawalEndEpochDay = if (obj.isNull("withdrawal_end_epoch_day")) null else obj.getLong("withdrawal_end_epoch_day"),
                acquisitionType = obj.getString("acquisition_type"),
                purchaseDateEpochDay = if (obj.isNull("purchase_date_epoch_day")) null else obj.getLong("purchase_date_epoch_day"),
                isGrandfathered = obj.optBoolean("is_grandfathered", false),
                photoPath = obj.optString("photo_path").takeIf { !obj.isNull("photo_path") && it.isNotEmpty() },
                status = obj.getString("status"),
                createdAt = obj.getLong("created_at"),
                updatedAt = obj.getLong("updated_at")
            )
        }

    private fun sha256Hex(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(8192)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun compareSemver(a: String, b: String): Int {
        val partsA = a.split(".").map { it.toIntOrNull() ?: 0 }
        val partsB = b.split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(partsA.size, partsB.size)
        for (i in 0 until maxLen) {
            val va = partsA.getOrElse(i) { 0 }
            val vb = partsB.getOrElse(i) { 0 }
            if (va != vb) return va.compareTo(vb)
        }
        return 0
    }

    companion object {
        const val CURRENT_SCHEMA_VERSION = "3.3.0"
        const val TYPE_MANUAL = "MANUAL"
        const val TYPE_SCHEDULED = "SCHEDULED"
        const val TYPE_PRE_ACTION = "PRE_ACTION"
        const val PRE_ACTION_RETENTION_MS = 7L * 86_400_000L

        fun defaultForContext(context: Context, db: DairySathiDatabase): LocalBackupManager =
            LocalBackupManager(
                db = db,
                backupsRootDir = File(context.filesDir, "DairySathi/Backups"),
                photosRootDir = File(context.filesDir, "animal_photos")
            )

        fun cleanupStaleSidecars(dir: File) {
            File(dir, "${DairySathiDatabase.DB_NAME}-wal").delete()
            File(dir, "${DairySathiDatabase.DB_NAME}-shm").delete()
        }
    }
}
