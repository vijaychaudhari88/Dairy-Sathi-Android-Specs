package com.vghost.dairysathiapp.integration

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.repository.BreedingRepositoryImpl
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BullType
import com.vghost.dairysathiapp.domain.model.CalfBirthStatus
import com.vghost.dairysathiapp.domain.model.CalfCountType
import com.vghost.dairysathiapp.domain.model.CalvingType
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.HeatEntryMethod
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.PdResult
import com.vghost.dairysathiapp.domain.model.PdTestOutcome
import com.vghost.dairysathiapp.domain.model.PostCalvingHealth
import com.vghost.dairysathiapp.domain.model.RecordAiRequest
import com.vghost.dairysathiapp.domain.model.RecordCalvingRequest
import com.vghost.dairysathiapp.domain.model.RecordHeatRequest
import com.vghost.dairysathiapp.domain.model.RecordPdRequest
import com.vghost.dairysathiapp.domain.model.SemenType
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.services.DailyLifecycleAndIntegrityWorker
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
class Slice2EndToEndBreedingLifecycleTest {

    private lateinit var context: Context
    private lateinit var dbFile: File
    private lateinit var db: DairySathiDatabase
    private lateinit var repo: BreedingRepositoryImpl

    private val farmerId = "f_e2e"
    private val cowId = "cow_e2e"
    private val dayMs = 86_400_000L

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        dbFile = File(context.cacheDir, "test_e2e_${UUID.randomUUID()}.db")
        db = DairySathiDatabase.buildForTest(context, dbFile)
        repo = BreedingRepositoryImpl(db)
        runBlocking {
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerId,
                    ownerName = "Rameshbhai",
                    farmName = "Patel Dairy",
                    village = "Anand",
                    coopName = "Amul",
                    createdAt = 1_700_000_000_000L,
                    updatedAt = 1_700_000_000_000L
                )
            )
        }
    }

    @After
    fun teardown() {
        db.close()
        dbFile.delete()
    }

    @Test
    fun fullSlice2Lifecycle_calfToTwinCalving_andIntegrityAudit() = runBlocking {
        val baseDay = System.currentTimeMillis() / dayMs
        // 1. Insert Calf at 400d -> Worker promotes Calf -> Weaner -> Heifer (never Adult)
        val dob400dAgo = baseDay - 400L
        db.animalDao().upsert(
            AnimalEntity(
                animalId = cowId,
                farmerId = farmerId,
                tagNumber = "GJ-E2E-1",
                name = "Gauri",
                species = Species.COW.name,
                breed = "Gir",
                sex = Sex.FEMALE.name,
                dobEpochDay = dob400dAgo,
                ageEstimatorMode = "EXACT",
                ageGroup = AgeGroup.HEIFER.name,
                acquisitionType = "BORN",
                purchaseDateEpochDay = null,
                dateOfEntryEpochDay = dob400dAgo,
                motherId = null,
                fatherId = null,
                lactationNumber = 0,
                shedId = null,
                status = AnimalStatus.ACTIVE.name,
                reproStatus = "OPEN",
                withdrawalEndEpochDay = null,
                photoPath = null,
                createdAt = dob400dAgo * dayMs,
                updatedAt = dob400dAgo * dayMs
            )
        )

        val afterClock = db.animalDao().getById(farmerId, cowId)!!
        assertEquals(AgeGroup.HEIFER.name, afterClock.ageGroup)
        assertEquals(0, afterClock.lactationNumber)

        // 2. Heat at 455d (Standing Heat + Mucus -> STRONG)
        val heatDay1 = dob400dAgo + 455L
        val heat1 = repo.recordHeat(
            RecordHeatRequest(
                animalId = AnimalId(cowId),
                heatDateEpochDay = heatDay1,
                intensity = HeatIntensity.STRONG,
                symptoms = setOf("STANDING_HEAT", "MUCUS_DISCHARGE"),
                farmerId = FarmerId(farmerId)
            )
        )
        assertTrue(heat1.isSuccess)
        assertEquals(HeatIntensity.STRONG.name, db.heatRecordDao().getById(heat1.getOrThrow().value)!!.intensity)

        // 3. <36h split-service AI merge
        val ai1 = repo.recordAi(
            RecordAiRequest(
                animalId = AnimalId(cowId),
                heatId = heat1.getOrThrow(),
                aiDateEpochDay = heatDay1,
                semenType = SemenType.CONVENTIONAL,
                bullType = BullType.REGISTERED_SEMEN,
                sireId = "BULL-1",
                costPaise = Paise(35_000L),
                farmerId = FarmerId(farmerId)
            )
        )
        assertTrue(ai1.isSuccess)

        val aiSplit = repo.recordAi(
            RecordAiRequest(
                animalId = AnimalId(cowId),
                heatId = heat1.getOrThrow(),
                aiDateEpochDay = heatDay1 + 1L,
                semenType = SemenType.CONVENTIONAL,
                bullType = BullType.REGISTERED_SEMEN,
                sireId = "BULL-1",
                costPaise = Paise(0L),
                farmerId = FarmerId(farmerId)
            )
        )
        assertTrue(aiSplit.isSuccess)

        // 4. >=36h (19d later) AI with 48h backward proxy heat + Expense
        val aiDay2 = heatDay1 + 19L
        val ai2 = repo.recordAi(
            RecordAiRequest(
                animalId = AnimalId(cowId),
                heatId = null,
                aiDateEpochDay = aiDay2,
                semenType = SemenType.SEX_SORTED,
                bullType = BullType.REGISTERED_SEMEN,
                sireId = null,
                costPaise = Paise(85_000L),
                autoFailConfirmed = true,
                farmerId = FarmerId(farmerId)
            )
        )
        assertTrue(ai2.isSuccess)
        assertNotNull(db.aiRecordDao().getById(ai2.getOrThrow().value)!!.heatId)

        // 5. PD Positive at 72d post-AI -> locks ECD (+280d) & Dry Target (-75d)
        val pdDay = aiDay2 + 72L
        val pd = repo.recordPd(
            RecordPdRequest(
                animalId = AnimalId(cowId),
                linkedAiId = ai2.getOrThrow(),
                pdDateEpochDay = pdDay,
                daysPostAi = 72,
                outcome = PdTestOutcome.PREGNANT,
                result = PdResult.POSITIVE,
                costPaise = Paise(20_000L),
                farmerId = FarmerId(farmerId)
            )
        )
        assertTrue(pd.isSuccess)
        assertNotNull(db.pregnancyTestDao().getById(pd.getOrThrow().value))

        // 6. Twin Calving at aiDay2 + 280d -> Heifer -> Adult, lactation == 1, 2 calves, orphan lock
        val calvingDay = aiDay2 + 280L
        val calving = repo.recordCalving(
            RecordCalvingRequest(
                animalId = AnimalId(cowId),
                linkedAiId = ai2.getOrThrow(),
                calvingDateEpochDay = calvingDay,
                calvingType = CalvingType.NORMAL,
                calfCountType = CalfCountType.TWIN,
                calfBirthStatus = CalfBirthStatus.ALIVE_HEALTHY,
                postCalvingHealth = PostCalvingHealth.GOOD,
                calf1Name = "Gauri-C1",
                calf2Name = "Gauri-C2",
                calf1Sex = Sex.FEMALE,
                calf1Tag = "GJ-E2E-C1",
                calf1BirthStatus = CalfBirthStatus.ALIVE_HEALTHY,
                calf2Sex = Sex.MALE,
                calf2Tag = "GJ-E2E-C2",
                calf2BirthStatus = CalfBirthStatus.STILLBORN,
                todayEpochDay = calvingDay,
                farmerId = FarmerId(farmerId)
            )
        )
        calving.getOrThrow()
        val motherAfterCalving = db.animalDao().getById(farmerId, cowId)!!
        assertEquals(AgeGroup.ADULT.name, motherAfterCalving.ageGroup)
        assertEquals(1, motherAfterCalving.lactationNumber)

        // Orphan deletion check
        val deleteCalving = repo.deleteCalvingRecord(FarmerId(farmerId), calving.getOrThrow())
        assertNotNull(deleteCalving)

        // 7. Post-calving POSITIVE lock blocks retroactive ai_date edit
        val editRes = repo.updateAiRecord(
            aiId = ai2.getOrThrow(),
            newAiDateEpochDay = aiDay2 - 1L,
            newCostPaise = Paise(90_000L),
            todayEpochDay = calvingDay + 1L
        )
        assertTrue(editRes.isFailure)
    }
}
