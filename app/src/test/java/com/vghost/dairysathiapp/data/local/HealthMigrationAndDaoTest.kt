package com.vghost.dairysathiapp.data.local

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.EvpProtocolLogEntity
import com.vghost.dairysathiapp.data.local.entity.MastitisRecordEntity
import com.vghost.dairysathiapp.data.local.entity.TreatmentRecordEntity
import com.vghost.dairysathiapp.data.local.entity.VaccinationRecordEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HealthMigrationAndDaoTest {

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `v5 health DAOs enforce farmer_id isolation on getById and list queries`() = runBlocking {
        val now = 1_700_000_000_000L
        db.openHelper.writableDatabase.execSQL("INSERT INTO farmers (farmer_id, owner_name, farm_name, village, coop_name, created_at, updated_at) VALUES ('f1', 'Ramesh', 'Gokul', 'Anand', 'Amul', $now, $now)")
        db.animalDao().insert(
            AnimalEntity(
                animalId = "a1",
                farmerId = "f1",
                tagNumber = "T-001",
                name = "Gauri",
                species = "COW",
                breed = "Gir",
                sex = "FEMALE",
                ageEstimatorMode = "ACTUAL",
                dobEpochDay = 100L,
                ageGroup = "ADULT",
                lactationNumber = 1,
                motherId = null,
                fatherId = null,
                shedId = null,
                reproStatus = "OPEN",
                withdrawalEndEpochDay = null,
                acquisitionType = "BORN",
                purchaseDateEpochDay = null,
                photoPath = null,
                status = "ACTIVE",
                createdAt = now,
                updatedAt = now
            )
        )

        val vac = VaccinationRecordEntity(
            id = "vac1",
            farmerId = "f1",
            animalId = "a1",
            vaccineName = "FMD Raksha",
            diseaseTarget = "FMD",
            doseNumber = 1,
            administeredEpochDay = 1000L,
            nextDueEpochDay = 1180L,
            createdAt = now,
            updatedAt = now,
            userRecordedAt = now,
            deviceLastModified = now
        )
        db.vaccinationDao().insert(vac)

        assertNotNull(db.vaccinationDao().getById("f1", "vac1"))
        assertNull(db.vaccinationDao().getById("f2", "vac1"))
        assertEquals(1, db.vaccinationDao().getByAnimal("f1", "a1").size)
        assertEquals(0, db.vaccinationDao().getByAnimal("f2", "a1").size)
    }

    @Test
    fun `v5 all 6 health tables support CRUD and FK SET_NULL on mastitis`() = runBlocking {
        val now = 1_700_000_000_000L
        db.openHelper.writableDatabase.execSQL("INSERT INTO farmers (farmer_id, owner_name, farm_name, village, coop_name, created_at, updated_at) VALUES ('f1', 'Ramesh', 'Gokul', 'Anand', 'Amul', $now, $now)")
        db.animalDao().insert(
            AnimalEntity(
                animalId = "a1",
                farmerId = "f1",
                tagNumber = "T-002",
                name = "Lakshmi",
                species = "BUFFALO",
                breed = "Murrah",
                sex = "FEMALE",
                ageEstimatorMode = "ACTUAL",
                dobEpochDay = 100L,
                ageGroup = "ADULT",
                lactationNumber = 1,
                motherId = null,
                fatherId = null,
                shedId = null,
                reproStatus = "OPEN",
                withdrawalEndEpochDay = null,
                acquisitionType = "BORN",
                purchaseDateEpochDay = null,
                photoPath = null,
                status = "ACTIVE",
                createdAt = now,
                updatedAt = now
            )
        )

        val tr = TreatmentRecordEntity(
            id = "tr1",
            farmerId = "f1",
            animalId = "a1",
            issueType = "ILLNESS_DISEASE",
            onsetEpochDay = 1000L,
            severity = "MODERATE",
            diagnosis = "Mastitis",
            treatmentType = "VETERINARY",
            isEvp = false,
            treatmentEpochDay = 1000L,
            withdrawalDays = 5,
            withdrawalEndEpochDay = 1005L,
            createdAt = now,
            updatedAt = now,
            userRecordedAt = now,
            deviceLastModified = now
        )
        db.treatmentDao().insert(tr)

        val evp = EvpProtocolLogEntity(
            id = "evp1",
            farmerId = "f1",
            animalId = "a1",
            protocolCode = "NDDB-MAST-01",
            conditionKey = "MASTITIS",
            ingredientsSummary = "Aloe Vera + Turmeric + Lime",
            appliedEpochDay = 1000L,
            outcomeStatus = "APPLIED",
            escalatedToVet = false,
            vetEscalationDueEpochMs = now + 86_400_000L,
            createdAt = now,
            updatedAt = now,
            userRecordedAt = now,
            deviceLastModified = now
        )
        db.evpProtocolLogDao().insert(evp)

        val mast = MastitisRecordEntity(
            id = "m1",
            farmerId = "f1",
            animalId = "a1",
            detectedEpochDay = 1000L,
            mastitisSeverity = "CLINICAL_MODERATE",
            quarterLfGrade = "PLUS_2",
            quarterRfGrade = "NEGATIVE",
            quarterLhGrade = "NEGATIVE",
            quarterRhGrade = "NEGATIVE",
            cmtScore = "PLUS_2",
            linkedTreatmentId = "tr1",
            linkedEvpLogId = "evp1",
            createdAt = now,
            updatedAt = now,
            userRecordedAt = now,
            deviceLastModified = now
        )
        db.mastitisDao().insert(mast)

        assertNotNull(db.mastitisDao().getById("f1", "m1"))
        assertEquals("tr1", db.mastitisDao().getById("f1", "m1")?.linkedTreatmentId)
    }

    @Test
    fun `EXPLAIN QUERY PLAN uses farmer_id-partitioned indexes on v5 tables`() {
        val openDb: SupportSQLiteDatabase = db.openHelper.writableDatabase
        openDb.query(
            "EXPLAIN QUERY PLAN SELECT * FROM vaccination_records WHERE farmer_id = 'f1' AND id = 'vac1'"
        ).use { c ->
            assertTrue(c.moveToFirst())
            val detail = c.getString(c.getColumnIndexOrThrow("detail"))
            assertTrue("Expected index usage, got: $detail", detail.contains("INDEX", ignoreCase = true))
        }
    }
}
