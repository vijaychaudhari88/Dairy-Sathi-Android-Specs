package com.vghost.dairysathiapp.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AnimalEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AnimalDaoMultiTenantIsolationTest {

    private lateinit var db: DairySathiDatabase
    private val farmerA = "farmer-a"
    private val farmerB = "farmer-b"
    private val animalBId = "animal-b-1"
    private val nowMs = 1_700_000_000_000L

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private suspend fun seedFarmersAndAnimalB() {
        db.farmerDao().upsert(
            FarmerEntity(
                farmerId = farmerA,
                ownerName = "Ramesh",
                farmName = "Farm A",
                village = "Anand",
                coopName = "Amul",
                createdAt = nowMs,
                updatedAt = nowMs
            )
        )
        db.farmerDao().upsert(
            FarmerEntity(
                farmerId = farmerB,
                ownerName = "Suresh",
                farmName = "Farm B",
                village = "Anand",
                coopName = "Amul",
                createdAt = nowMs,
                updatedAt = nowMs
            )
        )
        db.animalDao().insert(
            AnimalEntity(
                animalId = animalBId,
                farmerId = farmerB,
                tagNumber = "TAG-B1",
                name = "Kaveri",
                species = Species.COW.name,
                breed = "GIR",
                sex = Sex.FEMALE.name,
                dobEpochDay = null,
                ageEstimatorMode = "EXACT_DOB",
                ageGroup = "COW",
                lactationNumber = 1,
                motherId = null,
                fatherId = null,
                shedId = null,
                acquisitionType = "BORN_ON_FARM",
                purchaseDateEpochDay = null,
                photoPath = null,
                reproStatus = "OPEN",
                status = AnimalStatus.ACTIVE.name,
                withdrawalEndEpochDay = null,
                createdAt = nowMs,
                updatedAt = nowMs
            )
        )
    }

    @Test
    fun getById_and_observeById_blockCrossTenantReads() {
        runTest {
            seedFarmersAndAnimalB()

            assertNull(db.animalDao().getById(farmerA, animalBId))
            assertNull(db.animalDao().observeById(farmerA, animalBId).first())

            assertNotNull(db.animalDao().getById(farmerB, animalBId))
            assertNotNull(db.animalDao().observeById(farmerB, animalBId).first())
        }
    }

    @Test
    fun updateStatus_restoreActive_replaceTagFields_blockCrossTenantWrites() {
        runTest {
            seedFarmersAndAnimalB()

            db.animalDao().updateStatus(farmerA, animalBId, AnimalStatus.TRASHED.name, nowMs + 10L)
            assertEquals(AnimalStatus.ACTIVE.name, db.animalDao().getById(farmerB, animalBId)!!.status)

            db.animalDao().restoreActive(farmerA, animalBId, "HijackedName", nowMs + 20L)
            assertEquals("Kaveri", db.animalDao().getById(farmerB, animalBId)!!.name)

            db.animalDao().replaceTagFields(
                farmerId = farmerA,
                animalId = animalBId,
                newTag = "TAG-EVIL",
                previousTagsJson = "[\"TAG-B1\"]",
                previousTagsSearch = "TAG-B1",
                phoneticTokens = "evil",
                updatedAt = nowMs + 30L
            )
            assertEquals("TAG-B1", db.animalDao().getById(farmerB, animalBId)!!.tagNumber)

            // Matching tenant writes succeed
            db.animalDao().updateStatus(farmerB, animalBId, AnimalStatus.TRASHED.name, nowMs + 40L)
            assertEquals(AnimalStatus.TRASHED.name, db.animalDao().getById(farmerB, animalBId)!!.status)

            db.animalDao().restoreActive(farmerB, animalBId, "Kaveri Restored", nowMs + 50L)
            val restored = db.animalDao().getById(farmerB, animalBId)!!
            assertEquals(AnimalStatus.ACTIVE.name, restored.status)
            assertEquals("Kaveri Restored", restored.name)

            db.animalDao().replaceTagFields(
                farmerId = farmerB,
                animalId = animalBId,
                newTag = "TAG-B2",
                previousTagsJson = "[\"TAG-B1\"]",
                previousTagsSearch = "TAG-B1",
                phoneticTokens = "b2",
                updatedAt = nowMs + 60L
            )
            assertEquals("TAG-B2", db.animalDao().getById(farmerB, animalBId)!!.tagNumber)
        }
    }
}
