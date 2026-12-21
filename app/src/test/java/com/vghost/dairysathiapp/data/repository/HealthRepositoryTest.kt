package com.vghost.dairysathiapp.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.domain.health.CMTScore
import com.vghost.dairysathiapp.domain.health.ChemicalClass
import com.vghost.dairysathiapp.domain.health.ClinicalSeverity
import com.vghost.dairysathiapp.domain.health.DehorningMethod
import com.vghost.dairysathiapp.domain.health.EvpRedFlagInput
import com.vghost.dairysathiapp.domain.health.IssueType
import com.vghost.dairysathiapp.domain.health.MastitisSeverity
import com.vghost.dairysathiapp.domain.health.QuarterClinicalState
import com.vghost.dairysathiapp.domain.health.TreatmentOutcome
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.repository.BatchDewormingItem
import com.vghost.dairysathiapp.domain.repository.BatchVaccinationItem
import com.vghost.dairysathiapp.domain.repository.DehorningRequest
import com.vghost.dairysathiapp.domain.repository.EvpLogRequest
import com.vghost.dairysathiapp.domain.repository.HealthRepository
import com.vghost.dairysathiapp.domain.repository.MastitisRequest
import com.vghost.dairysathiapp.domain.repository.TreatmentRequest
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

@RunWith(RobolectricTestRunner::class)
class HealthRepositoryTest {

    private lateinit var db: DairySathiDatabase
    private lateinit var repo: HealthRepository

