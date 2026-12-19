package com.vghost.dairysathiapp.ui

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.backup.LocalBackupManager
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import com.vghost.dairysathiapp.data.preferences.BarnDisplayCache
import com.vghost.dairysathiapp.data.preferences.BarnDisplaySnapshot
import com.vghost.dairysathiapp.data.preferences.DisplayPreferenceStore
import com.vghost.dairysathiapp.data.repository.RoomAppLockRepository
import com.vghost.dairysathiapp.data.repository.RoomOnboardingRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.theme.ThemeScheduleResolver
import com.vghost.dairysathiapp.ui.home.HerdCensusSummary
import com.vghost.dairysathiapp.ui.home.HomeScreenContent
import com.vghost.dairysathiapp.ui.home.HomeState
import com.vghost.dairysathiapp.ui.home.ReproMatrixSummary
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.settings.SettingsAction
import com.vghost.dairysathiapp.ui.settings.SettingsViewModel
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnTypography
import com.vghost.dairysathiapp.ui.theme.barnTypographyTokens
import com.vghost.dairysathiapp.resolveEffectiveLocale
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
class Phase4FixTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private val farmerId = FarmerId("phase4_farmer")

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        runBlocking {
            val now = System.currentTimeMillis()
            db.farmerDao().upsert(
                FarmerEntity(
                    farmerId = farmerId.value,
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
                    activeFarmerId = farmerId.value,
                    themeMode = BarnThemePreference.SUNLIGHT_FLAT.name,
                    localeCode = BarnLocale.GU.tag,
                    fabSize = FabSize.NORMAL.name,
                    formMode = FormMode.QUICK.name,
                    onboardingCompleted = true
                )
            )
        }
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun barnTypographyGettersReadLocalBarnTypography() {
        val customTokens = barnTypographyTokens(
            sansFamily = FontFamily.Cursive,
            monoFamily = FontFamily.Cursive
        )
        var monoFamily: FontFamily? = null
        var bodyFamily: FontFamily? = null
        var labelFamily: FontFamily? = null
        var titleFamily: FontFamily? = null
        var headlineFamily: FontFamily? = null

        composeRule.setContent {
            CompositionLocalProvider(LocalBarnTypography provides customTokens) {
                monoFamily = BarnTypography.mono.fontFamily
                bodyFamily = BarnTypography.body.fontFamily
                labelFamily = BarnTypography.label.fontFamily
                titleFamily = BarnTypography.title.fontFamily
                headlineFamily = BarnTypography.headline.fontFamily
            }
        }
        composeRule.waitForIdle()

        assertEquals(FontFamily.Cursive, monoFamily)
        assertEquals(FontFamily.Cursive, bodyFamily)
        assertEquals(FontFamily.Cursive, labelFamily)
        assertEquals(FontFamily.Cursive, titleFamily)
        assertEquals(FontFamily.Cursive, headlineFamily)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun homeScreenStacksKpisSingleColumnAt18xOnCompact360dp() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 1.8f)) {
                BarnTheme(BarnThemeMode.SUNLIGHT_FLAT, BarnLocale.GU) {
                    BarnLocalizationProvider(BarnLocale.GU) {
                        HomeScreenContent(
                            state = HomeState(
                                census = HerdCensusSummary(
                                    totalActive = 12,
                                    cows = 7,
                                    buffaloes = 5,
                                    females = 10,
                                    males = 2,
                                    dehorningEligibleCalves = 1
                                ),
                                reproMatrix = ReproMatrixSummary(
                                    inHeat = 1,
                                    bredAi = 2,
                                    pregnant = 3,
                                    milking = 4,
                                    dry = 1
                                ),
                                isLoading = false
                            ),
                            onOpenAnimals = {},
                            onOpenAnimalDetail = {}
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        val totalLabel = BarnStrings.resolve(BarnStringKeys.HOME_KPI_TOTAL_ACTIVE, BarnLocale.GU).text
        val cowsLabel = BarnStrings.resolve(BarnStringKeys.HOME_KPI_COWS, BarnLocale.GU).text
        val buffLabel = BarnStrings.resolve(BarnStringKeys.HOME_KPI_BUFFALOES, BarnLocale.GU).text

        val totalBounds = composeRule.onNodeWithText(totalLabel, useUnmergedTree = true).performScrollTo().getUnclippedBoundsInRoot()
        val cowsBounds = composeRule.onNodeWithText(cowsLabel, useUnmergedTree = true).performScrollTo().getUnclippedBoundsInRoot()
        val buffBounds = composeRule.onNodeWithText(buffLabel, useUnmergedTree = true).performScrollTo().getUnclippedBoundsInRoot()

        assertTrue(
            "Expected cows below total at 1.8x on w360dp (total=$totalBounds, cows=$cowsBounds)",
            cowsBounds.top >= totalBounds.bottom
        )
        assertTrue(
            "Expected buffaloes below cows at 1.8x on w360dp (cows=$cowsBounds, buff=$buffBounds)",
            buffBounds.top >= cowsBounds.bottom
        )
    }

    @Test
    fun settingsViewModelUsesDisplayStoreClockForAutoSchedule() {
        val systemResolved = ThemeScheduleResolver.resolve(
            BarnThemePreference.AUTO_SCHEDULE,
            Clock.systemDefaultZone()
        )
        val oppositeInstant = if (systemResolved == BarnThemeMode.NIGHT_VISION) {
            Instant.parse("2026-12-19T12:00:00Z")
        } else {
            Instant.parse("2026-12-19T04:30:00Z")
        }
        val fixedClock = Clock.fixed(oppositeInstant, ZoneOffset.UTC)
        val expectedMode = ThemeScheduleResolver.resolve(BarnThemePreference.AUTO_SCHEDULE, fixedClock)

        val store = DisplayPreferenceStore(
            db = db,
            displayCache = FakeBarnDisplayCache(),
            initialSnapshot = BarnDisplaySnapshot(isCacheHydrated = true),
            clock = fixedClock
        )
        val backupManager = LocalBackupManager(
            db = db,
            backupsRootDir = File(context.cacheDir, "p4_backups_${System.nanoTime()}"),
            photosRootDir = File(context.cacheDir, "p4_photos_${System.nanoTime()}")
        )
        val vm = SettingsViewModel(
            farmerId = farmerId,
            onboardingRepo = RoomOnboardingRepository(db),
            shedRepo = RoomShedRepository(db),
            appLockRepo = RoomAppLockRepository(db),
            backupManager = backupManager,
            db = db,
            displayStore = store
        )

        vm.onAction(SettingsAction.SetTheme(BarnThemePreference.AUTO_SCHEDULE))
        assertEquals(expectedMode, vm.state.value.activeResolvedTheme)
        vm.close()
    }

    @Test
    fun displayPreferenceStoreIgnoresStaleRoomEmissionsForLocaleFabAndFormMode() = runBlocking {
        val store = DisplayPreferenceStore(
            db = db,
            displayCache = FakeBarnDisplayCache(),
            initialSnapshot = BarnDisplaySnapshot(
                themePreference = BarnThemePreference.SUNLIGHT_FLAT,
                locale = BarnLocale.GU,
                fabSize = FabSize.NORMAL,
                formMode = FormMode.QUICK,
                onboardingCompleted = true,
                isCacheHydrated = true
            )
        )
        val staleVersion = store.currentMutationVersion()
        assertTrue(store.updateLocale(BarnLocale.EN).isSuccess)
        assertTrue(store.updateFabSize(FabSize.LARGE).isSuccess)
        assertTrue(store.updateFormMode(FormMode.DETAILED).isSuccess)

        val staleEntity = UserPreferencesEntity(
            activeFarmerId = farmerId.value,
            themeMode = BarnThemePreference.SUNLIGHT_FLAT.name,
            localeCode = BarnLocale.GU.tag,
            fabSize = FabSize.NORMAL.name,
            formMode = FormMode.QUICK.name,
            onboardingCompleted = true
        )
        store.reconcileFromObserved(staleEntity, observedAtVersion = staleVersion)

        val snapshot = store.snapshotFlow.value
        assertEquals(BarnLocale.EN, snapshot.locale)
        assertEquals(FabSize.LARGE, snapshot.fabSize)
        assertEquals(FormMode.DETAILED, snapshot.formMode)
    }

    @Test
    fun resolveEffectiveLocalePrefersSnapshotAndFallsBackBeforeHydration() {
        val unhydrated = BarnDisplaySnapshot(locale = BarnLocale.GU, isCacheHydrated = false)
        assertEquals(
            BarnLocale.HI,
            resolveEffectiveLocale(unhydrated, hasDbPreferences = false, onboardingSelectedLocale = BarnLocale.HI)
        )
        assertEquals(
            BarnLocale.GU,
            resolveEffectiveLocale(unhydrated, hasDbPreferences = true, onboardingSelectedLocale = BarnLocale.HI)
        )
        val hydrated = BarnDisplaySnapshot(locale = BarnLocale.EN, isCacheHydrated = true)
        assertEquals(
            BarnLocale.EN,
            resolveEffectiveLocale(hydrated, hasDbPreferences = false, onboardingSelectedLocale = BarnLocale.HI)
        )
    }

    private class FakeBarnDisplayCache : BarnDisplayCache {
        private var current = BarnDisplaySnapshot(isCacheHydrated = true)
        override suspend fun readSnapshot(): BarnDisplaySnapshot = current
        override suspend fun writeSnapshot(snapshot: BarnDisplaySnapshot) {
            current = snapshot
        }
        override suspend fun writeTheme(preference: BarnThemePreference) {
            current = current.copy(themePreference = preference, isCacheHydrated = true)
        }
        override suspend fun writeLocale(locale: BarnLocale) {
            current = current.copy(locale = locale, isCacheHydrated = true)
        }
        override suspend fun writeFabSize(fabSize: FabSize) {
            current = current.copy(fabSize = fabSize, isCacheHydrated = true)
        }
        override suspend fun writeFormMode(formMode: FormMode) {
            current = current.copy(formMode = formMode, isCacheHydrated = true)
        }
        override suspend fun writeOnboardingCompleted(completed: Boolean) {
            current = current.copy(onboardingCompleted = completed, isCacheHydrated = true)
        }
    }
}
