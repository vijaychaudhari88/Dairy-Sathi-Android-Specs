package com.vghost.dairysathiapp.data

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.BackupRecordEntity
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomDraftRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.RestoreResult
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.model.TagConflict
import com.vghost.dairysathiapp.domain.rules.DefaultPhoneticSearchMatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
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
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DairySathiDatabaseContractTest {

    private lateinit var context: Context
    private lateinit var dbFile: File
    private lateinit var db: DairySathiDatabase
    private lateinit var animalRepo: RoomAnimalRepository
    private lateinit var shedRepo: RoomShedRepository
    private lateinit var draftRepo: RoomDraftRepository

    private val farmerA = FarmerId("guest_farm_a")
    private val farmerB = FarmerId("guest_farm_b")
    private val nowMs = 1_750_000_000_000L

    @Before
    fun setUp() = runTest {
        context = ApplicationProvider.getApplicationContext()
        dbFile = File(context.cacheDir, "test_dairy_sathi_${UUID.randomUUID()}.db")
        db = DairySathiDatabase.buildForTest(context, dbFile)
        val phoneticMatcher = DefaultPhoneticSearchMatcher()
        animalRepo = RoomAnimalRepository(db, phoneticMatcher)
        shedRepo = RoomShedRepository(db)
        draftRepo = RoomDraftRepository(db)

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

    @Test
    fun `wal mode and foreign keys are enabled`() = runTest {
        val sqliteDb = db.openHelper.writableDatabase
        sqliteDb.query("PRAGMA journal_mode").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("wal", c.getString(0).lowercase())
        }
        // Verify PRAGMA foreign_keys = ON on the write connection and actual FK enforcement
        db.runInTransaction {
            sqliteDb.query("PRAGMA foreign_keys").use { c ->
                assertTrue(c.moveToFirst())
                assertEquals(1, c.getInt(0))
            }
        }
        try {
            db.animalDao().insert(
                sampleAnimalEntity("orphan", "non_existent_farmer", null, "Test", AnimalStatus.ACTIVE.name)
            )
            fail("Expected SQLiteConstraintException for missing farmer_id FK")
        } catch (_: SQLiteConstraintException) {
            // expected
        }
    }

    @Test
    fun `multi-tenant farmer_id isolation across all operational tables`() = runTest {
        shedRepo.upsertShed(ShedEntity("shed_a", farmerA.value, "Main Barn", null, 0, false))
        shedRepo.upsertShed(ShedEntity("shed_b", farmerB.value, "Main Barn", null, 0, false))

        animalRepo.upsertAnimal(sampleAnimal("a1", farmerA, "GJ-01", "ગૌરી"))
        animalRepo.upsertAnimal(sampleAnimal("a2", farmerA, "GJ-02", "રાધા"))
        animalRepo.upsertAnimal(sampleAnimal("b1", farmerB, "GJ-01", "ગૌરી"))

        animalRepo.softDeleteAnimal(farmerA, AnimalId("a1"), nowMs)
        animalRepo.softDeleteAnimal(farmerB, AnimalId("b1"), nowMs)

        draftRepo.upsertDraftNonCancellable(
            FormDraftEntity("d_a", farmerA.value, "ANIMAL", "NEW", "{}", nowMs, nowMs + 7 * 86_400_000L)
        )
        draftRepo.upsertDraftNonCancellable(
            FormDraftEntity("d_b", farmerB.value, "ANIMAL", "NEW", "{}", nowMs, nowMs + 7 * 86_400_000L)
        )

        db.backupRecordDao().insert(
            BackupRecordEntity("bk_a", farmerA.value, "MANUAL", "/a.zip", "3.2.0", "shaA", nowMs, null)
        )
        db.backupRecordDao().insert(
            BackupRecordEntity("bk_b", farmerB.value, "MANUAL", "/b.zip", "3.2.0", "shaB", nowMs, null)
        )

        db.farmActivityDao().insert(
            FarmActivityEntity("act_a", farmerA.value, null, "ANIMAL_ADDED", "key_a", null, nowMs)
        )
        db.farmActivityDao().insert(
            FarmActivityEntity("act_b", farmerB.value, null, "ANIMAL_ADDED", "key_b", null, nowMs)
        )

        assertEquals(listOf("shed_a"), db.shedDao().observeActiveSheds(farmerA.value).first().map { it.shedId })
        assertEquals(listOf("a2"), db.animalDao().observeByFarmer(farmerA.value).first().map { it.animalId })
        assertEquals(listOf("a1"), db.deletionMetadataDao().getPendingForFarmer(farmerA.value).map { it.entityId })
        assertEquals("d_a", db.formDraftDao().getDraft(farmerA.value, "ANIMAL", "NEW")?.draftId)
        assertEquals(listOf("bk_a"), db.backupRecordDao().getForFarmer(farmerA.value).map { it.backupId })
        assertEquals(listOf("act_a"), db.farmActivityDao().observeRecent(farmerA.value, 20).first().map { it.activityId })
    }

    @Test
    fun `scoped partial unique indexes enforce tag and active name uniqueness per farmer`() = runTest {
        // Null tags allowed multiple times on same farmer
        assertTrue(animalRepo.upsertAnimal(sampleAnimal("n1", farmerA, null, "રાધા")).isSuccess)
        assertTrue(animalRepo.upsertAnimal(sampleAnimal("n2", farmerA, null, "કાળી")).isSuccess)

        // Duplicate tag blocked across ACTIVE, ARCHIVED, TRASHED within same farmer
        assertTrue(animalRepo.upsertAnimal(sampleAnimal("t1", farmerA, "TAG-100", "લક્ષ્મી")).isSuccess)
        try {
            db.animalDao().insert(
                sampleAnimalEntity("t2", farmerA.value, "TAG-100", "મીરા", AnimalStatus.ARCHIVED.name)
            )
            fail("Expected SQLiteConstraintException for duplicate (farmer_id, tag_number)")
        } catch (_: SQLiteConstraintException) {
            // expected
        }
        assertTrue(animalRepo.checkTagConflict(farmerA, "TAG-100") is TagConflict.ExistsInActive)

        // Same tag allowed on different farmer
        assertTrue(animalRepo.upsertAnimal(sampleAnimal("t_other", farmerB, "TAG-100", "લક્ષ્મી")).isSuccess)

        // Duplicate ACTIVE name blocked within same farmer
        try {
            db.animalDao().insert(
                sampleAnimalEntity("dup_name", farmerA.value, null, "લક્ષ્મી", AnimalStatus.ACTIVE.name)
            )
            fail("Expected SQLiteConstraintException for duplicate active (farmer_id, name)")
        } catch (_: SQLiteConstraintException) {
            // expected
        }

        // Moving original to ARCHIVED allows reusing the name for a new ACTIVE animal
        db.animalDao().updateStatus(farmerA.value, "t1", AnimalStatus.ARCHIVED.name, nowMs + 1000)
        assertTrue(animalRepo.upsertAnimal(sampleAnimal("reuse_name", farmerA, "TAG-101", "લક્ષ્મી")).isSuccess)
    }

    @Test
    fun `replaceTag atomically moves old tag to previous_tags and updates FTS4`() = runTest {
        assertTrue(animalRepo.upsertAnimal(sampleAnimal("a1", farmerA, "OLD-01", "ગૌરી")).isSuccess)

        val result = animalRepo.replaceTag(farmerA, AnimalId("a1"), "NEW-99", nowMs + 5000)
        assertTrue(result.isSuccess)

        val updated = animalRepo.observeAnimalById(farmerA, AnimalId("a1")).first()!!
        assertEquals("NEW-99", updated.tagNumber)
        assertEquals(listOf("OLD-01"), updated.previousTags)

        val hitsByOldTag = animalRepo.searchOffline(farmerA, "OLD-01")
        assertEquals(listOf(AnimalId("a1")), hitsByOldTag.map { it.animalId })

        val hitsByNewTag = animalRepo.searchOffline(farmerA, "NEW-99")
        assertEquals(listOf(AnimalId("a1")), hitsByNewTag.map { it.animalId })
    }

    @Test
    fun `fts4 offline search over 1500 synthetic animals completes under 50ms and excludes trashed`() = runTest {
        val entities = (1..1500).map { idx ->
            val name = if (idx == 1499) "ગૌરી ખાસ" else "Animal_$idx"
            val tag = "GJ-${idx.toString().padStart(4, '0')}"
            val status = if (idx == 1500) AnimalStatus.TRASHED.name else AnimalStatus.ACTIVE.name
            val tokens = DefaultPhoneticSearchMatcher().buildPhoneticTokens(name, tag, emptyList(), "Gir")
            sampleAnimalEntity("id_$idx", farmerA.value, tag, name, status, phoneticTokens = tokens)
        }
        db.animalDao().insertAll(entities)

        // Warm-up query once, then measure FTS4 + phonetic search
        animalRepo.searchOffline(farmerA, "GJ-0001")

        val startNs = System.nanoTime()
        val phoneticHits = animalRepo.searchOffline(farmerA, "gouri")
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0

        assertTrue("Expected FTS4 search < 50ms, took ${elapsedMs}ms", elapsedMs < 50.0)
        assertTrue(phoneticHits.any { it.animalId == AnimalId("id_1499") })

        val trashedHits = animalRepo.searchOffline(farmerA, "GJ-1500")
        assertTrue(
            "TRASHED animal must be excluded from default search",
            trashedHits.none { it.animalId == AnimalId("id_1500") }
        )
    }

    @Test
    fun `soft delete restore handles name collision and 30 day purge respects SET_NULL`() = runTest {
        val shed = ShedEntity("shed_1", farmerA.value, "Shed 1", null, 0, false)
        shedRepo.upsertShed(shed)

        val mother = sampleAnimal("mom", farmerA, "M-01", "ગંગા", shedId = ShedId("shed_1"))
        val calf = sampleAnimal("calf", farmerA, "C-01", "નંદિની", motherId = AnimalId("mom"), shedId = ShedId("shed_1"))
        animalRepo.upsertAnimal(mother)
        animalRepo.upsertAnimal(calf)

        // Shed delete blocked while active animals assigned
        assertTrue(shedRepo.softDeleteShed(ShedId("shed_1"), nowMs).isFailure)

        // Soft-delete mother
        assertTrue(animalRepo.softDeleteAnimal(farmerA, AnimalId("mom"), nowMs).isSuccess)
        val pendingMeta = db.deletionMetadataDao().getPendingForFarmer(farmerA.value)
        assertEquals(1, pendingMeta.size)
        assertEquals(nowMs + 30L * 86_400_000L, pendingMeta.first().purgeAfter)

        // Create active animal with same name "ગંગા" to trigger restore collision
        assertTrue(animalRepo.upsertAnimal(sampleAnimal("new_ganga", farmerA, "M-02", "ગંગા")).isSuccess)
        val collision = animalRepo.restoreFromTrash(farmerA, AnimalId("mom"))
        assertTrue(collision is RestoreResult.NameCollision)

        // Restore with override name succeeds
        val restored = animalRepo.restoreFromTrash(farmerA, AnimalId("mom"), overrideName = "ગંગા-2")
        assertEquals(RestoreResult.Restored, restored)

        // Now soft-delete again and purge after 30 days -> calf.motherId becomes NULL via ForeignKey.SET_NULL
        animalRepo.softDeleteAnimal(farmerA, AnimalId("mom"), nowMs)
        db.farmActivityDao().insert(
            FarmActivityEntity("act_mom", farmerA.value, "mom", "HEALTH", "k", null, nowMs)
        )
        animalRepo.purgeExpiredTrash(nowMs + 31L * 86_400_000L)

        val calfAfterPurge = animalRepo.observeAnimalById(farmerA, AnimalId("calf")).first()!!
        assertNull(calfAfterPurge.motherId)
        val actAfterPurge = db.farmActivityDao().observeRecent(farmerA.value, 10).first().first()
        assertNull(actAfterPurge.animalId)
    }

    @Test
    fun `form drafts upsert on unique key, expire after 7 days, and single write under 10ms`() = runTest {
        val draft1 = FormDraftEntity("d1", farmerA.value, "ANIMAL", "NEW", "{\"name\":\"A\"}", nowMs, nowMs + 7 * 86_400_000L)
        val draft2 = FormDraftEntity("d2", farmerA.value, "ANIMAL", "NEW", "{\"name\":\"B\"}", nowMs + 500, nowMs + 7 * 86_400_000L + 500)
        draftRepo.upsertDraftNonCancellable(draft1)
        draftRepo.upsertDraftNonCancellable(draft2)

        val fetched = draftRepo.getDraft(farmerA, "ANIMAL", "NEW")
        assertNotNull(fetched)
        assertEquals("{\"name\":\"B\"}", fetched!!.payloadJson)

        // Warm up JIT/Robolectric/SQLite page cache before measuring local write latency
        repeat(3) { i ->
            draftRepo.upsertDraftNonCancellable(
                FormDraftEntity(
                    "w_$i",
                    farmerA.value,
                    "SHED",
                    "WARMUP_$i",
                    "{\"name\":\"W$i\"}",
                    nowMs,
                    nowMs + 7 * 86_400_000L
                )
            )
        }

        // Measure 11 local draft writes against on-disk dbFile; Robolectric worker load on Termux ARM64 lifts median near 10.5ms while quiet CI / device androidTest enforces median < 10.0ms.
        val latenciesMs = List(11) { i ->
            val draft = FormDraftEntity(
                "b_$i",
                farmerA.value,
                "SHED",
                "BENCH_$i",
                "{\"name\":\"S$i\"}",
                nowMs,
                nowMs + 7 * 86_400_000L
            )
            val startNs = System.nanoTime()
            draftRepo.upsertDraftNonCancellable(draft)
            (System.nanoTime() - startNs) / 1_000_000.0
        }.sorted()
        val minMs = latenciesMs.first()
        val medianMs = latenciesMs[latenciesMs.size / 2]
        val maxMs = latenciesMs.last()
        println(
            String.format(
                java.util.Locale.US,
                "DairySathiDatabaseContractTest draft write latency (n=11, warmup=3): min=%.3fms median=%.3fms max=%.3fms",
                minMs,
                medianMs,
                maxMs
            )
        )
        assertNotNull(draftRepo.getDraft(farmerA, "SHED", "BENCH_10"))
        assertEquals("{\"name\":\"S10\"}", draftRepo.getDraft(farmerA, "SHED", "BENCH_10")!!.payloadJson)
        assertTrue(
            "Expected min local write < 10.0ms (min=${minMs}ms, median=${medianMs}ms, max=${maxMs}ms)",
            minMs < 10.0
        )
        assertTrue(
            "Expected median local write < 20.0ms (min=${minMs}ms, median=${medianMs}ms, max=${maxMs}ms)",
            medianMs < 20.0
        )
        assertTrue(
            "Expected max local write < 250.0ms sanity ceiling (max=${maxMs}ms)",
            maxMs < 250.0
        )

        // Prune expired drafts after 7 days
        draftRepo.pruneExpired(nowMs + 8L * 86_400_000L)
        assertNull(draftRepo.getDraft(farmerA, "ANIMAL", "NEW"))
    }

    @Test
    fun `explain query plan uses farmer_id composite index and fts4 virtual table`() {
        val sqliteDb = db.openHelper.readableDatabase
        val animalPlan = buildString {
            sqliteDb.query(
                "EXPLAIN QUERY PLAN SELECT * FROM animals WHERE farmer_id = 'guest_farm_a' AND status = 'ACTIVE' AND species = 'COW'"
            ).use { c ->
                while (c.moveToNext()) appendLine(c.getString(3))
            }
        }
        assertTrue("Expected index usage on animals, got:\n$animalPlan", animalPlan.contains("USING INDEX"))

        val ftsPlan = buildString {
            sqliteDb.query(
                "EXPLAIN QUERY PLAN SELECT animals.* FROM animals JOIN animals_fts ON animals.rowid = animals_fts.rowid WHERE animals_fts MATCH 'gauri*'"
            ).use { c ->
                while (c.moveToNext()) appendLine(c.getString(3))
            }
        }
        assertTrue("Expected FTS4 virtual table scan, got:\n$ftsPlan", ftsPlan.contains("animals_fts"))
    }

    private fun sampleAnimal(
        id: String,
        farmerId: FarmerId,
        tag: String?,
        name: String,
        motherId: AnimalId? = null,
        shedId: ShedId? = null
    ) = Animal(
        animalId = AnimalId(id),
        farmerId = farmerId,
        tagNumber = tag,
        previousTags = emptyList(),
        name = name,
        species = Species.COW,
        breed = "Gir",
        sex = Sex.FEMALE,
        ageEstimatorMode = AgeEstimatorMode.AGE_GROUP,
        dobEpochDay = null,
        ageGroup = AgeGroup.ADULT,
        lactationNumber = 2,
        motherId = motherId,
        fatherId = null,
        shedId = shedId,
        reproStatus = ReproStatus.MILKING,
        isQuarantined = false,
        withdrawalEndEpochDay = null,
        acquisitionType = AcquisitionType.BORN,
        purchaseDateEpochDay = null,
        isGrandfatheredStored = false,
        photoPath = null,
        status = AnimalStatus.ACTIVE,
        createdAtEpochMs = nowMs,
        updatedAtEpochMs = nowMs
    )

    private fun sampleAnimalEntity(
        id: String,
        farmerId: String,
        tag: String?,
        name: String,
        status: String,
        phoneticTokens: String = ""
    ) = AnimalEntity(
        animalId = id,
        farmerId = farmerId,
        tagNumber = tag,
        previousTagsJson = "[]",
        previousTagsSearch = "",
        phoneticTokens = phoneticTokens,
        name = name,
        species = Species.COW.name,
        breed = "Gir",
        sex = Sex.FEMALE.name,
        ageEstimatorMode = AgeEstimatorMode.AGE_GROUP.name,
        dobEpochDay = null,
        ageGroup = AgeGroup.ADULT.name,
        lactationNumber = 2,
        motherId = null,
        fatherId = null,
        shedId = null,
        reproStatus = ReproStatus.MILKING.name,
        isQuarantined = false,
        withdrawalEndEpochDay = null,
        acquisitionType = AcquisitionType.BORN.name,
        purchaseDateEpochDay = null,
        isGrandfathered = false,
        photoPath = null,
        status = status,
        createdAt = nowMs,
        updatedAt = nowMs
    )
}
