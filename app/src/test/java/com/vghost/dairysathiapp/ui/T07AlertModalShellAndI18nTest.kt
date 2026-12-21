package com.vghost.dairysathiapp.ui

import android.app.Application
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.vghost.dairysathiapp.domain.health.AlertDismissalGuard
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.ui.alerts.AlertDetailModal
import com.vghost.dairysathiapp.ui.alerts.AlertDetailPayload
import com.vghost.dairysathiapp.ui.alerts.AlertDetailTestTags
import com.vghost.dairysathiapp.ui.chrome.BarnNavigationDrawerContent
import com.vghost.dairysathiapp.ui.chrome.BarnSnackbarController
import com.vghost.dairysathiapp.ui.chrome.BarnSnackbarPriority
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.BreedingHealthSection
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class T07AlertModalShellAndI18nTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun alertDetailModal_hardLockedAlerts_hideDismissAndNeverCallDismissCallback() {
        var dismissCalls = 0
        var closeCalls = 0
        val payload = AlertDetailPayload(
            alertKey = "RETAINED_PLACENTA_18H",
            title = "Retained Placenta 18h",
            body = "Urgent veterinary attention required.",
            animalSex = Sex.FEMALE,
            priorityColorRole = "DANGER"
        )

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT, locale = BarnLocale.EN) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    AlertDetailModal(
                        payload = payload,
                        onCloseModal = { closeCalls++ },
                        onQuickAction = {},
                        onSnooze = {},
                        onDismissPermanently = { dismissCalls++ }
                    )
                }
            }
        }

        composeRule.onNodeWithTag(AlertDetailTestTags.MODAL_ROOT).assertIsDisplayed()
        composeRule.onNodeWithTag(AlertDetailTestTags.QUICK_ACTION).assertIsDisplayed()
        composeRule.onNodeWithTag(AlertDetailTestTags.DISMISS).assertDoesNotExist()
        composeRule.onNodeWithTag(AlertDetailTestTags.CLOSE).performClick()

        assertEquals(1, closeCalls)
        assertEquals(0, dismissCalls)
        assertFalse(AlertDismissalGuard.canDismissPermanently("RETAINED_PLACENTA_18H", Sex.FEMALE))
        assertFalse(AlertDismissalGuard.canDismissPermanently("ALERT_14", Sex.FEMALE))
        assertFalse(AlertDismissalGuard.canDismissPermanently("ALERT_7", Sex.FEMALE))
        assertFalse(AlertDismissalGuard.canDismissPermanently("ACTIVE_MILK_WITHDRAWAL", Sex.FEMALE))
    }

    @Test
    fun alertDetailModal_dismissibleAlert_allowsDismissWithCallback() {
        var dismissCalls = 0
        val payload = AlertDetailPayload(
            alertKey = "ALERT_6",
            title = "Vaccination Due",
            body = "FMD booster due this week.",
            animalSex = Sex.FEMALE,
            priorityColorRole = "CAUTION"
        )

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.NIGHT_VISION, locale = BarnLocale.GU) {
                BarnLocalizationProvider(locale = BarnLocale.GU) {
                    AlertDetailModal(
                        payload = payload,
                        onCloseModal = {},
                        onQuickAction = {},
                        onSnooze = {},
                        onDismissPermanently = { dismissCalls++ }
                    )
                }
            }
        }

        composeRule.onNodeWithTag(AlertDetailTestTags.DISMISS).assertIsDisplayed().performClick()
        assertEquals(1, dismissCalls)
        assertTrue(AlertDismissalGuard.canDismissPermanently("ALERT_6", Sex.FEMALE))
        assertTrue(AlertDismissalGuard.canDismissPermanently("ALERT_7", Sex.MALE))
    }

    @Test
    fun barnSnackbarController_infoDoesNotOverwriteActiveUndo() {
        val controller = BarnSnackbarController()
        controller.onShowStarted(BarnSnackbarPriority.UNDO)
        assertFalse(controller.canShow(BarnSnackbarPriority.INFO))
        assertTrue(controller.canShow(BarnSnackbarPriority.UNDO))
        controller.onDismissed()
        assertTrue(controller.canShow(BarnSnackbarPriority.INFO))
    }

    @Test
    fun drawer_closeButtonAndConditionalLockAppItem() {
        var closed = false
        var lockClicked = false
        var showLock by mutableStateOf(false)

        composeRule.setContent {
            BarnTheme(themeMode = BarnThemeMode.SUNLIGHT_FLAT, locale = BarnLocale.EN) {
                BarnLocalizationProvider(locale = BarnLocale.EN) {
                    BarnNavigationDrawerContent(
                        farmerId = "guest_1234",
                        ownerName = "Ramesh Patel",
                        farmSubtitle = "Anand Dairy",
                        isOffline = true,
                        currentRoute = BarnRoutes.HOME,
                        isAppLockEnabled = showLock,
                        onLockAppClick = { lockClicked = true },
                        onNavigate = {},
                        onClose = { closed = true }
                    )
                }
            }
        }

        composeRule.onNodeWithTag(BarnTestTags.DRAWER_CLOSE_BUTTON).assertIsDisplayed().performClick()
        assertTrue(closed)
        composeRule.onNodeWithTag(BarnTestTags.DRAWER_LOCK_APP_ITEM).assertDoesNotExist()

        showLock = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(BarnTestTags.DRAWER_LOCK_APP_ITEM).performScrollTo().assertIsDisplayed().performClick()
        assertTrue(lockClicked)
    }

    @Test
    fun breedingHealthSection_enumContainsRequiredInlineTargets() {
        val names = BreedingHealthSection.entries.map { it.name }.toSet()
        assertTrue(names.contains("HEAT"))
        assertTrue(names.contains("AI"))
        assertTrue(names.contains("PD"))
        assertTrue(names.contains("CALVING"))
        assertTrue(names.contains("VACCINATION"))
        assertTrue(names.contains("DEWORMING"))
        assertTrue(names.contains("DEHORNING"))
        assertTrue(names.contains("CLINICAL_TREATMENT"))
        assertTrue(names.contains("MASTITIS_MATRIX"))
    }

    @Test
    fun staticVectorDrawables_existInResDrawable() {
        val dir = File("src/main/res/drawable")
        val required = listOf(
            "ic_species_cow.xml",
            "ic_species_buffalo.xml",
            "ic_species_bull.xml",
            "ic_biosecurity.xml",
            "ic_ai_sparkle.xml"
        )
        required.forEach { fileName ->
            val file = File(dir, fileName)
            assertTrue("Missing drawable: ${file.path}", file.exists() && file.readText().contains("<vector"))
        }
    }

    @Test
    fun barnStrings_t07KeysResolveAcrossAllThreeLocalesWithAsciiDigits() {
        val keys = listOf(
            BarnStringKeys.ALERT_MODAL_CLOSE,
            BarnStringKeys.ALERT_MODAL_QUICK_ACTION,
            BarnStringKeys.ALERT_MODAL_SNOOZE_1D,
            BarnStringKeys.ALERT_MODAL_SNOOZE_3D,
            BarnStringKeys.ALERT_MODAL_SNOOZE_7D,
            BarnStringKeys.ALERT_MODAL_DISMISS,
            BarnStringKeys.ALERT_MODAL_LOCKED_REASON,
            BarnStringKeys.SNACKBAR_UNDO,
            BarnStringKeys.SNACKBAR_INFO_SAVED,
            BarnStringKeys.DRAWER_CLOSE,
            BarnStringKeys.DRAWER_LOCK_APP,
            BarnStringKeys.SETTINGS_DASHBOARD_TITLE,
            BarnStringKeys.PROFILE_QUICK_LOG_HEALTH
        )
        val indicDigitRegex = Regex("[૦-૯०-९]")
        BarnLocale.entries.forEach { locale ->
            keys.forEach { key ->
                val resolved = BarnStrings.resolve(key, locale)
                assertFalse("Missing key $key for $locale", resolved.isEnglishFallback || resolved.text.isBlank())
                assertFalse("Indic digit found in $key ($locale): ${resolved.text}", indicDigitRegex.containsMatchIn(resolved.text))
            }
        }
    }
}
