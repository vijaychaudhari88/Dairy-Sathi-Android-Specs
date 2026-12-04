package com.vghost.dairysathiapp.ui

import android.app.Activity
import android.content.Context
import android.view.WindowManager
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.repository.RoomAppLockRepository
import com.vghost.dairysathiapp.data.repository.RoomOnboardingRepository
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.ui.applock.AppLockAction
import com.vghost.dairysathiapp.ui.applock.AppLockCurtainScreen
import com.vghost.dairysathiapp.ui.applock.AppLockTestTags
import com.vghost.dairysathiapp.ui.applock.AppLockViewModel
import com.vghost.dairysathiapp.ui.applock.AppLockWindowPolicy
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.onboarding.OnboardingAction
import com.vghost.dairysathiapp.ui.onboarding.OnboardingLaunchAction
import com.vghost.dairysathiapp.ui.onboarding.OnboardingScreen
import com.vghost.dairysathiapp.ui.onboarding.OnboardingTestTags
import com.vghost.dairysathiapp.ui.onboarding.OnboardingViewModel
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OnboardingAndAppLockTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var db: DairySathiDatabase
    private lateinit var onboardingRepo: RoomOnboardingRepository
    private lateinit var appLockRepo: RoomAppLockRepository
    private var nowMs: Long = 1_700_000_000_000L

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, DairySathiDatabase::class.java)
            .allowMainThreadQueries()
            .setQueryExecutor(Runnable::run)
            .setTransactionExecutor(Runnable::run)
            .build()
        onboardingRepo = RoomOnboardingRepository(db, clockMs = { nowMs })
        appLockRepo = RoomAppLockRepository(db, clockMs = { nowMs })
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun onboardingStep1_languageCardsAre60dpAndHotSwapUnder100ms() {
        val viewModel = OnboardingViewModel(onboardingRepo)

        composeRule.setContent {
            val state = viewModel.state.value
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(locale = state.selectedLocale) {
                    OnboardingScreen(
                        state = state,
                        onAction = viewModel::onAction
                    )
                }
            }
        }

        composeRule.onNodeWithTag(OnboardingTestTags.localeCard(BarnLocale.GU))
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(OnboardingTestTags.localeCard(BarnLocale.HI))
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(OnboardingTestTags.localeCard(BarnLocale.EN))
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)

        val startNs = System.nanoTime()
        composeRule.onNodeWithTag(OnboardingTestTags.localeCard(BarnLocale.HI)).performClick()
        composeRule.waitForIdle()
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000.0

        assertEquals(BarnLocale.HI, viewModel.state.value.selectedLocale)
        assertTrue("Expected <100ms locale hot-swap, got ${elapsedMs}ms", elapsedMs < 100.0)
    }

    @Test
    fun onboardingStep2_validatesOwnerNameAndDefaultsBlankFarmName() {
        val viewModel = OnboardingViewModel(onboardingRepo)

        composeRule.setContent {
            val state = viewModel.state.value
            BarnTheme {
                BarnLocalizationProvider(locale = state.selectedLocale) {
                    OnboardingScreen(
                        state = state,
                        onAction = viewModel::onAction
                    )
                }
            }
        }

        composeRule.onNodeWithTag(OnboardingTestTags.CONTINUE_BUTTON)
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        assertEquals(2, viewModel.state.value.step)

        composeRule.onNodeWithTag(OnboardingTestTags.CONTINUE_BUTTON).assertIsNotEnabled()
        composeRule.onNodeWithTag(OnboardingTestTags.OWNER_NAME_INPUT).performTextInput(" ")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(OnboardingTestTags.CONTINUE_BUTTON).assertIsNotEnabled()

        composeRule.onNodeWithTag(OnboardingTestTags.OWNER_NAME_INPUT).performTextInput("Ramesh")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(OnboardingTestTags.CONTINUE_BUTTON).assertIsEnabled()

        composeRule.onNodeWithTag(OnboardingTestTags.VILLAGE_INPUT).performTextInput("Anand")
        composeRule.onNodeWithTag(OnboardingTestTags.COOP_NAME_INPUT).performTextInput("Amul")
        composeRule.onNodeWithTag(OnboardingTestTags.CONTINUE_BUTTON)
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        assertEquals(3, viewModel.state.value.step)
        assertEquals("Ramesh's Farm", viewModel.state.value.resolvedFarmName)
    }

    @Test
    fun onboardingStep3_launchpadSpotlightAndAtomicRoomPersistence() = runBlocking {
        val viewModel = OnboardingViewModel(onboardingRepo)
        var launchedAction: OnboardingLaunchAction? = null

        composeRule.setContent {
            val state = viewModel.state.value
            BarnTheme {
                BarnLocalizationProvider(locale = state.selectedLocale) {
                    OnboardingScreen(
                        state = state,
                        onAction = { action ->
                            if (action is OnboardingAction.LaunchSelected) {
                                launchedAction = action.launchAction
                            }
                            viewModel.onAction(action)
                        }
                    )
                }
            }
        }

        viewModel.onAction(OnboardingAction.SelectLocale(BarnLocale.EN))
        viewModel.onAction(OnboardingAction.NextStep)
        viewModel.onAction(OnboardingAction.UpdateOwnerName("Kiran Patel"))
        viewModel.onAction(OnboardingAction.NextStep)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(OnboardingTestTags.LAUNCH_ADD_ANIMAL)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(OnboardingTestTags.LAUNCH_RESTORE_BACKUP)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)
        composeRule.onNodeWithTag(OnboardingTestTags.LAUNCH_SPOTLIGHT)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(60.dp)

        composeRule.onNodeWithTag(OnboardingTestTags.LAUNCH_SPOTLIGHT).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(OnboardingTestTags.SPOTLIGHT_OVERLAY).assertIsDisplayed()
        for (expectedStep in 1..4) {
            assertEquals(expectedStep, viewModel.state.value.spotlightStep)
            composeRule.onNodeWithTag(OnboardingTestTags.SPOTLIGHT_NEXT_BUTTON)
                .assertHeightIsAtLeast(60.dp)
                .performClick()
            composeRule.waitForIdle()
        }
        assertFalse(viewModel.state.value.showSpotlight)

        composeRule.onNodeWithTag(OnboardingTestTags.LAUNCH_ADD_ANIMAL).performClick()
        composeRule.waitForIdle()

        assertEquals(OnboardingLaunchAction.ADD_FIRST_ANIMAL, launchedAction)

        val prefs = db.preferencesDao().get()
        assertNotNull(prefs)
        assertTrue(prefs!!.onboardingCompleted)
        assertTrue(prefs.activeFarmerId.startsWith("guest_"))
        assertEquals("en-IN", prefs.localeCode)

        val farmer = db.farmerDao().getById(prefs.activeFarmerId)
        assertNotNull(farmer)
        assertEquals("Kiran Patel", farmer!!.ownerName)
        assertEquals("Kiran Patel's Farm", farmer.farmName)
    }

    @Test
    fun appLock_storesSaltedPinHashAndBlocksBiometricWithoutPin() = runBlocking {
        onboardingRepo.completeOnboarding(
            locale = BarnLocale.GU,
            ownerName = "Devabhai",
            farmName = "",
            village = "",
            coopName = ""
        )

        val enableBioWithoutPin = appLockRepo.setBiometricEnabled(true)
        assertTrue(enableBioWithoutPin.isFailure)
        assertFalse(db.preferencesDao().get()!!.biometricEnabled)

        val setPinResult = appLockRepo.configurePin("4829")
        assertTrue(setPinResult.isSuccess)

        val prefs = db.preferencesDao().get()!!
        assertNotNull(prefs.pinHash)
        assertNotNull(prefs.pinSalt)
        assertNotEquals("4829", prefs.pinHash)
        assertFalse(prefs.pinHash!!.contains("4829"))

        val enableBioWithPin = appLockRepo.setBiometricEnabled(true)
        assertTrue(enableBioWithPin.isSuccess)
        assertTrue(db.preferencesDao().get()!!.biometricEnabled)
    }

    @Test
    fun appLock_15MinBackgroundSurvivesRecreationAnd5FailuresLockoutBothPathsFor30s() = runBlocking {
        onboardingRepo.completeOnboarding(
            locale = BarnLocale.EN,
            ownerName = "Devabhai",
            farmName = "",
            village = "",
            coopName = ""
        )
        appLockRepo.configurePin("1357")
        appLockRepo.setBiometricEnabled(true)

        appLockRepo.onAppBackgrounded()
        nowMs += 14 * 60_000L
        appLockRepo.onAppForegrounded()
        assertFalse(db.preferencesDao().get()!!.isLocked)

        appLockRepo.onAppBackgrounded()
        nowMs += 15 * 60_000L
        appLockRepo.onAppForegrounded()
        assertTrue(db.preferencesDao().get()!!.isLocked)

        // Simulate process recreation with fresh repository + ViewModel
        val recreatedRepo = RoomAppLockRepository(db, clockMs = { nowMs })
        val viewModel = AppLockViewModel(recreatedRepo, biometricAvailable = true)
        assertTrue(viewModel.state.value.isLocked)

        composeRule.setContent {
            val state = viewModel.state.value
            BarnTheme {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    AppLockCurtainScreen(
                        state = state,
                        onAction = viewModel::onAction,
                        onRequestBiometric = { viewModel.onAction(AppLockAction.BiometricSucceeded) }
                    )
                }
            }
        }

        // Verify 60.dp numeric keypad buttons
        for (digit in 0..9) {
            composeRule.onNodeWithTag(AppLockTestTags.digitButton(digit))
                .assertIsDisplayed()
                .assertHeightIsAtLeast(60.dp)
        }

        // 5 consecutive failed PIN attempts
        repeat(5) {
            listOf(9, 9, 9, 9).forEach { digit ->
                composeRule.onNodeWithTag(AppLockTestTags.digitButton(digit)).performClick()
            }
            composeRule.waitForIdle()
        }

        val lockedPrefs = db.preferencesDao().get()!!
        assertEquals(5, lockedPrefs.failedPinAttempts)
        assertEquals(nowMs + 30_000L, lockedPrefs.lockoutUntilEpochMs)
        assertTrue(viewModel.state.value.lockoutRemainingSec > 0)

        // Both PIN and Biometric are blocked during 30s lockout
        listOf(1, 3, 5, 7).forEach { digit ->
            composeRule.onNodeWithTag(AppLockTestTags.digitButton(digit)).performClick()
        }
        viewModel.onAction(AppLockAction.BiometricSucceeded)
        composeRule.waitForIdle()
        assertTrue(viewModel.state.value.isLocked)
        composeRule.onNodeWithTag(AppLockTestTags.BIOMETRIC_BUTTON).assertIsNotEnabled()

        // Advance past 30s cooldown -> unlock succeeds
        nowMs += 31_000L
        viewModel.onAction(AppLockAction.RefreshLockState)
        composeRule.waitForIdle()
        listOf(1, 3, 5, 7).forEach { digit ->
            composeRule.onNodeWithTag(AppLockTestTags.digitButton(digit)).performClick()
        }
        composeRule.waitForIdle()
        assertFalse(viewModel.state.value.isLocked)
        assertFalse(db.preferencesDao().get()!!.isLocked)
        assertEquals(0, db.preferencesDao().get()!!.failedPinAttempts)
    }

    @Test
    fun appLock_appliesFlagSecureOnlyWhenPinLockEnabled() {
        val activity = Robolectric.buildActivity(Activity::class.java).create().get()

        AppLockWindowPolicy.applyRecentsPrivacy(activity, pinEnabled = false)
        assertEquals(0, activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE)

        AppLockWindowPolicy.applyRecentsPrivacy(activity, pinEnabled = true)
        assertNotEquals(0, activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE)
    }
}