    private val farmerA = "farmer-a"
    private val farmerB = "farmer-b"
    private val today = 20_000L
    private val nowMs = 1_700_000_000_000L

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = HealthRepositoryImpl(db)
        runBlocking {
            db.farmerDao().upsert(FarmerEntity(farmerId = farmerA, ownerName = "Ramesh", farmName = "Farm A", village = "Anand", coopName = "Amul", createdAt = nowMs, updatedAt = nowMs))
            db.farmerDao().upsert(FarmerEntity(farmerId = farmerB, ownerName = "Suresh", farmName = "Farm B", village = "Anand", coopName = "Amul", createdAt = nowMs, updatedAt = nowMs))
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun insertAnimal(
        id: String,
        farmerId: String = farmerA,
        species: Species = Species.COW,
        sex: Sex = Sex.FEMALE,
        dobEpochDay: Long? = today - 365,
        reproStatus: String = "OPEN",
        isQuarantined: Boolean = false,
        withdrawalEndEpochDay: Long? = null
    ) {
        db.animalDao().insert(
            AnimalEntity(
                animalId = id,
                farmerId = farmerId,
                tagNumber = "TAG-$id",
                name = "Cow-$id",
                species = species.name,
                breed = "Gir",
                sex = sex.name,
                dobEpochDay = dobEpochDay,
                ageEstimatorMode = "EXACT_DOB",
                ageGroup = "ADULT",
                lactationNumber = 1,
                motherId = null,
                fatherId = null,
                shedId = null,
                acquisitionType = "BORN_ON_FARM",
                purchaseDateEpochDay = null,
                photoPath = null,
                reproStatus = reproStatus,
                status = AnimalStatus.ACTIVE.name,
                isQuarantined = isQuarantined,
                withdrawalEndEpochDay = withdrawalEndEpochDay,
                createdAt = nowMs,
                updatedAt = nowMs
            )
        )
    }

    @Test
    fun `logVaccinationBatch splits paise remainder-safely and writes 1 consolidated EXPENSE`() = runBlocking {
        insertAnimal("a1", dobEpochDay = today - 180)
        insertAnimal("a2", dobEpochDay = today - 200)
        insertAnimal("a3", dobEpochDay = today - 220)

        val result = repo.logVaccinationBatch(
            farmerId = farmerA,
            batchId = "batch-vac-1",
            items = listOf(
                BatchVaccinationItem("v1", "a1", "FMD", "FMD", 1, today, today + 30, "B1"),
                BatchVaccinationItem("v2", "a2", "FMD", "FMD", 1, today, today + 30, "B1"),
                BatchVaccinationItem("v3", "a3", "FMD", "FMD", 1, today, today + 30, "B1")
            ),
            totalCostPaise = 1000L,
            nowEpochMs = nowMs
        )

        assertTrue(result.isSuccess)
        val vacs = db.vaccinationDao().getByAnimal(farmerA, "a1") +
            db.vaccinationDao().getByAnimal(farmerA, "a2") +
            db.vaccinationDao().getByAnimal(farmerA, "a3")
        assertEquals(3, vacs.size)
        assertEquals(listOf(334L, 333L, 333L), vacs.map { it.costPaise })
        assertEquals(today + 21L, vacs.first().nextDueEpochDay)

        val txn = db.financialTransactionDao().getById(vacs.first().linkedTransactionId!!)!!
        assertEquals(1000L, txn.amountPaise)
        assertTrue(txn.isAutoGenerated)
        assertTrue(txn.referenceJson.contains("BATCH_VACCINATION"))
    }

    @Test
    fun `logVaccinationBatch enforces PPR buffalo-only and Brucellosis female 120-240d locks`() = runBlocking {
        insertAnimal("cow1", species = Species.COW, sex = Sex.FEMALE, dobEpochDay = today - 150)
        insertAnimal("male1", species = Species.COW, sex = Sex.MALE, dobEpochDay = today - 150)

        val pprOnCow = repo.logVaccinationBatch(
            farmerId = farmerA,
            batchId = "b-ppr",
            items = listOf(BatchVaccinationItem("v1", "cow1", "PPR", "PPR", 1, today, today + 30, "B1")),
            totalCostPaise = 0L,
            nowEpochMs = nowMs
        )
        assertTrue(pprOnCow.isFailure)

        val brucOnMale = repo.logVaccinationBatch(
            farmerId = farmerA,
            batchId = "b-bruc",
            items = listOf(BatchVaccinationItem("v2", "male1", "BRUCELLOSIS", "BRUC", 1, today, today + 30, "B1")),
            totalCostPaise = 0L,
            nowEpochMs = nowMs
        )
        assertTrue(brucOnMale.isFailure)
    }

    @Test
    fun `logDewormingBatch propagates monotonic withdrawal and writes consolidated EXPENSE`() = runBlocking {
        insertAnimal("a1", dobEpochDay = today - 300, withdrawalEndEpochDay = today + 2L)
        insertAnimal("a2", dobEpochDay = today - 300)

        val result = repo.logDewormingBatch(
            farmerId = farmerA,
            batchId = "batch-dew-1",
            items = listOf(
                BatchDewormingItem("d1", "a1", "Ivermectin", ChemicalClass.MACROCYCLIC_LACTONES, 10f, today, today + 30, "B1", milkWithdrawalDays = 7, meatWithdrawalDays = 14),
                BatchDewormingItem("d2", "a2", "Ivermectin", ChemicalClass.MACROCYCLIC_LACTONES, 10f, today, today + 30, "B1", milkWithdrawalDays = 7, meatWithdrawalDays = 14)
            ),
            totalCostPaise = 500L,
            nowEpochMs = nowMs
        )

        assertTrue(result.isSuccess)
        val a1 = db.animalDao().getById(farmerA, "a1")!!
        assertEquals(today + 7L, a1.withdrawalEndEpochDay)
        assertEquals(today + 14L, a1.meatWithdrawalUntilEpochDay)
        val d1 = db.dewormingDao().getById(farmerA, "d1")!!
        val txn = db.financialTransactionDao().getById(d1.linkedTransactionId!!)!!
        assertEquals(500L, txn.amountPaise)
        assertTrue(txn.referenceJson.contains("BATCH_DEWORMING"))
    }

    @Test
    fun `logDehorning blocks buffalo and cattle over 29d and allows 14-29d cattle`() = runBlocking {
        insertAnimal("buf", species = Species.BUFFALO, dobEpochDay = today - 20)
        insertAnimal("oldCow", species = Species.COW, dobEpochDay = today - 30)
        insertAnimal("youngCow", species = Species.COW, dobEpochDay = today - 20)

        assertTrue(repo.logDehorning(farmerA, DehorningRequest("dh1", "buf", DehorningMethod.HOT_IRON, today, true, 10000L), nowMs).isFailure)
        assertTrue(repo.logDehorning(farmerA, DehorningRequest("dh2", "oldCow", DehorningMethod.HOT_IRON, today, true, 10000L), nowMs).isFailure)

        val ok = repo.logDehorning(farmerA, DehorningRequest("dh3", "youngCow", DehorningMethod.HOT_IRON, today, true, 10000L), nowMs)
        assertTrue(ok.isSuccess)
        val dh3 = db.dehorningDao().getById(farmerA, "dh3")!!
        assertNotNull(db.financialTransactionDao().getById(dh3.linkedTransactionId!!))
    }

    @Test
    fun `saveTreatment enforces monotonic withdrawal, DIED cascade, health_score, and active withdrawal delete lock`() = runBlocking {
        insertAnimal("a1", dobEpochDay = today - 400, withdrawalEndEpochDay = today + 10L)

        val t1 = repo.saveTreatment(
            farmerId = farmerA,
            request = TreatmentRequest(
                id = "tr1",
                animalId = "a1",
                issueType = IssueType.ILLNESS_DISEASE,
                diagnosis = "Fever",
                onsetEpochDay = today,
                treatmentEpochDay = today,
                severity = ClinicalSeverity.MILD,
                bodyTemperatureF = 104.2f,
                treatmentType = "VETERINARY",
                drugName = "Oxytetracycline",
                dosage = "10ml",
                route = "IM",
                milkWithdrawalDays = 3,
                meatWithdrawalDays = 5,
                outcome = TreatmentOutcome.UNDER_TREATMENT,
                costPaise = 25000L
            ),
            nowEpochMs = nowMs
        )
        assertTrue(t1.isSuccess)
        val a1AfterT1 = db.animalDao().getById(farmerA, "a1")!!
        assertEquals(today + 10L, a1AfterT1.withdrawalEndEpochDay)
        assertEquals(today + 5L, a1AfterT1.meatWithdrawalUntilEpochDay)
        assertTrue(a1AfterT1.healthScore < 100)

        val savedTr = db.treatmentDao().getById(farmerA, "tr1")!!
        assertEquals(ClinicalSeverity.MODERATE.name, savedTr.severity)

        val delBlocked = repo.deleteTreatment(farmerA, "tr1", today, nowMs)
        assertTrue(delBlocked.isFailure)

        val tDied = repo.saveTreatment(
            farmerId = farmerA,
            request = TreatmentRequest(
                id = "tr1",
                animalId = "a1",
                issueType = IssueType.ILLNESS_DISEASE,
                diagnosis = "Fever",
                onsetEpochDay = today,
                treatmentEpochDay = today,
                severity = ClinicalSeverity.SEVERE,
                bodyTemperatureF = 104.2f,
                treatmentType = "VETERINARY",
                drugName = "Oxytetracycline",
                dosage = "10ml",
                route = "IM",
                milkWithdrawalDays = 3,
                meatWithdrawalDays = 5,
                outcome = TreatmentOutcome.DIED,
                costPaise = 25000L
            ),
            nowEpochMs = nowMs
        )
        assertTrue(tDied.isSuccess)
        assertEquals("DECEASED", db.animalDao().getById(farmerA, "a1")!!.status)
    }

    @Test
    fun `quarantine set and clear updates animal audit fields`() = runBlocking {
        insertAnimal("a1")
        repo.setQuarantine(farmerA, "a1", "FMD suspect", today, nowMs)
        val q = db.animalDao().getById(farmerA, "a1")!!
        assertTrue(q.isQuarantined)
        assertEquals("FMD suspect", q.quarantineReason)

        repo.clearQuarantine(farmerA, "a1", today + 7, "Vet cleared", nowMs)
        val cleared = db.animalDao().getById(farmerA, "a1")!!
        assertFalse(cleared.isQuarantined)
        assertEquals(today + 7, cleared.quarantineClearedEpochDay)
        assertEquals("Vet cleared", cleared.quarantineClearanceNote)
    }

    @Test
    fun `saveMastitisEpisode flags economic_flag on 3rd episode and saveEvpLog sets 24-48h escalation`() = runBlocking {
        insertAnimal("a1")
        for (i in 1..3) {
            val res = repo.saveMastitisEpisode(
                farmerId = farmerA,
                request = MastitisRequest(
                    id = "m$i",
                    animalId = "a1",
                    detectedEpochDay = today + i,
                    quarterLf = CMTScore.PLUS_2,
                    quarterRf = CMTScore.NEGATIVE,
                    quarterLh = CMTScore.NEGATIVE,
                    quarterRh = CMTScore.NEGATIVE,
                    quarterLfState = QuarterClinicalState.CLOTS_FLAKES,
                    mastitisSeverity = MastitisSeverity.CLINICAL_MODERATE
                ),
                nowEpochMs = nowMs
            )
            assertTrue(res.isSuccess)
        }
        assertEquals(1, db.animalDao().getById(farmerA, "a1")!!.economicFlag)

        val evpRes = repo.saveEvpLog(
            farmerId = farmerA,
            request = EvpLogRequest(
                id = "evp1",
                animalId = "a1",
                protocolCode = "NDDB-MASTITIS-01",
                conditionKey = "MASTITIS",
                severity = ClinicalSeverity.MODERATE,
                disclaimerAcknowledged = true,
                ingredientsSummary = "Aloe Vera, Turmeric, Lime",
                appliedEpochDay = today,
                redFlagInput = EvpRedFlagInput(104.5f, false, false, false, false, false, false, false, false, false)
            ),
            nowEpochMs = nowMs
        )
        assertTrue(evpRes.isSuccess)
        val log = db.evpProtocolLogDao().getById(farmerA, "evp1")!!
        assertTrue(log.redFlagTriggered)
        assertEquals(nowMs + 24L * 3_600_000L, log.vetEscalationDueEpochMs)
    }

    @Test
    fun `retroactive soft-delete cascades to linked financial_transactions and enforces farmer_id isolation`() = runBlocking {
        insertAnimal("a1", farmerId = farmerA, dobEpochDay = today - 20)
        assertTrue(repo.logDehorning(farmerA, DehorningRequest("dh1", "a1", DehorningMethod.HOT_IRON, today, true, 15000L), nowMs).isSuccess)
        val dh1 = db.dehorningDao().getById(farmerA, "dh1")!!
        val txnId = dh1.linkedTransactionId!!
        assertFalse(db.financialTransactionDao().getById(txnId)!!.isDeleted)

        assertTrue(repo.deleteDehorning(farmerB, "dh1", today, nowMs).isFailure)

        val del = repo.deleteDehorning(farmerA, "dh1", today, nowMs)
        assertTrue(del.isSuccess)
        assertNull(db.dehorningDao().getById(farmerA, "dh1"))
        assertTrue(db.financialTransactionDao().getById(txnId)!!.isDeleted)
        assertTrue(db.editHistoryDao().getForEntity("dh1").isNotEmpty())
    }
}
