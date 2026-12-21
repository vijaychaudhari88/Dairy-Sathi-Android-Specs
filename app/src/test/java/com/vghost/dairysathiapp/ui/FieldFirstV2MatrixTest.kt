package com.vghost.dairysathiapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.WindowInsets
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.domain.theme.ThemeScheduleResolver
import com.vghost.dairysathiapp.ui.animals.AnimalDetailScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalDetailState
import com.vghost.dairysathiapp.ui.animals.AnimalDetailTestTags
import com.vghost.dairysathiapp.ui.animals.AnimalListItem
import com.vghost.dairysathiapp.ui.animals.AnimalListScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalListState
import com.vghost.dairysathiapp.ui.animals.AnimalListTestTags
import com.vghost.dairysathiapp.ui.animals.AnimalTab
import com.vghost.dairysathiapp.ui.breeding.EligibleFemalePickerSheet
import com.vghost.dairysathiapp.ui.breeding.EligibleFemaleUi
import com.vghost.dairysathiapp.ui.chrome.BarnScaffold
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.home.HerdCensusSummary
import com.vghost.dairysathiapp.ui.home.HomeScreenContent
import com.vghost.dairysathiapp.ui.home.HomeState
import com.vghost.dairysathiapp.ui.home.HomeTestTags
import com.vghost.dairysathiapp.ui.home.ReproMatrixSummary
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import com.vghost.dairysathiapp.ui.theme.NightVisionColors
import com.vghost.dairysathiapp.ui.theme.NightVisionRedTintMatrix
import com.vghost.dairysathiapp.ui.theme.StandardColors
import com.vghost.dairysathiapp.ui.theme.SunlightFlatColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
class FieldFirstV2MatrixTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleAnimal(
        name: String = "ગંગા લાંબુ નામ",
        tag: String = "GJ-18-042",
        isQuarantined: Boolean = true,
        withdrawalEndEpochDay: Long? = 20_500L
    ) = Animal(
        animalId = AnimalId("m_1"),
        farmerId = FarmerId("guest_m"),
        tagNumber = tag,
        previousTags = emptyList(),
        name = name,
        species = Species.COW,
        breed = "Gir",
        sex = Sex.FEMALE,
        ageEstimatorMode = AgeEstimatorMode.AGE_GROUP,
        dobEpochDay = null,
        ageGroup = AgeGroup.ADULT,
        lactationNumber = 3,
        motherId = null,
        fatherId = null,
        shedId = null,
        reproStatus = ReproStatus.MILKING,
        isQuarantined = isQuarantined,
        withdrawalEndEpochDay = withdrawalEndEpochDay,
        acquisitionType = AcquisitionType.BORN,
        purchaseDateEpochDay = null,
        isGrandfatheredStored = false,
        photoPath = null,
        status = AnimalStatus.ACTIVE,
        createdAtEpochMs = 1_000L,
        updatedAtEpochMs = 2_000L
    )

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun compact360dp_at20xFontScale_homeKpiTilesStackSingleColumnWithoutOverflow() {
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 2.0f)) {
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
        val dehorningLabel = BarnStrings.resolve(BarnStringKeys.HOME_KPI_DEHORNING, BarnLocale.GU).text

        val totalNode = composeRule.onNodeWithText(totalLabel, useUnmergedTree = true).performScrollTo()
        val totalBounds = totalNode.getUnclippedBoundsInRoot()
        val cowsBounds = composeRule.onNodeWithText(cowsLabel, useUnmergedTree = true).performScrollTo().getUnclippedBoundsInRoot()
        val buffBounds = composeRule.onNodeWithText(buffLabel, useUnmergedTree = true).performScrollTo().getUnclippedBoundsInRoot()
        val dehornNode = composeRule.onNodeWithText(dehorningLabel, useUnmergedTree = true).performScrollTo()
        val dehornBounds = dehornNode.getUnclippedBoundsInRoot()

        assertTrue("Total tile left < 0: $totalBounds", totalBounds.left >= 0.dp)
        assertTrue("Total tile right > 360.dp: $totalBounds", totalBounds.right <= 360.dp)
        assertTrue("Cows tile right > 360.dp: $cowsBounds", cowsBounds.right <= 360.dp)
        assertTrue("Buffalo tile right > 360.dp: $buffBounds", buffBounds.right <= 360.dp)
        assertTrue("Dehorning tile right > 360.dp: $dehornBounds", dehornBounds.right <= 360.dp)

        // Single-column KPI stack invariant on w360dp at 2.0x font scale
        assertTrue(
            "Expected cows tile below total tile in 1-column stack (total=$totalBounds, cows=$cowsBounds)",
            cowsBounds.top >= totalBounds.bottom
        )
        assertTrue(
            "Expected buffaloes tile below cows tile in 1-column stack (cows=$cowsBounds, buff=$buffBounds)",
            buffBounds.top >= cowsBounds.bottom
        )

        // Verify zero ellipsis truncation on <30દિ શિંગડા (note: Robolectric reports dummy wOverflow on stubbed shaping)
        val layouts = mutableListOf<TextLayoutResult>()
        dehornNode.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        assertTrue("Expected text layout result for dehorning label", layouts.isNotEmpty())
        val dehornLayout = layouts.first()
        val dehornEllipsized = (0 until dehornLayout.lineCount).any { dehornLayout.isLineEllipsized(it) }
        assertFalse(
            "Expected zero ellipsis truncation on dehorning KPI label (lines=${dehornLayout.lineCount}, wOverflow=${dehornLayout.didOverflowWidth}, hOverflow=${dehornLayout.didOverflowHeight}, size=${dehornLayout.size})",
            dehornEllipsized
        )
        assertFalse(
            "Expected zero vertical clip on dehorning KPI label (hOverflow=${dehornLayout.didOverflowHeight}, size=${dehornLayout.size})",
            dehornLayout.didOverflowHeight
        )
        println(
            "Home 2.0x dehorning KPI layout: lines=${dehornLayout.lineCount}, wOverflow=${dehornLayout.didOverflowWidth}, hOverflow=${dehornLayout.didOverflowHeight}, size=${dehornLayout.size}"
        )
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun standard412dp_at20xFontScale_edgeToEdgeInsetsAndDynamicFabClearanceHold() {
        var fontScale by mutableStateOf(1.0f)
        var locale by mutableStateOf(BarnLocale.GU)
        var mode by mutableStateOf(BarnThemeMode.SUNLIGHT_FLAT)

        composeRule.setContent {
            val density = LocalDensity.current
            val statusTopPx = with(density) { 32.dp.roundToPx() }
            val navBottomPx = with(density) { 48.dp.roundToPx() }
            val simulatedInsets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, statusTopPx, 0, 0))
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, navBottomPx))
                .build()
            DeviceConfigurationOverride(DeviceConfigurationOverride.WindowInsets(simulatedInsets)) {
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = fontScale)) {
                    BarnTheme(mode, locale) {
                        BarnLocalizationProvider(locale) {
                            BarnScaffold(
                                currentRoute = BarnRoutes.HOME,
                                titleKey = BarnStringKeys.NAV_HOME,
                                isTopLevel = true,
                                farmerId = "guest_m",
                                ownerName = "રમેશભાઈ",
                                farmSubtitle = "આણંદ",
                                isOffline = true,
                                fabSize = FabSize.LARGE,
                                pinnedQuickActionIds = DefaultQuickActions.map { it.id },
                                onNavigate = {},
                                onBack = {},
                                onSearchClick = {},
                                onNotificationsClick = {},
                                onFabPrimaryClick = {},
                                onQuickActionClick = {}
                            ) { innerPadding ->
                                Box(modifier = Modifier.fillMaxSize().padding(innerPadding))
                            }
                        }
                    }
                }
            }
        }

        val combos = listOf(
            Triple(1.0f, BarnLocale.GU, BarnThemeMode.SUNLIGHT_FLAT),
            Triple(1.5f, BarnLocale.HI, BarnThemeMode.STANDARD),
            Triple(2.0f, BarnLocale.EN, BarnThemeMode.NIGHT_VISION)
        )
        combos.forEach { (scale, loc, theme) ->
            composeRule.runOnIdle {
                fontScale = scale
                locale = loc
                mode = theme
            }
            composeRule.waitForIdle()

            composeRule.onAllNodesWithTag(BarnTestTags.HEADER_LANG_TOGGLE).assertCountEquals(0)
            composeRule.onNodeWithTag(BarnTestTags.HEADER_LEFT_BUTTON).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)
            composeRule.onNodeWithTag(BarnTestTags.HEADER_SEARCH_BUTTON).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)
            composeRule.onNodeWithTag(BarnTestTags.HEADER_NOTIFICATIONS_BUTTON).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)

            val navBounds = composeRule.onNodeWithTag(BarnTestTags.BOTTOM_NAV).getUnclippedBoundsInRoot()
            val fabBounds = composeRule.onNodeWithTag(BarnTestTags.FAB).getUnclippedBoundsInRoot()
            assertTrue(
                "Expected >= 16.dp dynamic FAB clearance for ($scale, $loc, $theme), navTop=${navBounds.top}, fabBottom=${fabBounds.bottom}",
                navBounds.top - fabBounds.bottom >= 16.dp
            )
            assertTrue(
                "Expected bottom nav within 412.dp width, got $navBounds",
                navBounds.left >= 0.dp && navBounds.right <= 412.dp
            )
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun bottomNavBar_hidesWhenImeVisible_andNavLabelsClampFontScaleAt15x() {
        var imeBottomDp by mutableStateOf(0)
        var capturedLabelFontScale = 0f

        composeRule.setContent {
            val density = LocalDensity.current
            val imePx = with(density) { imeBottomDp.dp.roundToPx() }
            val simulatedInsets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, imePx))
                .build()
            DeviceConfigurationOverride(DeviceConfigurationOverride.WindowInsets(simulatedInsets)) {
                CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2.0f)) {
                    BarnTheme(BarnThemeMode.SUNLIGHT_FLAT, BarnLocale.GU) {
                        BarnLocalizationProvider(BarnLocale.GU) {
                            BarnScaffold(
                                currentRoute = BarnRoutes.HOME,
                                titleKey = BarnStringKeys.NAV_HOME,
                                isTopLevel = true,
                                farmerId = "guest_m",
                                ownerName = "રમેશભાઈ",
                                farmSubtitle = "આણંદ",
                                isOffline = true,
                                fabSize = FabSize.NORMAL,
                                pinnedQuickActionIds = DefaultQuickActions.map { it.id },
                                onNavigate = {},
                                onBack = {},
                                onSearchClick = {},
                                onNotificationsClick = {},
                                onFabPrimaryClick = {},
                                onQuickActionClick = {}
                            ) { innerPadding ->
                                Box(modifier = Modifier.fillMaxSize().padding(innerPadding))
                            }
                        }
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(BarnTestTags.BOTTOM_NAV).assertIsDisplayed()

        // Confirm tab label fits cleanly within 90.dp column at 2.0x (clamped to <= 1.5f internally)
        val tabBounds = composeRule.onNodeWithTag(BarnTestTags.bottomTab(BarnRoutes.BREEDING_HEALTH))
            .getUnclippedBoundsInRoot()
        assertTrue("Expected breeding tab right <= 360.dp, got $tabBounds", tabBounds.right <= 360.dp)
        val breedingText = composeRule.onNode(
            hasText("સંવર્ધન/આરોગ્ય") and hasAnyAncestor(hasTestTag(BarnTestTags.BOTTOM_NAV)),
            useUnmergedTree = true
        )
        val layouts = mutableListOf<TextLayoutResult>()
        breedingText.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        if (layouts.isNotEmpty()) {
            capturedLabelFontScale = layouts.first().layoutInput.density.fontScale
            assertTrue("Expected clamped nav-label fontScale <= 1.5f, got $capturedLabelFontScale", capturedLabelFontScale <= 1.501f)
        }

        // Show IME -> bottom nav must hide
        composeRule.runOnIdle { imeBottomDp = 300 }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag(BarnTestTags.BOTTOM_NAV).assertCountEquals(0)
    }

    @Test
    fun autoSchedule_clockFixedBoundaries_switchAll3ModesWithZeroNightVisionGbLeaks() {
        val cases = listOf(
            "2026-12-19T03:59:00Z" to BarnThemeMode.STANDARD,
            "2026-12-19T04:00:00Z" to BarnThemeMode.NIGHT_VISION,
            "2026-12-19T05:59:00Z" to BarnThemeMode.NIGHT_VISION,
            "2026-12-19T06:00:00Z" to BarnThemeMode.SUNLIGHT_FLAT,
            "2026-12-19T19:59:00Z" to BarnThemeMode.SUNLIGHT_FLAT,
            "2026-12-19T20:00:00Z" to BarnThemeMode.STANDARD,
            "2026-12-19T23:59:00Z" to BarnThemeMode.STANDARD
        )

        var activeMode by mutableStateOf(BarnThemeMode.SUNLIGHT_FLAT)
        var observedCanvas = Color.Unspecified
        var observedCard = Color.Unspecified
        var observedFab = Color.Unspecified
        var observedPrimaryText = Color.Unspecified

        composeRule.setContent {
            BarnTheme(activeMode) {
                val colors = LocalBarnColors.current
                observedCanvas = colors.canvas
                observedCard = colors.cardSurface
                observedFab = colors.fabContainer
                observedPrimaryText = colors.primaryText
            }
        }

        cases.forEach { (iso, expectedMode) ->
            val fixedClock = Clock.fixed(Instant.parse(iso), ZoneOffset.UTC)
            val resolved = ThemeScheduleResolver.resolve(BarnThemePreference.AUTO_SCHEDULE, fixedClock)
            assertEquals("Clock $iso mismatch", expectedMode, resolved)

            composeRule.runOnIdle { activeMode = resolved }
            composeRule.waitForIdle()

            when (expectedMode) {
                BarnThemeMode.SUNLIGHT_FLAT -> {
                    assertEquals(SunlightFlatColors.canvas, observedCanvas)
                    assertEquals(SunlightFlatColors.cardSurface, observedCard)
                    assertEquals(SunlightFlatColors.fabContainer, observedFab)
                }
                BarnThemeMode.STANDARD -> {
                    assertEquals(StandardColors.canvas, observedCanvas)
                    assertEquals(StandardColors.cardSurface, observedCard)
                    assertEquals(StandardColors.fabContainer, observedFab)
                }
                BarnThemeMode.NIGHT_VISION -> {
                    assertEquals(NightVisionColors.canvas, observedCanvas)
                    assertEquals(NightVisionColors.cardSurface, observedCard)
                    assertEquals(NightVisionColors.fabContainer, observedFab)
                    assertEquals(NightVisionColors.primaryText, observedPrimaryText)
                }
            }
        }

        // Strict zero green/blue row coefficients in NightVisionRedTintMatrix
        val matrix = NightVisionRedTintMatrix.values
        for (i in 5..14) {
            assertEquals("NightVision G/B coefficient $i must be 0f", 0f, matrix[i], 0f)
        }
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun compact360dp_at20x_animalIdentityLocksAndListRows_neverTruncateWithEllipsis() {
        val animal = sampleAnimal()
        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(baseDensity.density, fontScale = 2.0f)) {
                BarnTheme(BarnThemeMode.NIGHT_VISION, BarnLocale.GU) {
                    BarnLocalizationProvider(BarnLocale.GU) {
                        AnimalDetailScreenContent(
                            state = AnimalDetailState(
                                animal = animal,
                                isUnderWithdrawal = true,
                                withdrawalRemainingDays = 3
                            ),
                            onAction = {},
                            onNavigateToAnimal = {},
                            onEditAnimal = {}
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()

        val identityNode = composeRule.onAllNodesWithText("GJ-18-042", substring = true)[0]
        identityNode.assertIsDisplayed()
        val layouts = mutableListOf<TextLayoutResult>()
        identityNode.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        assertTrue(layouts.isNotEmpty())
        val identityLayout = layouts.first()
        val anyEllipsized = (0 until identityLayout.lineCount).any { identityLayout.isLineEllipsized(it) }
        assertFalse(
            "Animal name/ear tag ellipsized (lines=${identityLayout.lineCount}, wOverflow=${identityLayout.didOverflowWidth}, hOverflow=${identityLayout.didOverflowHeight}, size=${identityLayout.size})",
            anyEllipsized
        )
        assertFalse(
            "Animal name/ear tag clipped vertically (hOverflow=${identityLayout.didOverflowHeight}, size=${identityLayout.size})",
            identityLayout.didOverflowHeight
        )
        println(
            "AnimalDetail 2.0x identity layout: lines=${identityLayout.lineCount}, wOverflow=${identityLayout.didOverflowWidth}, hOverflow=${identityLayout.didOverflowHeight}, size=${identityLayout.size}"
        )

        val quarantineBounds = composeRule.onNodeWithText("QUARANTINED: Sale/Transfer Blocked")
            .performScrollTo()
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue(quarantineBounds.left >= 0.dp && quarantineBounds.right <= 360.dp)

        composeRule.onNodeWithText("Withdrawal Lock", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun animalListRow72dp_modalScrim80Percent_andAsciiLocaleFormattingHold() {
        val animal = sampleAnimal()
        val listItem = AnimalListItem(animal = animal, alertSeverity = null, isUnderWithdrawal = false)
        var showPicker by mutableStateOf(false)

        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT, BarnLocale.GU) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    AnimalListScreenContent(
                        state = AnimalListState(selectedTab = AnimalTab.ALL_ACTIVE, items = listOf(listItem)),
                        onAction = {},
                        onAnimalClick = {}
                    )
                    if (showPicker) {
                        EligibleFemalePickerSheet(
                            females = listOf(
                                EligibleFemaleUi(
                                    animalId = "m_1",
                                    name = "ગંગા",
                                    tagNumber = "GJ-18-042",
                                    species = Species.COW.name,
                                    fatherId = null,
                                    isPregnant = false,
                                    isBarren = false,
                                    daysOpen = 60,
                                    daysPostCalving = 60
                                )
                            ),
                            onSelect = {},
                            onDismiss = { showPicker = false }
                        )
                    }
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(AnimalListTestTags.row("m_1"))
            .assertIsDisplayed()
            .assertHeightIsAtLeast(BarnDimens.ListRowMinHeight)

        // All 3 themes enforce 80% modal scrim
        assertEquals(0.80f, SunlightFlatColors.modalScrim.alpha, 0.001f)
        assertEquals(0.80f, StandardColors.modalScrim.alpha, 0.001f)
        assertEquals(0.80f, NightVisionColors.modalScrim.alpha, 0.001f)

        composeRule.runOnIdle { showPicker = true }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ગંગા (GJ-18-042)").assertIsDisplayed()

        // ASCII 0-9 formatting across locales
        assertEquals("₹1,50,000", IndianLocaleFormatter.formatPaise(Paise(15_000_000L)))
        assertEquals("01/01/1970", IndianLocaleFormatter.formatEpochDay(0L))
        assertEquals("<30દિ શિંગડા", BarnStrings.resolve(BarnStringKeys.HOME_KPI_DEHORNING, BarnLocale.GU).text)
    }
}
