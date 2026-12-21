package com.vghost.dairysathiapp.data.preferences

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.DashboardViewMode
import com.vghost.dairysathiapp.domain.model.FabPosition
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FormMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DisplayPreferenceStoreDashboardTest {

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private lateinit var cache: FakeBarnDisplayCache
    private lateinit var store: DisplayPreferenceStore

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        cache = FakeBarnDisplayCache()
        store = DisplayPreferenceStore(
            db = db,
            displayCache = cache,
            initialSnapshot = BarnDisplaySnapshot(isCacheHydrated = true),
            ioDispatcher = Dispatchers.Unconfined
        )
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `dashboard and fab preference writes serialize through mutationVersion and persist in Room`() = runBlocking {
        val now = 1_700_000_000_000L
        db.farmerDao().upsert(FarmerEntity("f1", "Ramesh", "Gokul", "Anand", "Amul", now, now))
        db.preferencesDao().insertIfAbsent(UserPreferencesEntity(activeFarmerId = "f1"))

        val v0 = store.currentMutationVersion()
        assertTrue(store.updateDashboardViewMode(DashboardViewMode.COMPACT).isSuccess)
        assertTrue(store.updateFabPosition(FabPosition.LEFT).isSuccess)
        assertTrue(store.updateFabContextAwareness(false).isSuccess)
        assertTrue(store.updateDashboardAlertCount(9).isSuccess)
        assertTrue(store.updateShowFertilityPct(false).isSuccess)
        assertTrue(store.updateShowSpeciesIcons(false).isSuccess)

        assertTrue(store.currentMutationVersion() >= v0 + 6L)

        val entity = db.preferencesDao().get()!!
        assertEquals("COMPACT", entity.dashboardViewMode)
        assertEquals("LEFT", entity.fabPosition)
        assertEquals(false, entity.fabContextAwareness)
        assertEquals(9, entity.dashboardAlertCount)
        assertEquals(false, entity.showFertilityPct)
        assertEquals(false, entity.showSpeciesIcons)
    }

    @Test
    fun `reconcileFromDb surfaces restored preferences immediately`() = runBlocking {
        val now = 1_700_000_000_000L
        db.farmerDao().upsert(FarmerEntity("f1", "Ramesh", "Gokul", "Anand", "Amul", now, now))
        db.preferencesDao().insertIfAbsent(UserPreferencesEntity(activeFarmerId = "f1"))
        db.preferencesDao().updateDashboardViewMode("ANALYTICS_FOCUS")
        db.preferencesDao().updateFabPosition("LEFT")
        db.preferencesDao().updateDashboardAlertCount(10)

        val synced = store.reconcileFromDb()
        assertEquals(DashboardViewMode.ANALYTICS_FOCUS, synced.dashboardViewMode)
        assertEquals(FabPosition.LEFT, synced.fabPosition)
        assertEquals(10, synced.dashboardAlertCount)
        assertEquals(DashboardViewMode.ANALYTICS_FOCUS, store.snapshotFlow.value.dashboardViewMode)
    }

    private class FakeBarnDisplayCache : BarnDisplayCache {
        var snapshot = BarnDisplaySnapshot(isCacheHydrated = true)
        override suspend fun readSnapshot(): BarnDisplaySnapshot = snapshot
        override suspend fun writeSnapshot(snapshot: BarnDisplaySnapshot) { this.snapshot = snapshot }
        override suspend fun writeTheme(preference: BarnThemePreference) { snapshot = snapshot.copy(themePreference = preference) }
        override suspend fun writeLocale(locale: BarnLocale) { snapshot = snapshot.copy(locale = locale) }
        override suspend fun writeFabSize(fabSize: FabSize) { snapshot = snapshot.copy(fabSize = fabSize) }
        override suspend fun writeFormMode(formMode: FormMode) { snapshot = snapshot.copy(formMode = formMode) }
        override suspend fun writeOnboardingCompleted(completed: Boolean) { snapshot = snapshot.copy(onboardingCompleted = completed) }
    }
}
