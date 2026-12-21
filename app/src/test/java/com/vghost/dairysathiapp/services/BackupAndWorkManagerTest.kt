package com.vghost.dairysathiapp.services

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import com.vghost.dairysathiapp.data.backup.BackupExportFormat
import com.vghost.dairysathiapp.data.backup.LocalBackupManager
import com.vghost.dairysathiapp.data.backup.RestoreBackupResult
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.BackupRecordEntity
import com.vghost.dairysathiapp.data.local.entity.DeletionMetadataEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.util.zip.ZipFile

@RunWith(RobolectricTestRunner::class)
class BackupAndWorkManagerTest {

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private lateinit var backupDir: File
    private lateinit var photosDir: File
    private lateinit var backupManager: LocalBackupManager
    private var nowMs: Long = 1_700_000_000_000L
    private var todayEpochDay: Long = 19_675L

    private val farmerId = "guest_test_farmer"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()

        backupDir = File(context.cacheDir, "test_backups_${System.nanoTime()}").apply { mkdirs() }
        photosDir = File(context.filesDir, "animal_photos").apply { mkdirs() }
        backupManager = LocalBackupManager(
            db = db,
            backupsRootDir = backupDir,
            photosRootDir = photosDir,
            clockMs = { nowMs }
        )

        runBlocking {
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerId,
                    ownerName = "Rameshbhai",
                    farmName = "Rameshbhai's Farm",
                    village = "Anand",
                    coopName = "Amul",
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            )
            db.preferencesDao().upsert(
                UserPreferencesEntity(
                    prefId = 1,
                    activeFarmerId = farmerId,
                    backupRetentionCount = 2,
                    driveBackupEnabled = false,
                    onboardingCompleted = true
                )
            )
            db.shedDao().upsert(
                ShedEntity(
                    shedId = "shed_1",
                    farmerId = farmerId,
                    name = "Main Shed",
                    description = null,
                    sortOrder = 0,
                    isDeleted = false
                )
            )
            db.animalDao().upsert(
                sampleAnimal("a_active", "Ganga", "GJ-01", "ACTIVE")
            )
            db.animalDao().upsert(
                sampleAnimal("a_arch", "Kaveri", "GJ-02", "ARCHIVED")
            )
            db.animalDao().upsert(
                sampleAnimal("a_trash", "Narmada", "GJ-03", "TRASHED")
            )
        }
    }

    @After
    fun tearDown() {
        db.close()
        backupDir.deleteRecursively()
        photosDir.deleteRecursively()
    }

    @Test
    fun exportJsonCsvZip_runsWalCheckpointIncludesAllStatusesPhotosAndChecksum() = runBlocking {
        val photoFile = File(photosDir, "a_active.jpg").apply {
            writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0x01, 0x02))
        }
        assertTrue(photoFile.exists())

        val jsonExport = backupManager.exportBackup(
            farmerId = farmerId,
            backupType = "MANUAL",
            format = BackupExportFormat.JSON
        ).getOrThrow()
        assertTrue(backupManager.lastWalCheckpointExecuted)
        val jsonObj = JSONObject(File(jsonExport.filePath).readText())
        assertEquals("3.3.0", jsonObj.getString("schema_version"))
        assertEquals(farmerId, jsonObj.getString("farmer_id"))
        assertEquals(3, jsonObj.getJSONArray("animals").length())

        val csvExport = backupManager.exportBackup(
            farmerId = farmerId,
            backupType = "MANUAL",
            format = BackupExportFormat.CSV
        ).getOrThrow()
        val csvText = File(csvExport.filePath).readText()
        assertTrue(csvText.contains("a_active"))
        assertTrue(csvText.contains("a_arch"))
        assertTrue(csvText.contains("a_trash"))

        val zipExport = backupManager.exportBackup(
            farmerId = farmerId,
            backupType = "MANUAL",
            format = BackupExportFormat.ZIP
        ).getOrThrow()
        ZipFile(File(zipExport.filePath)).use { zip ->
            assertNotNull(zip.getEntry("backup.json"))
            assertNotNull(zip.getEntry("animals.csv"))
            assertNotNull(zip.getEntry("animal_photos/a_active.jpg"))
        }

        val records = db.backupRecordDao().getForFarmer(farmerId)
        assertEquals(3, records.size)
        assertTrue(records.all { it.checksumSha256.length == 64 })
    }

    @Test
    fun restoreValidation_blocksNewerSchemaAndTamperedChecksumWithoutModifyingLiveData() = runBlocking {
        val exported = backupManager.exportBackup(
            farmerId = farmerId,
            backupType = "MANUAL",
            format = BackupExportFormat.JSON
        ).getOrThrow()

        // 1. Newer schema_version blocked
        val newerSchemaFile = File(backupDir, "newer_schema.json")
        val newerJson = JSONObject(File(exported.filePath).readText()).apply {
            put("schema_version", "4.0.0")
        }
        newerSchemaFile.writeText(newerJson.toString())
        val schemaResult = backupManager.restoreFromBackup(
            farmerId = farmerId,
            backupFile = newerSchemaFile,
            expectedChecksumSha256 = null
        )
        assertTrue(schemaResult is RestoreBackupResult.SchemaTooNew)
        assertEquals("Update app first", (schemaResult as RestoreBackupResult.SchemaTooNew).message)

        // 2. Tampered checksum rejected without touching live DB
        val tamperedFile = File(backupDir, "tampered.json")
        tamperedFile.writeText(File(exported.filePath).readText().replace("Ganga", "TamperedGanga"))
        val checksumResult = backupManager.restoreFromBackup(
            farmerId = farmerId,
            backupFile = tamperedFile,
            expectedChecksumSha256 = exported.checksumSha256
        )
        assertTrue(checksumResult is RestoreBackupResult.ChecksumMismatch)
        assertEquals("Ganga", db.animalDao().getById(farmerId, "a_active")!!.name)
    }

    @Test
    fun restore_creates7DayPreActionSnapshotAndRollsBackOnMidRestoreFailure() = runBlocking {
        val exported = backupManager.exportBackup(
            farmerId = farmerId,
            backupType = "MANUAL",
            format = BackupExportFormat.JSON
        ).getOrThrow()

        // Mutate live DB after backup
        db.animalDao().upsert(sampleAnimal("a_new_live", "Yamuna", "GJ-99", "ACTIVE"))
        assertNotNull(db.animalDao().getById(farmerId, "a_new_live"))

        // Simulate mid-restore failure after wipe/partial write
        val failedRestore = backupManager.restoreFromBackup(
            farmerId = farmerId,
            backupFile = File(exported.filePath),
            expectedChecksumSha256 = exported.checksumSha256,
            simulateMidRestoreError = true
        )
        assertTrue(failedRestore is RestoreBackupResult.RolledBack)

        // Live data restored back to PreAction snapshot state
        assertNotNull(db.animalDao().getById(farmerId, "a_new_live"))
        assertEquals("Ganga", db.animalDao().getById(farmerId, "a_active")!!.name)

        // PreAction snapshot exists with 7-day expiry
        val preActions = db.backupRecordDao().getForFarmer(farmerId)
            .filter { it.backupType == "PRE_ACTION" }
        assertEquals(1, preActions.size)
        val preAction = preActions.first()
        assertEquals(preAction.createdAt + 7L * 86_400_000L, preAction.expiresAt)
    }

    @Test
    fun dailyBackupWorker_retains1To10ScheduledAndNeverDeletesManual() = runBlocking {
        // Seed 1 MANUAL backup
        backupManager.exportBackup(farmerId, "MANUAL", BackupExportFormat.ZIP).getOrThrow()

        // Run DailyBackupWorker 3 times with retention = 2
        repeat(3) { idx ->
            nowMs += 60_000L * (idx + 1)
            val worker = TestListenableWorkerBuilder<DailyBackupWorker>(context).build()
            DailyBackupWorker.overrideDependencies(db, backupManager)
            val result = worker.doWork()
            assertEquals(ListenableWorker.Result.success(), result)
        }

        val records = db.backupRecordDao().getForFarmer(farmerId)
        val scheduled = records.filter { it.backupType == "SCHEDULED" }
        val manual = records.filter { it.backupType == "MANUAL" }
        assertEquals(2, scheduled.size)
        assertEquals(1, manual.size)
    }

    @Test
    fun trashPurgeAndMaintenanceWorker_purgesExpiredPreActionDraftsTrashAndRatchetsGrandfathered() = runBlocking {
        val expiredTime = nowMs - 1_000L
        // Expired PRE_ACTION (>7d)
        db.backupRecordDao().insert(
            BackupRecordEntity(
                backupId = "pre_expired",
                farmerId = farmerId,
                backupType = "PRE_ACTION",
                filePath = File(backupDir, "expired.zip").apply { writeText("x") }.absolutePath,
                schemaVersion = "3.2.0",
                checksumSha256 = "0".repeat(64),
                createdAt = expiredTime - 7L * 86_400_000L,
                expiresAt = expiredTime
            )
        )
        // Expired form draft (>7d)
        db.formDraftDao().upsert(
            FormDraftEntity(
                draftId = "draft_expired",
                farmerId = farmerId,
                formType = "ANIMAL",
                targetEntityId = "NEW",
                payloadJson = "{}",
                updatedAt = expiredTime - 7L * 86_400_000L,
                expiresAt = expiredTime
            )
        )
        // Expired TRASHED animal (>30d)
        db.deletionMetadataDao().insert(
            DeletionMetadataEntity(
                deletionId = "del_expired",
                farmerId = farmerId,
                entityType = "ANIMAL",
                entityId = "a_trash",
                parentEntityId = null,
                deletedAt = expiredTime - 30L * 86_400_000L,
                purgeAfter = expiredTime,
                cascadePayloadJson = "{}"
            )
        )
        // Purchased animal past 7 days (should ratchet isGrandfathered = true)
        db.animalDao().upsert(
            sampleAnimal("a_purchased", "Laxmi", "GJ-10", "ACTIVE").copy(
                acquisitionType = "PURCHASED",
                purchaseDateEpochDay = todayEpochDay - 7L,
                isGrandfathered = false
            )
        )

        val worker = TestListenableWorkerBuilder<TrashPurgeAndMaintenanceWorker>(context).build()
        TrashPurgeAndMaintenanceWorker.overrideDependencies(
            database = db,
            clockMs = { nowMs },
            epochDayClock = { todayEpochDay }
        )
        val result = worker.doWork()
        assertEquals(ListenableWorker.Result.success(), result)

        assertNull(db.animalDao().getById(farmerId, "a_trash"))
        assertNull(db.formDraftDao().getDraft(farmerId, "ANIMAL", "NEW"))
        assertTrue(db.backupRecordDao().getForFarmer(farmerId).none { it.backupId == "pre_expired" })
        assertTrue(db.animalDao().getById(farmerId, "a_purchased")!!.isGrandfathered)
    }

    @Test
    fun driveUpload_enqueuesConnectedOneTimeWorkOnlyWhenEnabledAndUploadsViaDriveFileScope() = runBlocking {
        val workManager = WorkManager.getInstance(context)

        // Disabled -> no Drive work enqueued
        DailyBackupWorker.overrideDependencies(db, backupManager)
        val offlineWorker = TestListenableWorkerBuilder<DailyBackupWorker>(context).build()
        assertEquals(ListenableWorker.Result.success(), offlineWorker.doWork())
        val infosWhenDisabled = workManager.getWorkInfosByTag(DriveUploadWorker.WORK_TAG).get()
        assertTrue(infosWhenDisabled.isEmpty())

        // Enabled -> enqueues CONNECTED OneTimeWorkRequest
        db.preferencesDao().upsert(
            db.preferencesDao().get()!!.copy(driveBackupEnabled = true)
        )
        val enabledWorker = TestListenableWorkerBuilder<DailyBackupWorker>(context).build()
        assertEquals(ListenableWorker.Result.success(), enabledWorker.doWork())
        val infosWhenEnabled = workManager.getWorkInfosByTag(DriveUploadWorker.WORK_TAG).get()
        assertEquals(1, infosWhenEnabled.size)
        val info = infosWhenEnabled.first()
        assertTrue(info.state == WorkInfo.State.ENQUEUED || info.state == WorkInfo.State.RUNNING || info.state == WorkInfo.State.SUCCEEDED)

        // Verify DriveUploadWorker uses drive.file scope client
        var capturedScope: String? = null
        DriveUploadWorker.overrideDependencies(
            database = db,
            driveClient = object : DriveVaultClient {
                override suspend fun uploadBackup(
                    file: File,
                    checksumSha256: String,
                    oauthScope: String
                ): Result<String> {
                    capturedScope = oauthScope
                    return Result.success("drive_file_123")
                }
            }
        )
        val driveWorker = TestListenableWorkerBuilder<DriveUploadWorker>(context).build()
        assertEquals(ListenableWorker.Result.success(), driveWorker.doWork())
        assertEquals(DriveVaultClient.DRIVE_FILE_SCOPE, capturedScope)

        // Verify periodic scheduler constraints
        val request = BackupWorkScheduler.buildDailyBackupWorkRequest()
        assertEquals(NetworkType.NOT_REQUIRED, request.workSpec.constraints.requiredNetworkType)
        assertTrue(request.workSpec.constraints.requiresBatteryNotLow())
    }

    private fun sampleAnimal(id: String, name: String, tag: String, status: String) = AnimalEntity(
        animalId = id,
        farmerId = farmerId,
        tagNumber = tag,
        previousTagsJson = "[]",
        previousTagsSearch = "",
        phoneticTokens = name.lowercase(),
        name = name,
        species = "COW",
        breed = "Gir",
        sex = "FEMALE",
        ageEstimatorMode = "AGE_GROUP",
        dobEpochDay = null,
        ageGroup = "ADULT",
        lactationNumber = 2,
        motherId = null,
        fatherId = null,
        shedId = "shed_1",
        reproStatus = "MILKING",
        isQuarantined = false,
        withdrawalEndEpochDay = null,
        acquisitionType = "BORN",
        purchaseDateEpochDay = null,
        isGrandfathered = false,
        photoPath = null,
        status = status,
        createdAt = nowMs,
        updatedAt = nowMs
    )
}
