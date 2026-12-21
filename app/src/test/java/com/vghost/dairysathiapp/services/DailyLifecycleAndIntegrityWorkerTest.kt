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
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.CalvingRecordEntity
import com.vghost.dairysathiapp.data.local.entity.DeletionMetadataEntity
import com.vghost.dairysathiapp.data.local.entity.DismissedAlertArchiveEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.FinancialTransactionEntity
import com.vghost.dairysathiapp.data.local.entity.HeatRecordEntity
import com.vghost.dairysathiapp.data.local.entity.PregnancyTestEntity
import com.vghost.dairysathiapp.data.local.entity.ProductionStatusEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import kotlinx.coroutines.runBlocking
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
import org.robolectric.annotation.Config
import java.io.File
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DailyLifecycleAndIntegrityWorkerTest {

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private val farmerA = "farmer_a"
    private val farmerB = "farmer_b"
    private val todayEpochDay = 20_500L
    private val nowMs = todayEpochDay * 86_400_000L

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()

        runBlocking {
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerA,
                    ownerName = "Ramesh Patel",
                    farmName = "Anand Dairy",
                    village = "Anand",
                    coopName = "Amul",
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            )
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerB,
                    ownerName = "Suresh Desai",
                    farmName = "Mehsana Farm",
                    village = "Mehsana",
                    coopName = "Dudhsagar",
                    createdAt = nowMs,
                    updatedAt = nowMs
                )
            )
            db.preferencesDao().upsert(
                UserPreferencesEntity(
                    activeFarmerId = farmerA,
                    onboardingCompleted = true
                )
            )
        }

        DailyLifecycleAndIntegrityWorker.overrideDependencies(
            database = db,
            clockMs = { nowMs },
            epochDayClock = { todayEpochDay }
        )
    }

    @After
    fun teardown() {
        db.close()
        File(context.filesDir, "cold_archive").deleteRecursively()
        context.getSharedPreferences(DailyLifecycleScheduler.PREFS_NAME, Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun scheduler_aligns_to_02am_and_triggers_catchup_only_when_stale_over_24h() {
        val zone = ZoneId.of("Asia/Kolkata")
        val before2Am = ZonedDateTime.of(2026, 12, 8, 1, 0, 0, 0, zone)
        val reqBefore = DailyLifecycleScheduler.buildDailyWorkRequest(before2Am)
        assertEquals(NetworkType.NOT_REQUIRED, reqBefore.workSpec.constraints.requiredNetworkType)
        assertEquals(TimeUnit.HOURS.toMillis(24), reqBefore.workSpec.intervalDuration)
        assertTrue(reqBefore.workSpec.initialDelay in 1L..TimeUnit.HOURS.toMillis(2))

        val after2Am = ZonedDateTime.of(2026, 12, 8, 10, 0, 0, 0, zone)
        val reqAfter = DailyLifecycleScheduler.buildDailyWorkRequest(after2Am)
        assertTrue(reqAfter.workSpec.initialDelay in TimeUnit.HOURS.toMillis(15)..TimeUnit.HOURS.toMillis(17))

        // Fresh run (<= 24h) should NOT enqueue catch-up
        val skipped = DailyLifecycleScheduler.enqueueCatchUpIfStale(
            context = context,
            nowUtcMs = nowMs,
            lastAuditRunUtcMs = nowMs - TimeUnit.HOURS.toMillis(12)
        )
        assertFalse(skipped)

        // Stale run (> 24h) SHOULD enqueue catch-up
        val enqueued = DailyLifecycleScheduler.enqueueCatchUpIfStale(
            context = context,
            nowUtcMs = nowMs,
            lastAuditRunUtcMs = nowMs - TimeUnit.HOURS.toMillis(25)
        )
        assertTrue(enqueued)

        val infos = WorkManager.getInstance(context)
            .getWorkInfosByTag(DailyLifecycleScheduler.TAG_CATCH_UP)
            .get()
        assertEquals(1, infos.size)
        assertTrue(infos.first().state == WorkInfo.State.ENQUEUED || infos.first().state == WorkInfo.State.RUNNING || infos.first().state == WorkInfo.State.SUCCEEDED)
    }

    @Test
    fun chunked_execution_processes_120_animals_without_stall() = runBlocking {
        repeat(120) { idx ->
            db.animalDao().insert(
                sampleAnimal(
                    id = "herd_$idx",
                    name = "Cow$idx",
                    tag = "TAG-$idx",
                    dobEpochDay = todayEpochDay - 220L,
                    ageGroup = "CALF",
                    sex = "FEMALE"
                )
            )
        }

        val worker = TestListenableWorkerBuilder<DailyLifecycleAndIntegrityWorker>(context).build()
        val result = worker.doWork()
        assertEquals(ListenableWorker.Result.success(), result)

        val all = db.animalDao().getAllForFarmer(farmerA)
        assertEquals(120, all.size)
        assertTrue(all.all { it.ageGroup == "WEANER" })
        assertTrue(DailyLifecycleAndIntegrityWorker.lastProcessedChunkCount >= 3)
    }

    @Test
    fun daily_life_clock_promotes_age_groups_without_promoting_heifer_to_adult_and_ratchets_stage_rules() = runBlocking {
        // 1. Calf -> Weaner (>= 210d)
        db.animalDao().insert(
            sampleAnimal(
                id = "calf_to_weaner",
                name = "Gauri",
                dobEpochDay = todayEpochDay - 210L,
                ageGroup = "CALF",
                sex = "FEMALE"
            )
        )
        // 2. Weaner -> Heifer (>= 395d)
        db.animalDao().insert(
            sampleAnimal(
                id = "weaner_to_heifer",
                name = "Kaveri",
                dobEpochDay = todayEpochDay - 395L,
                ageGroup = "WEANER",
                sex = "FEMALE"
            )
        )
        // 3. Weaner -> Young Bull (>= 395d)
        db.animalDao().insert(
            sampleAnimal(
                id = "weaner_to_yb",
                name = "Nandi",
                dobEpochDay = todayEpochDay - 395L,
                ageGroup = "WEANER",
                sex = "MALE"
            )
        )
        // 4. Young Bull -> Bull (>= 730d)
        db.animalDao().insert(
            sampleAnimal(
                id = "yb_to_bull",
                name = "Shiva",
                dobEpochDay = todayEpochDay - 730L,
                ageGroup = "YOUNG_BULL",
                sex = "MALE"
            )
        )
        // 5. Nulliparous Heifer >= 48m (1460d): stays HEIFER, fires Low Fertility advisory
        db.animalDao().insert(
            sampleAnimal(
                id = "old_heifer",
                name = "Radha",
                dobEpochDay = todayEpochDay - 1465L,
                ageGroup = "HEIFER",
                sex = "FEMALE",
                lactationNumber = 0
            )
        )
        // 6. Recently Calved Day 8 (> 7d): expires RECENTLY_CALVED, keeps MILKING
        db.animalDao().insert(
            sampleAnimal(
                id = "day8_cow",
                name = "Laxmi",
                dobEpochDay = todayEpochDay - 1500L,
                ageGroup = "ADULT",
                sex = "FEMALE",
                lactationNumber = 2,
                lastCalvingDateEpochDay = todayEpochDay - 8L
            )
        )
        db.productionStatusDao().insert(
            ProductionStatusEntity(
                productionId = "ps_milk",
                farmerId = farmerA,
                animalId = "day8_cow",
                dimension = "LACTATION",
                stage = "MILKING",
                isActive = true,
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        db.productionStatusDao().insert(
            ProductionStatusEntity(
                productionId = "ps_rc",
                farmerId = farmerA,
                animalId = "day8_cow",
                dimension = "POST_PARTUM",
                stage = "RECENTLY_CALVED",
                isActive = true,
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        // 7. Day-60 VWP expiry + Day-90 breeding pending
        db.animalDao().insert(
            sampleAnimal(
                id = "day95_cow",
                name = "Ganga",
                dobEpochDay = todayEpochDay - 1600L,
                ageGroup = "ADULT",
                sex = "FEMALE",
                lactationNumber = 1,
                lastCalvingDateEpochDay = todayEpochDay - 95L
            )
        )
        // 8. Purchased Day 5 (grace warning) & Day 8 (is_grandfathered = true)
        db.animalDao().insert(
            sampleAnimal(
                id = "purch_day5",
                name = "Sita",
                dobEpochDay = todayEpochDay - 1200L,
                ageGroup = "ADULT",
                sex = "FEMALE",
                lactationNumber = 1,
                acquisitionType = "PURCHASED",
                purchaseDateEpochDay = todayEpochDay - 5L,
                dateOfEntryEpochDay = todayEpochDay - 5L,
                isGrandfathered = false
            )
        )
        db.animalDao().insert(
            sampleAnimal(
                id = "purch_day8",
                name = "Geeta",
                dobEpochDay = todayEpochDay - 1200L,
                ageGroup = "ADULT",
                sex = "FEMALE",
                lactationNumber = 1,
                acquisitionType = "PURCHASED",
                purchaseDateEpochDay = todayEpochDay - 8L,
                dateOfEntryEpochDay = todayEpochDay - 8L,
                isGrandfathered = false
            )
        )
        // 9. Barren watchlist 365d & 730d
        db.animalDao().insert(
            sampleAnimal(
                id = "barren_365",
                name = "Meera",
                dobEpochDay = todayEpochDay - 2000L,
                ageGroup = "ADULT",
                sex = "FEMALE",
                lactationNumber = 1,
                lastCalvingDateEpochDay = todayEpochDay - 370L
            )
        )
        db.animalDao().insert(
            sampleAnimal(
                id = "barren_730",
                name = "Yamuna",
                dobEpochDay = todayEpochDay - 2400L,
                ageGroup = "ADULT",
                sex = "FEMALE",
                lactationNumber = 1,
                lastCalvingDateEpochDay = todayEpochDay - 735L
            )
        )

        val worker = TestListenableWorkerBuilder<DailyLifecycleAndIntegrityWorker>(context).build()
        assertEquals(ListenableWorker.Result.success(), worker.doWork())

        assertEquals("WEANER", db.animalDao().getById(farmerA, "calf_to_weaner")!!.ageGroup)
        assertEquals("HEIFER", db.animalDao().getById(farmerA, "weaner_to_heifer")!!.ageGroup)
        assertEquals("YOUNG_BULL", db.animalDao().getById(farmerA, "weaner_to_yb")!!.ageGroup)
        assertEquals("BULL", db.animalDao().getById(farmerA, "yb_to_bull")!!.ageGroup)
        assertEquals("HEIFER", db.animalDao().getById(farmerA, "old_heifer")!!.ageGroup) // Never promoted by age alone

        // Day 8 RECENTLY_CALVED expired, MILKING intact
        assertNull(db.productionStatusDao().getByAnimalDimension("day8_cow", "POST_PARTUM"))
        assertEquals("MILKING", db.productionStatusDao().getByAnimalDimension("day8_cow", "LACTATION")?.stage)

        // Day 60+ OPEN activated
        assertEquals("OPEN", db.productionStatusDao().getByAnimalDimension("day95_cow", "REPRODUCTION")?.stage)

        // Day 8 grandfathered ratchet
        assertFalse(db.animalDao().getById(farmerA, "purch_day5")!!.isGrandfathered)
        assertTrue(db.animalDao().getById(farmerA, "purch_day8")!!.isGrandfathered)

        val activities = db.farmActivityDao().getForFarmer(farmerA)
        assertTrue(activities.any { it.animalId == "old_heifer" && it.activityType == "LOW_FERTILITY_ADVISORY" })
        assertTrue(activities.any { it.animalId == "day95_cow" && it.activityType == "POST_CALVING_BREEDING_PENDING" })
        assertTrue(activities.any { it.animalId == "purch_day5" && it.activityType == "PURCHASE_GRACE_WARNING" })
        assertTrue(activities.any { it.animalId == "barren_365" && it.activityType == "BARREN_WATCHLIST_365D" })
        assertTrue(activities.any { it.animalId == "barren_730" && it.activityType == "BARREN_WATCHLIST_730D" })
    }

    @Test
    fun eight_category_integrity_scan_detects_anomalies_heals_counters_and_respects_grandfathered_and_updated_at() = runBlocking {
        // Grandfathered animal with orphan calving -> MUST be excluded from Scan 1
        db.animalDao().insert(
            sampleAnimal(
                id = "gf_cow",
                name = "GrandCow",
                dobEpochDay = todayEpochDay - 1500L,
                ageGroup = "ADULT",
                sex = "FEMALE",
                lactationNumber = 1,
                isGrandfathered = true
            )
        )
        db.calvingRecordDao().upsert(
            CalvingRecordEntity(
                calvingId = "calv_gf",
                farmerId = farmerA,
                animalId = "gf_cow",
                linkedAiId = null,
                calvingDateEpochDay = todayEpochDay - 100L,
                calvingType = "NORMAL",
                calfCountType = "SINGLE",
                calfBirthStatus = "LIVE",
                postCalvingHealth = "HEALTHY",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )

        // Non-grandfathered animal with:
        // - Scan 1 orphan calving & orphan auto-generated financial tx
        // - Scan 2 date conflict (PD before AI)
        // - Scan 3 status inconsistency (PREGNANT animal missing PREGNANT stage / having OPEN)
        // - Scan 4 pending AI > 85d without PD
        // - Scan 5 broken mother_id
        // - Scan 8 stale totalCalvings counter (0 instead of 1)
        val quickEntryOriginalUpdatedAt = nowMs - 500_000L
        db.animalDao().insert(
            sampleAnimal(
                id = "broken_cow",
                name = "BrokenCow",
                dobEpochDay = todayEpochDay - 1500L,
                ageGroup = "ADULT",
                sex = "FEMALE",
                lactationNumber = 1,
                motherId = null,
                conceptionDateEpochDay = todayEpochDay - 120L,
                totalCalvings = 0, // stale counter -> Scan 8 should repair to 1
                updatedAt = quickEntryOriginalUpdatedAt
            )
        )
        // Simulate corrupted/broken mother_id from unvalidated sync
        db.openHelper.writableDatabase.apply {
            execSQL("PRAGMA foreign_keys = OFF")
            execSQL("UPDATE animals SET mother_id = 'missing_dam_id' WHERE animal_id = 'broken_cow'")
            execSQL("PRAGMA foreign_keys = ON")
        }
        // Quick-entry incomplete animal (no DOB, no tag) -> Scan 6 must NOT mutate updated_at
        db.animalDao().insert(
            sampleAnimal(
                id = "quick_incomplete",
                name = "QuickCow",
                tag = null,
                dobEpochDay = null,
                ageGroup = "HEIFER",
                sex = "FEMALE",
                updatedAt = quickEntryOriginalUpdatedAt
            )
        )

        db.aiRecordDao().insert(
            AiRecordEntity(
                aiId = "ai_1",
                farmerId = farmerA,
                animalId = "broken_cow",
                heatId = null,
                aiDateEpochDay = todayEpochDay - 100L, // > 85d without valid PD -> Scan 4
                semenType = "CONVENTIONAL",
                bullType = "LOCAL_BULL",
                sireId = null,
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                serverNormalizedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        // Scan 2: PD date before AI date
        db.pregnancyTestDao().upsert(
            PregnancyTestEntity(
                testId = "pd_conflict",
                farmerId = farmerA,
                animalId = "broken_cow",
                linkedAiId = "ai_1",
                pdDateEpochDay = todayEpochDay - 110L,
                daysPostAi = -10,
                outcome = "NOT_PREGNANT",
                result = "NEGATIVE",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                serverNormalizedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        // Scan 1: Orphan calving on non-grandfathered cow
        db.calvingRecordDao().upsert(
            CalvingRecordEntity(
                calvingId = "calv_orphan",
                farmerId = farmerA,
                animalId = "broken_cow",
                linkedAiId = null,
                calvingDateEpochDay = todayEpochDay - 400L,
                calvingType = "NORMAL",
                calfCountType = "SINGLE",
                calfBirthStatus = "LIVE",
                postCalvingHealth = "HEALTHY",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        // Scan 1: Auto-generated financial tx missing linked_record_id
        db.financialTransactionDao().insert(
            FinancialTransactionEntity(
                transactionId = "tx_orphan",
                farmerId = farmerA,
                animalId = "broken_cow",
                transactionType = "EXPENSE",
                amountPaise = 50_000L,
                isAutoGenerated = true,
                transactionDateEpochDay = todayEpochDay - 10L,
                referenceJson = "{}",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        // Scan 3: OPEN stage while conceptionDateEpochDay != null
        db.productionStatusDao().insert(
            ProductionStatusEntity(
                productionId = "ps_bad_open",
                farmerId = farmerA,
                animalId = "broken_cow",
                dimension = "REPRODUCTION",
                stage = "OPEN",
                isActive = true,
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        // Scan 7: Expired trashed animal (> 30d)
        db.animalDao().insert(
            sampleAnimal(
                id = "expired_trash",
                name = "OldTrash",
                status = "TRASHED"
            )
        )
        db.deletionMetadataDao().insert(
            DeletionMetadataEntity(
                deletionId = "del_1",
                farmerId = farmerA,
                entityType = "ANIMAL",
                entityId = "expired_trash",
                parentEntityId = null,
                deletedAt = nowMs - TimeUnit.DAYS.toMillis(35),
                purgeAfter = nowMs - TimeUnit.DAYS.toMillis(5),
                cascadePayloadJson = "[]"
            )
        )

        val worker = TestListenableWorkerBuilder<DailyLifecycleAndIntegrityWorker>(context).build()
        assertEquals(ListenableWorker.Result.success(), worker.doWork())

        val logs = db.dataIntegrityLogDao().getAllForFarmer(farmerA)
        val categories = logs.map { it.checkCategory }.toSet()
        assertTrue(categories.contains("ORPHANED_RECORD"))
        assertTrue(categories.contains("DATE_CONFLICT"))
        assertTrue(categories.contains("STATUS_INCONSISTENCY"))
        assertTrue(categories.contains("MISSING_EXPECTED_RECORD"))
        assertTrue(categories.contains("BROKEN_LINEAGE_OR_DUPLICATE"))
        assertTrue(categories.contains("INCOMPLETE_QUICK_ENTRY"))
        assertTrue(categories.contains("SUMMARY_COUNTER_REPAIRED"))

        // Grandfathered cow MUST NOT appear in ORPHANED_RECORD
        assertFalse(logs.any { it.checkCategory == "ORPHANED_RECORD" && it.entityId == "calv_gf" })

        // Quick-entry incomplete animal updated_at MUST NOT be mutated
        assertEquals(quickEntryOriginalUpdatedAt, db.animalDao().getById(farmerA, "quick_incomplete")!!.updatedAt)

        // Expired trash purged
        assertNull(db.animalDao().getById(farmerA, "expired_trash"))

        // Scan 8 repaired totalCalvings on broken_cow
        assertEquals(1, db.animalDao().getById(farmerA, "broken_cow")!!.totalCalvings)
    }

    @Test
    fun cold_archive_moves_730d_records_exempting_animals_sires_and_financial_transactions_and_isolates_farmers() = runBlocking {
        // Farmer A: old (>730d) heat, AI, PD, financial tx, dam/sire animal, and expired dismissed alert (>365d)
        val dam = sampleAnimal(id = "dam_a", name = "DamA", dobEpochDay = todayEpochDay - 3000L, ageGroup = "ADULT", sex = "FEMALE")
        val child = sampleAnimal(id = "child_a", name = "ChildA", dobEpochDay = todayEpochDay - 800L, ageGroup = "ADULT", sex = "FEMALE", motherId = "dam_a")
        db.animalDao().insert(dam)
        db.animalDao().insert(child)

        db.heatRecordDao().insert(
            HeatRecordEntity(
                heatId = "heat_old",
                farmerId = farmerA,
                animalId = "dam_a",
                heatDateEpochDay = todayEpochDay - 750L,
                intensity = "STRONG",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        db.heatRecordDao().insert(
            HeatRecordEntity(
                heatId = "heat_recent",
                farmerId = farmerA,
                animalId = "dam_a",
                heatDateEpochDay = todayEpochDay - 10L,
                intensity = "MODERATE",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        db.aiRecordDao().insert(
            AiRecordEntity(
                aiId = "ai_old",
                farmerId = farmerA,
                animalId = "dam_a",
                heatId = "heat_old",
                aiDateEpochDay = todayEpochDay - 749L,
                semenType = "CONVENTIONAL",
                bullType = "REGISTERED_SEMEN",
                sireId = "sire_ref",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        db.pregnancyTestDao().upsert(
            PregnancyTestEntity(
                testId = "pd_old",
                farmerId = farmerA,
                animalId = "dam_a",
                linkedAiId = "ai_old",
                pdDateEpochDay = todayEpochDay - 731L,
                daysPostAi = 18,
                outcome = "PREGNANT",
                result = "POSITIVE",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        db.financialTransactionDao().insert(
            FinancialTransactionEntity(
                transactionId = "tx_old_exempt",
                farmerId = farmerA,
                animalId = "dam_a",
                transactionType = "EXPENSE",
                amountPaise = 40_000L,
                isAutoGenerated = true,
                transactionDateEpochDay = todayEpochDay - 800L,
                referenceJson = """{"linked_record_id":"ai_old"}""",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        db.dismissedAlertArchiveDao().insert(
            DismissedAlertArchiveEntity(
                archiveId = "arch_expired",
                farmerId = farmerA,
                alertId = "ALERT_1",
                animalId = "dam_a",
                dismissedAtEpochDay = todayEpochDay - 366L,
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )

        // Farmer B: separate tenant animal
        db.animalDao().insert(
            sampleAnimal(
                id = "animal_b",
                farmerId = farmerB,
                name = "FarmerBCow",
                dobEpochDay = todayEpochDay - 220L,
                ageGroup = "CALF",
                sex = "FEMALE"
            )
        )

        val worker = TestListenableWorkerBuilder<DailyLifecycleAndIntegrityWorker>(context).build()
        assertEquals(ListenableWorker.Result.success(), worker.doWork())

        // Old >730d operational rows archived from hot tables; recent kept
        assertNull(db.heatRecordDao().getById("heat_old"))
        assertNotNull(db.heatRecordDao().getById("heat_recent"))
        assertNull(db.aiRecordDao().getById("ai_old"))
        assertNull(db.pregnancyTestDao().getById("pd_old"))

        // Cold archive file created
        val archiveDir = File(context.filesDir, "cold_archive")
        assertTrue(archiveDir.exists() && archiveDir.listFiles()?.isNotEmpty() == true)

        // Exempted tables remain intact
        assertNotNull(db.animalDao().getById(farmerA, "dam_a"))
        assertNotNull(db.animalDao().getById(farmerA, "child_a"))
        assertNotNull(db.financialTransactionDao().getById("tx_old_exempt"))

        // Expired dismissed alert (>365d) purged
        assertTrue(db.dismissedAlertArchiveDao().getAllForFarmer(farmerA).isEmpty())

        // Farmer B isolated and processed under farmer_b
        assertEquals("WEANER", db.animalDao().getById(farmerB, "animal_b")!!.ageGroup)
        assertTrue(db.dataIntegrityLogDao().getAllForFarmer(farmerA).none { it.entityId == "animal_b" })
    }

    private fun sampleAnimal(
        id: String,
        farmerId: String = farmerA,
        name: String,
        tag: String? = null,
        dobEpochDay: Long? = todayEpochDay - 1000L,
        ageGroup: String = "ADULT",
        sex: String = "FEMALE",
        lactationNumber: Int = 0,
        motherId: String? = null,
        acquisitionType: String = "BORN",
        purchaseDateEpochDay: Long? = null,
        dateOfEntryEpochDay: Long? = null,
        isGrandfathered: Boolean = false,
        lastCalvingDateEpochDay: Long? = null,
        conceptionDateEpochDay: Long? = null,
        totalCalvings: Int = 0,
        status: String = "ACTIVE",
        updatedAt: Long = nowMs
    ) = AnimalEntity(
        animalId = id,
        farmerId = farmerId,
        tagNumber = tag,
        previousTagsJson = "[]",
        previousTagsSearch = "",
        phoneticTokens = name.lowercase(),
        name = name,
        species = "COW",
        breed = "Gir",
        sex = sex,
        ageEstimatorMode = if (dobEpochDay != null) "ACTUAL" else "AGE_GROUP",
        dobEpochDay = dobEpochDay,
        ageGroup = ageGroup,
        lactationNumber = lactationNumber,
        motherId = motherId,
        fatherId = null,
        shedId = null,
        reproStatus = "OPEN",
        isQuarantined = false,
        withdrawalEndEpochDay = null,
        acquisitionType = acquisitionType,
        purchaseDateEpochDay = purchaseDateEpochDay,
        isGrandfathered = isGrandfathered,
        photoPath = null,
        status = status,
        createdAt = nowMs,
        updatedAt = updatedAt,
        dateOfEntryEpochDay = dateOfEntryEpochDay,
        totalCalvings = totalCalvings,
        lastCalvingDateEpochDay = lastCalvingDateEpochDay,
        conceptionDateEpochDay = conceptionDateEpochDay
    )
}
