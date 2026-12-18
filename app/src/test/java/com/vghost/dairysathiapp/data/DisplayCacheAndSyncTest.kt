package com.vghost.dairysathiapp.data

import android.content.Context
import android.content.Intent
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import com.vghost.dairysathiapp.data.preferences.BarnDisplaySnapshot
import com.vghost.dairysathiapp.data.preferences.DataStoreBarnDisplayCache
import com.vghost.dairysathiapp.data.preferences.DisplayCacheSynchronizer
import com.vghost.dairysathiapp.data.preferences.DisplayPreferenceStore
import com.vghost.dairysathiapp.data.preferences.ThemeClockLifecycleObserver
import com.vghost.dairysathiapp.data.repository.RoomAppLockRepository
import com.vghost.dairysathiapp.data.repository.RoomOnboardingRepository
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.theme.ThemeScheduleResolver
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Clock
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
class DisplayCacheAndSyncTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private val istZone = ZoneId.of("Asia/Kolkata")

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun newCache(fileName: String = "barn_display_cache.preferences_pb"): Pair<File, DataStoreBarnDisplayCache> {
        val pbFile = File(tempFolder.root, fileName)
        val dataStore = PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
        ) { pbFile }
        return pbFile to DataStoreBarnDisplayCache(dataStore)
    }

    private fun fixedClock(hour: Int, minute: Int): Clock =
        Clock.fixed(ZonedDateTime.of(2026, 12, 18, hour, minute, 0, 0, istZone).toInstant(), istZone)

    private suspend fun seedFarmerAndPrefs(
        themeMode: String = "SUNLIGHT_FLAT",
        localeCode: String = "gu-IN",
        pinHash: String? = null,
        pinSalt: String? = null,
        failedPinAttempts: Int = 0,
        lockoutUntilEpochMs: Long? = null,
        biometricEnabled: Boolean = false,
        backupRetentionCount: Int = 5,
        driveBackupEnabled: Boolean = false,
        onboardingCompleted: Boolean = true
    ) {
        val now = 1_700_000_000_000L
        db.farmerDao().upsert(
            FarmerEntity(
                farmerId = "guest_farmer_1",
                ownerName = "Rameshbhai",
                farmName = "Patel Dairy",
                village = "Anand",
                coopName = "Amul",
                createdAt = now,
                updatedAt = now
            )
        )
        db.preferencesDao().insertIfAbsent(
            UserPreferencesEntity(
                prefId = 1,
                activeFarmerId = "guest_farmer_1",
                localeCode = localeCode,
                themeMode = themeMode,
                pinHash = pinHash,
                pinSalt = pinSalt,
                failedPinAttempts = failedPinAttempts,
                lockoutUntilEpochMs = lockoutUntilEpochMs,
                biometricEnabled = biometricEnabled,
                backupRetentionCount = backupRetentionCount,
                driveBackupEnabled = driveBackupEnabled,
                onboardingCompleted = onboardingCompleted
            )
        )
    }

    @Test
    fun corruptDataStoreFile_triggersCorruptionHandlerAndFallsBackToAutoSchedule() = runBlocking {
        val pbFile = File(tempFolder.root, "corrupt_cache.preferences_pb")
        pbFile.writeBytes(byteArrayOf(0x7F, 0x13, 0x00, 0x42, 0x7E))

        val dataStore = PreferenceDataStoreFactory.create(
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
        ) { pbFile }
        val cache = DataStoreBarnDisplayCache(dataStore)

        val snapshot = cache.readSnapshot()
        assertEquals(BarnThemePreference.AUTO_SCHEDULE, snapshot.themePreference)
        assertFalse(snapshot.isCacheHydrated)
        assertFalse(snapshot.onboardingCompleted)
        assertEquals(
            BarnThemeMode.NIGHT_VISION,
            ThemeScheduleResolver.resolve(snapshot.themePreference, fixedClock(hour = 4, minute = 30))
        )
    }

    @Test
    fun coldEmptyCacheAt0430Am_resolvesAutoScheduleToNightVisionSynchronously() = runBlocking {
        val (_, cache) = newCache("cold_0430.preferences_pb")
        val initialSnapshot = cache.readSnapshot()
        val store = DisplayPreferenceStore(
            db = db,
            displayCache = cache,
            initialSnapshot = initialSnapshot,
            clock = fixedClock(hour = 4, minute = 30)
        )
        assertEquals(BarnThemePreference.AUTO_SCHEDULE, store.snapshotFlow.value.themePreference)
        assertEquals(BarnThemeMode.NIGHT_VISION, store.activeThemeFlow.value)
        assertFalse(store.snapshotFlow.value.isCacheHydrated)
    }

    @Test
    fun prePopulatedDisplayCache_resolvesNightVisionAndOnboardingHoldSynchronouslyOnFrame1() = runBlocking {
        val (_, cache) = newCache("warm_boot.preferences_pb")
        cache.writeSnapshot(
            BarnDisplaySnapshot(
                themePreference = BarnThemePreference.NIGHT_VISION,
                locale = BarnLocale.HI,
                fabSize = FabSize.LARGE,
                formMode = FormMode.DETAILED,
                onboardingCompleted = true,
                isCacheHydrated = true
            )
        )

        val bootSnapshot = cache.readSnapshot()
        val store = DisplayPreferenceStore(
            db = db,
            displayCache = cache,
            initialSnapshot = bootSnapshot,
            clock = fixedClock(hour = 12, minute = 0)
        )

        assertTrue(store.snapshotFlow.value.isCacheHydrated)
        assertTrue(store.snapshotFlow.value.onboardingCompleted)
        assertEquals(BarnLocale.HI, store.snapshotFlow.value.locale)
        assertEquals(FabSize.LARGE, store.snapshotFlow.value.fabSize)
        assertEquals(FormMode.DETAILED, store.snapshotFlow.value.formMode)
        assertEquals(BarnThemeMode.NIGHT_VISION, store.activeThemeFlow.value)
    }

    @Test
    fun columnScopedDaoUpdates_preservePinHashLockoutAndSiblingColumns() = runBlocking {
        seedFarmerAndPrefs(
            themeMode = "SUNLIGHT_FLAT",
            localeCode = "gu-IN",
            pinHash = "hash_abc",
            pinSalt = "salt_xyz",
            failedPinAttempts = 3,
            lockoutUntilEpochMs = 9_999_999L,
            biometricEnabled = true,
            backupRetentionCount = 8,
            driveBackupEnabled = true,
            onboardingCompleted = true
        )
        val (_, cache) = newCache("scoped_dao.preferences_pb")
        val store = DisplayPreferenceStore(
            db = db,
            displayCache = cache,
            initialSnapshot = BarnDisplaySnapshot(),
            clock = fixedClock(hour = 12, minute = 0)
        )
        val onboardingRepo = RoomOnboardingRepository(db)
        val appLockRepo = RoomAppLockRepository(db, clockMs = { 5_000L })

        assertTrue(store.updateThemePreference(BarnThemePreference.STANDARD).isSuccess)
        assertTrue(store.updateFabSize(FabSize.LARGE).isSuccess)
        onboardingRepo.updateLocale(BarnLocale.HI)
        appLockRepo.onAppBackgrounded()

        val prefs = db.preferencesDao().get()!!
        assertEquals("STANDARD", prefs.themeMode)
        assertEquals("LARGE", prefs.fabSize)
        assertEquals("hi-IN", prefs.localeCode)
        assertEquals("hash_abc", prefs.pinHash)
        assertEquals("salt_xyz", prefs.pinSalt)
        assertEquals(3, prefs.failedPinAttempts)
        assertEquals(9_999_999L, prefs.lockoutUntilEpochMs)
        assertEquals(5_000L, prefs.lastBackgroundedEpochMs)
        assertTrue(prefs.biometricEnabled)
        assertEquals(8, prefs.backupRetentionCount)
        assertTrue(prefs.driveBackupEnabled)
        assertTrue(prefs.onboardingCompleted)
    }

    @Test
    fun staleRoomEmission_doesNotRevertOptimisticStateBehindMutationVersion() = runBlocking {
        seedFarmerAndPrefs(themeMode = "SUNLIGHT_FLAT")
        val (_, cache) = newCache("stale_emission.preferences_pb")
        val store = DisplayPreferenceStore(
            db = db,
            displayCache = cache,
            initialSnapshot = BarnDisplaySnapshot(
                themePreference = BarnThemePreference.SUNLIGHT_FLAT,
                isCacheHydrated = true
            ),
            clock = fixedClock(hour = 12, minute = 0)
        )

        val versionBeforeMutation = store.currentMutationVersion()
        assertTrue(store.updateThemePreference(BarnThemePreference.NIGHT_VISION).isSuccess)

        val staleRow = db.preferencesDao().get()!!.copy(themeMode = "SUNLIGHT_FLAT")
        store.reconcileFromObserved(staleRow, observedAtVersion = versionBeforeMutation)

        assertEquals(BarnThemePreference.NIGHT_VISION, store.snapshotFlow.value.themePreference)
        assertEquals(BarnThemeMode.NIGHT_VISION, store.activeThemeFlow.value)
    }

    @Test
    fun sqliteExceptionDuringUpdate_rollsBackInMemoryStateEmitsErrorAndLeavesCacheAndPinIntact() = runBlocking {
        seedFarmerAndPrefs(
            themeMode = "SUNLIGHT_FLAT",
            localeCode = "en-IN",
            pinHash = "keepHash",
            lockoutUntilEpochMs = 123_456L
        )
        val (_, cache) = newCache("sqlite_rollback.preferences_pb")
        cache.writeSnapshot(
            BarnDisplaySnapshot(
                themePreference = BarnThemePreference.SUNLIGHT_FLAT,
                locale = BarnLocale.EN,
                onboardingCompleted = true,
                isCacheHydrated = true
            )
        )
        val initialSnapshot = cache.readSnapshot()
        val store = DisplayPreferenceStore(
            db = db,
            displayCache = cache,
            initialSnapshot = initialSnapshot,
            clock = fixedClock(hour = 12, minute = 0)
        )

        db.openHelper.writableDatabase.execSQL(
            """
            CREATE TRIGGER fail_theme_update BEFORE UPDATE OF theme_mode ON user_preferences
            BEGIN
                SELECT RAISE(ABORT, 'simulated sqlite write failure');
            END;
            """.trimIndent()
        )

        val deferredError = async { store.errors.first() }
        val result = store.updateThemePreference(BarnThemePreference.NIGHT_VISION)
        val capturedError = deferredError.await()

        assertTrue(result.isFailure)
        assertTrue(capturedError.message.orEmpty().contains("simulated sqlite write failure"))
        assertEquals(BarnThemePreference.SUNLIGHT_FLAT, store.snapshotFlow.value.themePreference)
        assertEquals(BarnThemeMode.SUNLIGHT_FLAT, store.activeThemeFlow.value)
        assertEquals(BarnThemePreference.SUNLIGHT_FLAT, cache.readSnapshot().themePreference)

        val prefs = db.preferencesDao().get()!!
        assertEquals("SUNLIGHT_FLAT", prefs.themeMode)
        assertEquals("en-IN", prefs.localeCode)
        assertEquals("keepHash", prefs.pinHash)
        assertEquals(123_456L, prefs.lockoutUntilEpochMs)
    }

    @Test
    fun reconcileFromDb_overwritesCacheWhenRoomWinsAfterUpgradeOrDbMutation() = runBlocking {
        seedFarmerAndPrefs(themeMode = "SUNLIGHT_FLAT", localeCode = "en-IN", onboardingCompleted = true)
        val (_, cache) = newCache("reconcile_wins.preferences_pb")
        cache.writeSnapshot(
            BarnDisplaySnapshot(
                themePreference = BarnThemePreference.SUNLIGHT_FLAT,
                locale = BarnLocale.EN,
                fabSize = FabSize.NORMAL,
                formMode = FormMode.QUICK,
                onboardingCompleted = false,
                isCacheHydrated = true
            )
        )

        val store = DisplayPreferenceStore(
            db = db,
            displayCache = cache,
            initialSnapshot = cache.readSnapshot(),
            clock = fixedClock(hour = 12, minute = 0)
        )
        db.preferencesDao().updateThemeMode("NIGHT_VISION")
        db.preferencesDao().updateLocaleCode("gu-IN")
        db.preferencesDao().updateFabSize("LARGE")
        db.preferencesDao().updateFormMode("DETAILED")

        val synced = DisplayCacheSynchronizer(db, cache, store).reconcileFromDb()
        val persisted = cache.readSnapshot()

        assertEquals(BarnThemePreference.NIGHT_VISION, synced.themePreference)
        assertEquals(BarnLocale.GU, synced.locale)
        assertEquals(FabSize.LARGE, synced.fabSize)
        assertEquals(FormMode.DETAILED, synced.formMode)
        assertTrue(synced.onboardingCompleted)
        assertEquals(synced, persisted)
        assertEquals(BarnThemeMode.NIGHT_VISION, store.activeThemeFlow.value)
    }

    @Test
    fun themeClockLifecycleObserver_registersAndUnregistersReceiversSymmetrically() {
        var refreshes = 0
        val appContext = context.applicationContext as android.app.Application
        val owner = object : LifecycleOwner {
            val registry = LifecycleRegistry(this)
            override val lifecycle: Lifecycle get() = registry
        }
        val observer = ThemeClockLifecycleObserver(appContext) { refreshes++ }
        owner.lifecycle.addObserver(observer)

        val shadowApp = shadowOf(appContext)
        val beforeCount = shadowApp.registeredReceivers.size

        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        assertEquals(beforeCount + 1, shadowApp.registeredReceivers.size)
        assertEquals(0, refreshes)

        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        assertEquals(1, refreshes)

        val registered = shadowApp.registeredReceivers.last().broadcastReceiver
        registered.onReceive(appContext, Intent(Intent.ACTION_TIME_CHANGED))
        registered.onReceive(appContext, Intent(Intent.ACTION_TIMEZONE_CHANGED))
        assertEquals(3, refreshes)

        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        owner.registry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        assertEquals(beforeCount, shadowApp.registeredReceivers.size)
    }
}
