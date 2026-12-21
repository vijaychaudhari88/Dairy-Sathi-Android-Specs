package com.vghost.dairysathiapp.data

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.DatabaseMigrationGuard
import com.vghost.dairysathiapp.data.local.MIGRATION_3_4
import com.vghost.dairysathiapp.data.local.MIGRATION_4_5
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.HeatRecordEntity
import com.vghost.dairysathiapp.data.local.entity.ProductionStatusEntity
import com.vghost.dairysathiapp.data.repository.BreedingRepositoryImpl
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.AiId
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BullType
import com.vghost.dairysathiapp.domain.model.CalfBirthStatus
import com.vghost.dairysathiapp.domain.model.CalfCountType
import com.vghost.dairysathiapp.domain.model.CalvingType
import com.vghost.dairysathiapp.domain.model.ExitReason
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.HeatEntryMethod
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.HistoryId
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.PdResult
import com.vghost.dairysathiapp.domain.model.PdTestOutcome
import com.vghost.dairysathiapp.domain.model.PostCalvingHealth
import com.vghost.dairysathiapp.domain.model.ProductionDimension
import com.vghost.dairysathiapp.domain.model.ProductionStage
import com.vghost.dairysathiapp.domain.model.RecordAiRequest
import com.vghost.dairysathiapp.domain.model.RecordCalvingRequest
import com.vghost.dairysathiapp.domain.model.RecordHeatRequest
import com.vghost.dairysathiapp.domain.model.RecordPdRequest
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.SemenType
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.security.MessageDigest
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BreedingDatabaseAndRepositoryTest {

    private lateinit var context: Context
    private lateinit var dbFile: File
    private lateinit var db: DairySathiDatabase
    private lateinit var repo: BreedingRepositoryImpl

    private val farmerA = FarmerId("farmer_a")
    private val farmerB = FarmerId("farmer_b")
    private val nowMs = 1_750_000_000_000L
    private val todayEpochDay = 20_300L

    @Before
    fun setUp() = runTest {
        context = ApplicationProvider.getApplicationContext()
        dbFile = File(context.cacheDir, "test_breeding_${UUID.randomUUID()}.db")
        db = DairySathiDatabase.buildForTest(context, dbFile)
        repo = BreedingRepositoryImpl(db)

        db.farmerDao().upsert(
            FarmerEntity(
                farmerId = farmerA.value,
                ownerName = "Rameshbhai",
                farmName = "Patel Dairy",
                village = "Anand",
                coopName = "Amul",
                createdAt = nowMs,
                updatedAt = nowMs
            )
        )
        db.farmerDao().upsert(
            FarmerEntity(
                farmerId = farmerB.value,
                ownerName = "Sureshbhai",
                farmName = "Gokul Farm",
                village = "Mehsana",
                coopName = "Dudhsagar",
                createdAt = nowMs,
                updatedAt = nowMs
            )
        )
    }

    @After
    fun tearDown() {
        db.close()
        dbFile.delete()
        File("${dbFile.path}-wal").delete()
        File("${dbFile.path}-shm").delete()
    }

    // ---------- 1. Pre-Open PRE_ACTION Backup & MIGRATION_3_4 ----------

    @Test
    fun `pre-open backup guard checkpoints WAL copies v3 db and verifies SHA-256 before MIGRATION_3_4`() {
        val targetDb = context.getDatabasePath(DairySathiDatabase.DB_NAME)
        targetDb.parentFile?.mkdirs()
        if (targetDb.exists()) targetDb.delete()
        File("${targetDb.path}-wal").delete()
        File("${targetDb.path}-shm").delete()

        // Create a v3 SQLite DB with WAL enabled and existing v3 rows
        val v3Db = SQLiteDatabase.openOrCreateDatabase(targetDb, null)
        v3Db.enableWriteAheadLogging()
        v3Db.version = 3
        createMinimalV3Schema(v3Db)
        val purchaseDay = 19_000L
        v3Db.execSQL(
            "INSERT INTO farmers VALUES ('f_mig','Owner','Farm','Village','Amul',$nowMs,$nowMs)"
        )
        v3Db.execSQL(
            """
            INSERT INTO animals (
                animal_id, farmer_id, tag_number, previous_tags_json, previous_tags_search,
                phonetic_tokens, name, species, breed, sex, age_estimator_mode, dob_epoch_day,
                age_group, lactation_number, mother_id, father_id, shed_id, repro_status,
                is_quarantined, withdrawal_end_epoch_day, acquisition_type, purchase_date_epoch_day,
                is_grandfathered, photo_path, status, created_at, updated_at
            ) VALUES (
                'a_mig','f_mig','TAG-01','[]','','gouri','Gouri','COW','GIR','FEMALE',
                'EXACT_DOB',18000,'ADULT',NULL,NULL,NULL,NULL,'OPEN',0,NULL,
                'PURCHASED',$purchaseDay,0,NULL,'ACTIVE',$nowMs,$nowMs
            )
            """.trimIndent()
        )
        v3Db.close()

        val backupFile = DatabaseMigrationGuard.ensurePreMigrationBackup(context)
        assertTrue("Backup file should exist", backupFile.exists())
        assertTrue(backupFile.name.startsWith("pre_migration_v3_v4_"))
        assertEquals(sha256Hex(targetDb), sha256Hex(backupFile))

        // Open with central ALL_MIGRATIONS (DairySathiDatabase is now v6)
        val migratedDb = Room.databaseBuilder(context, DairySathiDatabase::class.java, DairySathiDatabase.DB_NAME)
            .addMigrations(*DairySathiDatabase.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()
        try {
            val writable = migratedDb.openHelper.writableDatabase
            writable.query("SELECT lactation_number, date_of_entry_epoch_day FROM animals WHERE animal_id = 'a_mig'").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals(0, c.getInt(0))
                assertEquals(purchaseDay, c.getLong(1))
            }
            // Verify all 10 v4 tables exist
            val expectedTables = listOf(
                "production_status", "heat_records", "ai_records", "pregnancy_tests",
                "calving_records", "calf_details", "data_integrity_log",
                "dismissed_alerts_archive", "financial_transactions", "edit_history"
            )
            expectedTables.forEach { table ->
                writable.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                    assertTrue("Missing table $table", c.moveToFirst())
                }
            }
        } finally {
            migratedDb.close()
            backupFile.delete()
            targetDb.delete()
            File("${targetDb.path}-wal").delete()
            File("${targetDb.path}-shm").delete()
        }
    }

    @Test
    fun `partial unique indexes block duplicate active dimension and same-day heat or ai while allowing soft-deleted`() = runTest {
        val cow = insertAnimal("cow_idx", farmerA.value, "Ganga", Species.COW, Sex.FEMALE, AgeGroup.ADULT)

        // 1. production_status active dimension partial unique index
        db.productionStatusDao().upsert(
            ProductionStatusEntity(
                productionId = "ps_1",
                farmerId = farmerA.value,
                animalId = cow.animalId,
                dimension = ProductionDimension.LACTATION.name,
                stage = ProductionStage.MILKING.name,
                isActive = true,
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        try {
            db.productionStatusDao().insert(
                ProductionStatusEntity(
                    productionId = "ps_2",
                    farmerId = farmerA.value,
                    animalId = cow.animalId,
                    dimension = ProductionDimension.LACTATION.name,
                    stage = ProductionStage.DRY.name,
                    isActive = true,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )
            fail("Expected SQLiteConstraintException for simultaneous MILKING + DRY")
        } catch (_: SQLiteConstraintException) {
            // expected
        }

        // 2. heat_records same-day unique index (soft-deleted allowed)
        db.heatRecordDao().upsert(
            HeatRecordEntity(
                heatId = "h_1",
                farmerId = farmerA.value,
                animalId = cow.animalId,
                heatDateEpochDay = todayEpochDay,
                intensity = HeatIntensity.STRONG.name,
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        try {
            db.heatRecordDao().insert(
                HeatRecordEntity(
                    heatId = "h_2",
                    farmerId = farmerA.value,
                    animalId = cow.animalId,
                    heatDateEpochDay = todayEpochDay,
                    intensity = HeatIntensity.MODERATE.name,
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )
            fail("Expected SQLiteConstraintException for duplicate same-day heat")
        } catch (_: SQLiteConstraintException) {
            // expected
        }
        // Soft-deleted row on same day is allowed
        db.heatRecordDao().upsert(
            HeatRecordEntity(
                heatId = "h_3_del",
                farmerId = farmerA.value,
                animalId = cow.animalId,
                heatDateEpochDay = todayEpochDay,
                intensity = HeatIntensity.WEAK.name,
                isDeleted = true,
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )

        // 3. ai_records same-day unique index
        db.aiRecordDao().upsert(
            AiRecordEntity(
                aiId = "ai_1",
                farmerId = farmerA.value,
                animalId = cow.animalId,
                heatId = "h_1",
                aiDateEpochDay = todayEpochDay,
                semenType = SemenType.CONVENTIONAL.name,
                bullType = BullType.REGISTERED_SEMEN.name,
                sireId = "BULL-99",
                createdAt = nowMs,
                updatedAt = nowMs,
                userRecordedAt = nowMs,
                deviceLastModified = nowMs
            )
        )
        try {
            db.aiRecordDao().insert(
                AiRecordEntity(
                    aiId = "ai_2",
                    farmerId = farmerA.value,
                    animalId = cow.animalId,
                    heatId = "h_1",
                    aiDateEpochDay = todayEpochDay,
                    semenType = SemenType.SEX_SORTED.name,
                    bullType = BullType.REGISTERED_SEMEN.name,
                    sireId = "BULL-100",
                    createdAt = nowMs,
                    updatedAt = nowMs,
                    userRecordedAt = nowMs,
                    deviceLastModified = nowMs
                )
            )
            fail("Expected SQLiteConstraintException for duplicate same-day AI")
        } catch (_: SQLiteConstraintException) {
            // expected
        }
    }

    // ---------- 2. Heat Recording ----------

    @Test
    fun `recordHeat escalates Standing Heat plus Mucus to STRONG auto-fails 18d pending AI and logs farm_activities`() = runTest {
        val cow = insertAnimal("cow_heat", farmerA.value, "Radha", Species.COW, Sex.FEMALE, AgeGroup.ADULT)
        val oldAiId = repo.recordAi(
            RecordAiRequest(
                animalId = AnimalId(cow.animalId),
                heatId = null,
                aiDateEpochDay = todayEpochDay - 20L,
                semenType = SemenType.CONVENTIONAL,
                bullType = BullType.REGISTERED_SEMEN,
                sireId = "SIRE-1",
                aiTimestampMs = (todayEpochDay - 20L) * 86_400_000L + 10 * 3_600_000L,
                farmerId = farmerA
            )
        ).getOrThrow()

        val heatId = repo.recordHeat(
            RecordHeatRequest(
                animalId = AnimalId(cow.animalId),
                heatDateEpochDay = todayEpochDay,
                intensity = HeatIntensity.WEAK,
                symptoms = setOf("Standing Heat", "Mucus Discharge"),
                entryMethod = HeatEntryMethod.MANUAL,
                heatTimestampMs = todayEpochDay * 86_400_000L + 8 * 3_600_000L,
                farmerId = farmerA
            )
        ).getOrThrow()

        val savedHeat = db.heatRecordDao().getById(heatId.value)!!
        assertEquals(HeatIntensity.STRONG.name, savedHeat.intensity)
        assertEquals(farmerA.value, savedHeat.farmerId)

        // Prior 20d Pending AI should be auto-failed (NEGATIVE) and animal failure count incremented
        val updatedCow = db.animalDao().getById(farmerA.value, cow.animalId)!!
        assertEquals(AnimalStatus.ACTIVE.name, updatedCow.status)
        assertEquals(ReproStatus.IN_HEAT.name, updatedCow.reproStatus)
        assertEquals(todayEpochDay, updatedCow.lastHeatDateEpochDay)
        assertEquals(1, updatedCow.consecutiveAiFailures)

        val autoFailPd = db.pregnancyTestDao().getForAnimal(cow.animalId).firstOrNull { it.linkedAiId == oldAiId.value }
        assertNotNull("Expected auto-fail PD record for 20d pending AI", autoFailPd)
        assertEquals(PdResult.NEGATIVE.name, autoFailPd!!.result)

        val activities = db.farmActivityDao().observeRecent(farmerA.value, 10).first()
        assertTrue(activities.any { it.animalId == cow.animalId && it.activityType == "HEAT_RECORDED" })
    }

    // ---------- 3. AI Recording, Inbreeding Guard, Proxy Heat & Financials ----------

    @Test
    fun `recordAi blocks inbreeding creates clamped 48h backward proxy heat records expense and sets repeat breeder flag`() = runTest {
        insertAnimal("BULL-FATHER-1", farmerA.value, "FatherBull", Species.COW, Sex.MALE, AgeGroup.ADULT)
        val cow = insertAnimal(
            "cow_ai", farmerA.value, "Kamdhenu", Species.COW, Sex.FEMALE, AgeGroup.ADULT,
            fatherId = "BULL-FATHER-1"
        )

        // 1. Inbreeding hard block
        val inbredResult = repo.recordAi(
            RecordAiRequest(
                animalId = AnimalId(cow.animalId),
                heatId = null,
                aiDateEpochDay = todayEpochDay,
                semenType = SemenType.CONVENTIONAL,
                sireId = "BULL-FATHER-1",
                farmerId = farmerA
            )
        )
        assertTrue("Selected_Sire_ID == Animal.Sire_ID must fail", inbredResult.isFailure)

        // 2. AI at 12:00 PM on D -> proxy heat at D 00:00 -> clamped backward to D-1 19:00
        val aiMorningMs = todayEpochDay * 86_400_000L + 12 * 3_600_000L
        val aiId = repo.recordAi(
            RecordAiRequest(
                animalId = AnimalId(cow.animalId),
                heatId = null,
                aiDateEpochDay = todayEpochDay,
                semenType = SemenType.SEX_SORTED,
                bullType = BullType.REGISTERED_SEMEN,
                sireId = "BULL-SAFE-2",
                costPaise = Paise(45_000L),
                aiTimestampMs = aiMorningMs,
                farmerId = farmerA
            )
        ).getOrThrow()

        val savedAi = db.aiRecordDao().getById(aiId.value)!!
        assertNotNull("Expected backward proxy heat linked", savedAi.heatId)
        val proxyHeat = db.heatRecordDao().getById(savedAi.heatId!!)!!
        assertEquals(HeatEntryMethod.AUTO_FROM_AI.name, proxyHeat.entryMethod)
        assertEquals(todayEpochDay - 1L, proxyHeat.heatDateEpochDay)

        val expenses = db.financialTransactionDao().getAutoGeneratedForFarmer(farmerA.value)
        assertEquals(1, expenses.size)
        assertEquals(45_000L, expenses.first().amountPaise)
        assertEquals("EXPENSE", expenses.first().transactionType)

        // 3. Repeat breeder flag at consecutiveAiFailures >= 3 via 3 negative PDs
        val ai2 = repo.recordAi(
            RecordAiRequest(AnimalId(cow.animalId), null, todayEpochDay + 22, SemenType.CONVENTIONAL, sireId = "BULL-2", autoFailConfirmed = true, farmerId = farmerA)
        ).getOrThrow()
        repo.recordPd(RecordPdRequest(AnimalId(cow.animalId), ai2, todayEpochDay + 52, 30, PdTestOutcome.NOT_PREGNANT, PdResult.NEGATIVE, farmerId = farmerA)).getOrThrow()
        val ai3 = repo.recordAi(
            RecordAiRequest(AnimalId(cow.animalId), null, todayEpochDay + 60, SemenType.CONVENTIONAL, sireId = "BULL-3", farmerId = farmerA)
        ).getOrThrow()
        repo.recordPd(RecordPdRequest(AnimalId(cow.animalId), ai3, todayEpochDay + 90, 30, PdTestOutcome.NOT_PREGNANT, PdResult.NEGATIVE, farmerId = farmerA)).getOrThrow()
        val ai4 = repo.recordAi(
            RecordAiRequest(AnimalId(cow.animalId), null, todayEpochDay + 100, SemenType.CONVENTIONAL, sireId = "BULL-4", farmerId = farmerA)
        ).getOrThrow()
        repo.recordPd(RecordPdRequest(AnimalId(cow.animalId), ai4, todayEpochDay + 130, 30, PdTestOutcome.NOT_PREGNANT, PdResult.NEGATIVE, farmerId = farmerA)).getOrThrow()

        val repeatCow = db.animalDao().getById(farmerA.value, cow.animalId)!!
        assertTrue(repeatCow.consecutiveAiFailures >= 3)
        assertTrue(repeatCow.repeatBreederFlag)
    }

    // ---------- 4. PD Recording ----------

    @Test
    fun `recordPd blocks under 21d locks ECD and dry date on PREGNANT and handles NEGATIVE and INCONCLUSIVE`() = runTest {
        val buffalo = insertAnimal("buf_pd", farmerA.value, "Mehsani", Species.BUFFALO, Sex.FEMALE, AgeGroup.ADULT)
        val aiDay = todayEpochDay - 70L
        val aiId = repo.recordAi(
            RecordAiRequest(AnimalId(buffalo.animalId), null, aiDay, SemenType.CONVENTIONAL, sireId = "BUF-SIRE-1", farmerId = farmerA)
        ).getOrThrow()

        // <21d hard block
        val earlyPd = repo.recordPd(
            RecordPdRequest(AnimalId(buffalo.animalId), aiId, aiDay + 15, 15, PdTestOutcome.PREGNANT, PdResult.POSITIVE, farmerId = farmerA)
        )
        assertTrue("PD < 21d must hard block", earlyPd.isFailure)

        // INCONCLUSIVE keeps BRED_AI / PENDING
        repo.recordPd(
            RecordPdRequest(AnimalId(buffalo.animalId), aiId, aiDay + 30, 30, PdTestOutcome.INCONCLUSIVE, PdResult.INCONCLUSIVE, farmerId = farmerA)
        ).getOrThrow()
        assertEquals(ReproStatus.BRED_AI.name, db.animalDao().getById(farmerA.value, buffalo.animalId)!!.reproStatus)

        // PREGNANT locks ECD (+310d Buffalo) and Dry date (ECD - 90d) + inserts Expense
        repo.recordPd(
            RecordPdRequest(
                AnimalId(buffalo.animalId), aiId, aiDay + 65, 65,
                PdTestOutcome.PREGNANT, PdResult.POSITIVE, costPaise = Paise(30_000L), farmerId = farmerA
            )
        ).getOrThrow()

        val updated = db.animalDao().getById(farmerA.value, buffalo.animalId)!!
        val expectedCalving = aiDay + 310L
        assertEquals(ReproStatus.PREGNANT.name, updated.reproStatus)
        assertEquals(aiDay, updated.conceptionDateEpochDay)
        assertEquals(expectedCalving, updated.expectedCalvingDateEpochDay)
        assertEquals(expectedCalving - 90L, updated.dryDateEpochDay)
        assertEquals(ProductionStage.PREGNANT.name, db.productionStatusDao().getByAnimalDimension(buffalo.animalId, ProductionDimension.REPRODUCTION.name)?.stage)
        assertEquals(1, db.financialTransactionDao().getAutoGeneratedForFarmer(farmerA.value).size)
    }

    // ---------- 5. Calving, Twins, Stillbirth+Prolapse & Orphan Lock ----------

    @Test
    fun `recordCalving enforces 240d guard promotes HEIFER creates twins with distinct tags and locks calving deletion`() = runTest {
        val heifer = insertAnimal(
            "heifer_1", farmerA.value, "Lakshmi", Species.COW, Sex.FEMALE, AgeGroup.HEIFER,
            breed = "GIR", lactationNumber = 0
        )
        val calvingDay = todayEpochDay

        // Category D backfill + Twin calving
        val calvingId = repo.recordCalving(
            RecordCalvingRequest(
                animalId = AnimalId(heifer.animalId),
                linkedAiId = null,
                calvingDateEpochDay = calvingDay,
                calvingType = CalvingType.NORMAL,
                calfCountType = CalfCountType.TWIN,
                calfBirthStatus = CalfBirthStatus.ALIVE_HEALTHY,
                postCalvingHealth = PostCalvingHealth.GOOD,
                calf1Name = null,
                calf2Name = null,
                calf1Sex = Sex.FEMALE,
                calf1Tag = "CALF-101",
                calf1BirthStatus = CalfBirthStatus.ALIVE_HEALTHY,
                calf2Sex = Sex.MALE,
                calf2Tag = "CALF-102",
                calf2BirthStatus = CalfBirthStatus.STILLBORN,
                costPaise = Paise(120_000L),
                placeholderBackfillIfMissingAi = true,
                todayEpochDay = todayEpochDay,
                farmerId = farmerA
            )
        ).getOrThrow()

        val mother = db.animalDao().getById(farmerA.value, heifer.animalId)!!
        assertEquals(AgeGroup.ADULT.name, mother.ageGroup)
        assertEquals(1, mother.lactationNumber)
        assertEquals(1, mother.totalCalvings)
        assertEquals(calvingDay, mother.lastCalvingDateEpochDay)
        assertEquals(ReproStatus.MILKING.name, mother.reproStatus)

        // Check production_status: MILKING + OPEN + RECENTLY_CALVED
        assertEquals(ProductionStage.MILKING.name, db.productionStatusDao().getByAnimalDimension(mother.animalId, ProductionDimension.LACTATION.name)?.stage)
        assertEquals(ProductionStage.OPEN.name, db.productionStatusDao().getByAnimalDimension(mother.animalId, ProductionDimension.REPRODUCTION.name)?.stage)
        assertEquals(ProductionStage.RECENTLY_CALVED.name, db.productionStatusDao().getByAnimalDimension(mother.animalId, ProductionDimension.POST_PARTUM.name)?.stage)

        // Check twins in calf_details and animals
        val calves = db.calfDetailDao().getByCalving(calvingId.value)
        assertEquals(2, calves.size)
        val c1 = db.animalDao().getById(farmerA.value, calves[0].calfAnimalId!!)!!
        val c2 = db.animalDao().getById(farmerA.value, calves[1].calfAnimalId!!)!!
        assertNotEquals(c1.tagNumber, c2.tagNumber)
        assertEquals("Lakshmi-C1", c1.name)
        assertEquals(AnimalStatus.ACTIVE.name, c1.status)
        assertEquals(AnimalStatus.ARCHIVED.name, c2.status)
        assertEquals("DECEASED", c2.exitReason)
        assertEquals(mother.animalId, c1.motherId)
        assertEquals(mother.breed, c1.breed)

        // Hard-block deletion while calf_animal_id exists
        assertTrue(repo.deleteCalvingRecord(farmerA, calvingId).isFailure)
        // Cross-tenant deleteCalvingRecord must also fail cleanly
        assertTrue(repo.deleteCalvingRecord(farmerB, calvingId).isFailure)
        assertNotNull(db.calvingRecordDao().getById(calvingId.value))

        // 240d inter-calving guard
        val tooSoon = repo.recordCalving(
            RecordCalvingRequest(
                animalId = AnimalId(heifer.animalId),
                linkedAiId = null,
                calvingDateEpochDay = calvingDay + 200L,
                calvingType = CalvingType.NORMAL,
                calfCountType = CalfCountType.SINGLE,
                calfBirthStatus = CalfBirthStatus.ALIVE_HEALTHY,
                postCalvingHealth = PostCalvingHealth.GOOD,
                todayEpochDay = calvingDay + 200L,
                farmerId = farmerA
            )
        )
        assertTrue("Inter-calving < 240d must fail", tooSoon.isFailure)
    }

    // ---------- 6. Pregnancy Loss, Barren, Exit & Restore ----------

    @Test
    fun `pregnancy loss barren exit and restore reconcile stages lockout and sale income`() = runTest {
        val cow = insertAnimal("cow_loss", farmerA.value, "Sita", Species.COW, Sex.FEMALE, AgeGroup.ADULT)
        val aiId = repo.recordAi(
            RecordAiRequest(AnimalId(cow.animalId), null, todayEpochDay - 90, SemenType.CONVENTIONAL, sireId = "S-1", farmerId = farmerA)
        ).getOrThrow()
        repo.recordPd(
            RecordPdRequest(AnimalId(cow.animalId), aiId, todayEpochDay - 20, 70, PdTestOutcome.PREGNANT, PdResult.POSITIVE, farmerId = farmerA)
        ).getOrThrow()

        repo.recordPregnancyLoss(farmerA, AnimalId(cow.animalId), todayEpochDay, "MID_GESTATION", todayEpochDay).getOrThrow()
        val afterLoss = db.animalDao().getById(farmerA.value, cow.animalId)!!
        assertEquals(ReproStatus.OPEN.name, afterLoss.reproStatus)
        assertEquals(todayEpochDay + 45L, afterLoss.earliestRebreedDateEpochDay)
        assertEquals(1, afterLoss.lifetimePregnancyLossCount)

        // Mark as Barren requires non-blank reason
        assertTrue(repo.markAsBarren(farmerA, AnimalId(cow.animalId), "  ", todayEpochDay).isFailure)
        repo.markAsBarren(farmerA, AnimalId(cow.animalId), "VET_DIAGNOSIS", todayEpochDay).getOrThrow()
        assertEquals(ReproStatus.BARREN.name, db.animalDao().getById(farmerA.value, cow.animalId)!!.reproStatus)

        // SOLD creates Income, restore deletes it when keepSaleIncome = false
        repo.exitAnimal(farmerA, AnimalId(cow.animalId), ExitReason.SOLD.name, todayEpochDay, Paise(4_500_000L)).getOrThrow()
        assertEquals(AnimalStatus.ARCHIVED.name, db.animalDao().getById(farmerA.value, cow.animalId)!!.status)
        assertEquals(1, db.financialTransactionDao().getAutoGeneratedForFarmer(farmerA.value).size)

        repo.restoreExitedAnimal(farmerA, AnimalId(cow.animalId), todayEpochDay + 1, keepSaleIncome = false).getOrThrow()
        assertEquals(AnimalStatus.ACTIVE.name, db.animalDao().getById(farmerA.value, cow.animalId)!!.status)
        assertTrue(db.financialTransactionDao().getAutoGeneratedForFarmer(farmerA.value).isEmpty())

        // DECEASED enforces post-exit lockout
        repo.exitAnimal(farmerA, AnimalId(cow.animalId), ExitReason.DECEASED.name, todayEpochDay + 2).getOrThrow()
        assertTrue(
            repo.recordHeat(RecordHeatRequest(AnimalId(cow.animalId), todayEpochDay + 3, HeatIntensity.STRONG, farmerId = farmerA)).isFailure
        )
    }

    // ---------- 7. Category F Cascade, 24h Undo & Tenant Isolation / EXPLAIN QUERY PLAN ----------

    @Test
    fun `category F update cascades to financial_transactions and 24h undo restores prior AI state`() = runTest {
        val cow = insertAnimal("cow_catf", farmerA.value, "Nandi", Species.COW, Sex.FEMALE, AgeGroup.ADULT)
        val aiId = repo.recordAi(
            RecordAiRequest(AnimalId(cow.animalId), null, todayEpochDay - 5, SemenType.CONVENTIONAL, sireId = "S-1", costPaise = Paise(25_000L), farmerId = farmerA)
        ).getOrThrow()

        repo.updateAiRecord(aiId, todayEpochDay - 4, Paise(35_000L), todayEpochDay).getOrThrow()
        val updatedTx = db.financialTransactionDao().getAutoGeneratedForFarmer(farmerA.value).first()
        assertEquals(35_000L, updatedTx.amountPaise)
        assertEquals(todayEpochDay - 4, updatedTx.transactionDateEpochDay)

        val history = db.editHistoryDao().getForEntity(aiId.value).first()
        repo.undoRecentEdit(HistoryId(history.historyId)).getOrThrow()
        assertEquals(todayEpochDay - 5, db.aiRecordDao().getById(aiId.value)!!.aiDateEpochDay)
        assertEquals(25_000L, db.financialTransactionDao().getAutoGeneratedForFarmer(farmerA.value).first().amountPaise)
    }

    @Test
    fun `farmer_id isolation and EXPLAIN QUERY PLAN uses index`() = runTest {
        insertAnimal("cow_a", farmerA.value, "A1", Species.COW, Sex.FEMALE, AgeGroup.ADULT)
        insertAnimal("cow_b", farmerB.value, "B1", Species.COW, Sex.FEMALE, AgeGroup.ADULT)

        val hubA = repo.observeTab3Hub(farmerA, todayEpochDay).first()
        val hubB = repo.observeTab3Hub(farmerB, todayEpochDay).first()
        assertEquals(1, hubA.overdueBreedCount)
        assertEquals(1, hubB.overdueBreedCount)

        val writable = db.openHelper.writableDatabase
        writable.query("EXPLAIN QUERY PLAN SELECT * FROM ai_records WHERE animal_id = 'cow_a' AND is_deleted = 0").use { c ->
            val details = buildList { while (c.moveToNext()) add(c.getString(3)) }
            assertTrue("Expected USING INDEX in query plan: $details", details.any { it.contains("USING INDEX", ignoreCase = true) })
        }
    }

    // ---------- Helpers ----------

    private suspend fun insertAnimal(
        id: String,
        farmerId: String,
        name: String,
        species: Species,
        sex: Sex,
        ageGroup: AgeGroup,
        breed: String = "GIR",
        fatherId: String? = null,
        lactationNumber: Int = 1
    ): AnimalEntity {
        val entity = AnimalEntity(
            animalId = id,
            farmerId = farmerId,
            tagNumber = "TAG-$id",
            name = name,
            species = species.name,
            breed = breed,
            sex = sex.name,
            ageEstimatorMode = AgeEstimatorMode.ACTUAL.name,
            dobEpochDay = todayEpochDay - 900L,
            ageGroup = ageGroup.name,
            lactationNumber = lactationNumber,
            motherId = null,
            fatherId = fatherId,
            shedId = null,
            reproStatus = ReproStatus.OPEN.name,
            withdrawalEndEpochDay = null,
            acquisitionType = AcquisitionType.BORN.name,
            purchaseDateEpochDay = null,
            photoPath = null,
            status = AnimalStatus.ACTIVE.name,
            createdAt = nowMs,
            updatedAt = nowMs
        )
        db.animalDao().insert(entity)
        return entity
    }

    private fun createMinimalV3Schema(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `farmers` (`farmer_id` TEXT NOT NULL, `owner_name` TEXT NOT NULL, `farm_name` TEXT, `village` TEXT, `coop_name` TEXT, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, PRIMARY KEY(`farmer_id`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `user_preferences` (`pref_id` INTEGER NOT NULL, `active_farmer_id` TEXT NOT NULL, `locale_code` TEXT NOT NULL, `theme_mode` TEXT NOT NULL, `form_mode` TEXT NOT NULL, `fab_size` TEXT NOT NULL, `pinned_quick_actions_json` TEXT NOT NULL, `alert_lead_days_json` TEXT NOT NULL, `pin_hash` TEXT, `pin_salt` TEXT, `biometric_enabled` INTEGER NOT NULL, `auto_lock_minutes` INTEGER NOT NULL, `last_backgrounded_epoch_ms` INTEGER, `is_locked` INTEGER NOT NULL, `failed_pin_attempts` INTEGER NOT NULL, `lockout_until_epoch_ms` INTEGER, `backup_retention_count` INTEGER NOT NULL, `drive_backup_enabled` INTEGER NOT NULL, `onboarding_completed` INTEGER NOT NULL, PRIMARY KEY(`pref_id`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `sheds` (`shed_id` TEXT NOT NULL, `farmer_id` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT, `sort_order` INTEGER NOT NULL, `is_deleted` INTEGER NOT NULL, PRIMARY KEY(`shed_id`), FOREIGN KEY(`farmer_id`) REFERENCES `farmers`(`farmer_id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_sheds_farmer_id` ON `sheds` (`farmer_id`)")
        db.execSQL("CREATE TABLE IF NOT EXISTS `animals` (`animal_id` TEXT NOT NULL, `farmer_id` TEXT NOT NULL, `tag_number` TEXT, `previous_tags_json` TEXT NOT NULL, `previous_tags_search` TEXT NOT NULL, `phonetic_tokens` TEXT NOT NULL, `name` TEXT NOT NULL, `species` TEXT NOT NULL, `breed` TEXT NOT NULL, `sex` TEXT NOT NULL, `age_estimator_mode` TEXT NOT NULL, `dob_epoch_day` INTEGER, `age_group` TEXT, `lactation_number` INTEGER, `mother_id` TEXT, `father_id` TEXT, `shed_id` TEXT, `repro_status` TEXT, `is_quarantined` INTEGER NOT NULL, `withdrawal_end_epoch_day` INTEGER, `acquisition_type` TEXT NOT NULL, `purchase_date_epoch_day` INTEGER, `is_grandfathered` INTEGER NOT NULL, `photo_path` TEXT, `status` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `updated_at` INTEGER NOT NULL, PRIMARY KEY(`animal_id`), FOREIGN KEY(`farmer_id`) REFERENCES `farmers`(`farmer_id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`mother_id`) REFERENCES `animals`(`animal_id`) ON UPDATE NO ACTION ON DELETE SET NULL , FOREIGN KEY(`father_id`) REFERENCES `animals`(`animal_id`) ON UPDATE NO ACTION ON DELETE SET NULL , FOREIGN KEY(`shed_id`) REFERENCES `sheds`(`shed_id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animals_farmer_id_status_species` ON `animals` (`farmer_id`, `status`, `species`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animals_shed_id` ON `animals` (`shed_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animals_mother_id` ON `animals` (`mother_id`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_animals_father_id` ON `animals` (`father_id`)")
        db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS `animals_fts` USING FTS4(`animal_id` TEXT NOT NULL, `farmer_id` TEXT NOT NULL, `name` TEXT NOT NULL, `tag_number` TEXT, `previous_tags_search` TEXT NOT NULL, `breed` TEXT NOT NULL, `phonetic_tokens` TEXT NOT NULL, content=`animals`)")
        db.execSQL("CREATE TABLE IF NOT EXISTS `deletion_metadata` (`deletion_id` TEXT NOT NULL, `farmer_id` TEXT NOT NULL, `entity_type` TEXT NOT NULL, `entity_id` TEXT NOT NULL, `parent_entity_id` TEXT, `deleted_at` INTEGER NOT NULL, `purge_after` INTEGER NOT NULL, `cascade_payload_json` TEXT NOT NULL, `restored_at` INTEGER, PRIMARY KEY(`deletion_id`), FOREIGN KEY(`farmer_id`) REFERENCES `farmers`(`farmer_id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_deletion_metadata_farmer_id_purge_after` ON `deletion_metadata` (`farmer_id`, `purge_after`)")
        db.execSQL("CREATE TABLE IF NOT EXISTS `form_drafts` (`draft_id` TEXT NOT NULL, `farmer_id` TEXT NOT NULL, `form_type` TEXT NOT NULL, `target_entity_id` TEXT NOT NULL, `payload_json` TEXT NOT NULL, `updated_at` INTEGER NOT NULL, `expires_at` INTEGER NOT NULL, PRIMARY KEY(`draft_id`), FOREIGN KEY(`farmer_id`) REFERENCES `farmers`(`farmer_id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_form_drafts_farmer_id_form_type_target_entity_id` ON `form_drafts` (`farmer_id`, `form_type`, `target_entity_id`)")
        db.execSQL("CREATE TABLE IF NOT EXISTS `backup_records` (`backup_id` TEXT NOT NULL, `farmer_id` TEXT NOT NULL, `backup_type` TEXT NOT NULL, `file_path` TEXT NOT NULL, `schema_version` TEXT NOT NULL, `checksum_sha256` TEXT NOT NULL, `created_at` INTEGER NOT NULL, `expires_at` INTEGER, PRIMARY KEY(`backup_id`), FOREIGN KEY(`farmer_id`) REFERENCES `farmers`(`farmer_id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_backup_records_farmer_id_backup_type_created_at` ON `backup_records` (`farmer_id`, `backup_type`, `created_at`)")
        db.execSQL("CREATE TABLE IF NOT EXISTS `farm_activities` (`activity_id` TEXT NOT NULL, `farmer_id` TEXT NOT NULL, `animal_id` TEXT, `activity_type` TEXT NOT NULL, `summary_key` TEXT NOT NULL, `summary_args_json` TEXT, `occurred_at` INTEGER NOT NULL, PRIMARY KEY(`activity_id`), FOREIGN KEY(`farmer_id`) REFERENCES `farmers`(`farmer_id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`animal_id`) REFERENCES `animals`(`animal_id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_farm_activities_farmer_id_occurred_at` ON `farm_activities` (`farmer_id`, `occurred_at`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_farm_activities_animal_id` ON `farm_activities` (`animal_id`)")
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
}
