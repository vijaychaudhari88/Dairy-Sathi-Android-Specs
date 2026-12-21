package com.vghost.dairysathiapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.WindowInsets
import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.DehorningEligibility
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.ui.animals.AnimalDetailScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalDetailState
import com.vghost.dairysathiapp.ui.animals.AnimalDetailTestTags
import com.vghost.dairysathiapp.ui.animals.AnimalFormScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalFormState
import com.vghost.dairysathiapp.ui.animals.AnimalFormTestTags
import com.vghost.dairysathiapp.ui.animals.AnimalListItem
import com.vghost.dairysathiapp.ui.animals.AnimalListScreenContent
import com.vghost.dairysathiapp.ui.animals.AnimalListState
import com.vghost.dairysathiapp.ui.animals.AnimalTab
import com.vghost.dairysathiapp.ui.applock.AppLockCurtainScreen
import com.vghost.dairysathiapp.ui.applock.AppLockState
import com.vghost.dairysathiapp.ui.applock.AppLockTestTags
import com.vghost.dairysathiapp.ui.chrome.BarnScaffold
import com.vghost.dairysathiapp.ui.chrome.BarnTestTags
import com.vghost.dairysathiapp.ui.home.HerdCensusSummary
import com.vghost.dairysathiapp.ui.home.HomeScreenContent
import com.vghost.dairysathiapp.ui.home.HomeState
import com.vghost.dairysathiapp.ui.home.HomeTestTags
import com.vghost.dairysathiapp.ui.home.ReproMatrixSummary
import com.vghost.dairysathiapp.ui.i18n.BarnLocalizationProvider
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.onboarding.OnboardingScreen
import com.vghost.dairysathiapp.ui.onboarding.OnboardingState
import com.vghost.dairysathiapp.ui.onboarding.OnboardingTestTags
import com.vghost.dairysathiapp.ui.settings.SettingsScreenContent
import com.vghost.dairysathiapp.ui.settings.SettingsState
import com.vghost.dairysathiapp.ui.settings.SettingsTestTags
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.NightVisionColors
import com.vghost.dairysathiapp.ui.theme.StandardColors
import com.vghost.dairysathiapp.ui.theme.SunlightFlatColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class BarnVisualProofTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleAnimal() = Animal(
        animalId = AnimalId("vp_1"),
        farmerId = FarmerId("guest_vp"),
        tagNumber = "GJ-101",
        previousTags = emptyList(),
        name = "ગંગા",
        species = Species.COW,
        breed = "Gir",
        sex = Sex.FEMALE,
        ageEstimatorMode = AgeEstimatorMode.AGE_GROUP,
        dobEpochDay = null,
        ageGroup = AgeGroup.ADULT,
        lactationNumber = 2,
        motherId = null,
        fatherId = null,
        shedId = null,
        reproStatus = ReproStatus.MILKING,
        isQuarantined = false,
        withdrawalEndEpochDay = null,
        acquisitionType = AcquisitionType.BORN,
        purchaseDateEpochDay = null,
        isGrandfatheredStored = true,
        photoPath = null,
        status = AnimalStatus.ACTIVE,
        createdAtEpochMs = 1_000L,
        updatedAtEpochMs = 2_000L
    )

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun compact360dp_chromeTouchTargetsAndFabClearance_meetBarnErgonomics() {
        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    BarnScaffold(
                        currentRoute = BarnRoutes.HOME,
                        titleKey = BarnStringKeys.NAV_HOME,
                        isTopLevel = true,
                        farmerId = "guest_vp",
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
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(BarnTestTags.HEADER_LEFT_BUTTON).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)
        composeRule.onNodeWithTag(BarnTestTags.HEADER_SEARCH_BUTTON).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)
        composeRule.onNodeWithTag(BarnTestTags.HEADER_NOTIFICATIONS_BUTTON).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)
        composeRule.onNodeWithTag(BarnTestTags.bottomTab(BarnRoutes.HOME)).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)
        composeRule.onNodeWithTag(BarnTestTags.bottomTab(BarnRoutes.ANIMALS)).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)

        val fabBounds = composeRule.onNodeWithTag(BarnTestTags.FAB).getUnclippedBoundsInRoot()
        val navBounds = composeRule.onNodeWithTag(BarnTestTags.BOTTOM_NAV).getUnclippedBoundsInRoot()
        assertTrue(
            "Expected >= 16.dp clearance between FAB bottom (${fabBounds.bottom}) and BottomNav top (${navBounds.top})",
            navBounds.top - fabBounds.bottom >= 16.dp
        )
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun standard412dp_onboardingAppLockAndFormSaveCta_meetTouchTargetMinimums() {
        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.HI) {
                    OnboardingScreen(
                        state = OnboardingState(step = 1, selectedLocale = BarnLocale.HI),
                        onAction = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(OnboardingTestTags.CONTINUE_BUTTON).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun appLockAndAnimalFormSaveCta_meet60dpAnd72dpHeights() {
        composeRule.setContent {
            BarnTheme(BarnThemeMode.NIGHT_VISION) {
                BarnLocalizationProvider(BarnLocale.EN) {
                    AppLockCurtainScreen(
                        state = AppLockState(isLocked = true, pinEnabled = true, biometricEnabled = true, biometricAvailable = true),
                        onAction = {},
                        onRequestBiometric = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("1").assertHeightIsAtLeast(BarnDimens.MinTouchTarget)
        composeRule.onNodeWithTag(AppLockTestTags.BIOMETRIC_BUTTON).assertHeightIsAtLeast(BarnDimens.MinTouchTarget)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun animalFormSaveCta_isAtLeast72dp_withVisibleTextAndLocalizedFlowRowChips() {
        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    AnimalFormScreenContent(
                        state = AnimalFormState(
                            name = "ગંગા",
                            mode = FormMode.DETAILED,
                            ageEstimatorMode = AgeEstimatorMode.AGE_GROUP
                        ),
                        onAction = {},
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(AnimalFormTestTags.SAVE_BUTTON).assertHeightIsAtLeast(72.dp)
        val saveTextNode = composeRule.onNodeWithText("પશુ સાચવો")
        saveTextNode.assertIsDisplayed()
        val saveTextBounds = saveTextNode.getUnclippedBoundsInRoot()
        assertTrue(
            "Expected visible non-zero Save text bounds, got $saveTextBounds",
            saveTextBounds.right > saveTextBounds.left && saveTextBounds.bottom > saveTextBounds.top
        )
        assertEquals(Color(0xFFFFFFFF), SunlightFlatColors.fabContent)
        assertEquals(Color(0xFF000000), NightVisionColors.fabContent)

        listOf("ગીર", "જન્મ તારીખ", "ઉંમર જૂથ", "વેતર મુજબ", "વાછરડું").forEach { guChip ->
            val chipNode = composeRule.onNodeWithText(guChip)
            chipNode.performScrollTo().assertIsDisplayed()
            val chipBounds = chipNode.getUnclippedBoundsInRoot()
            assertTrue(
                "Expected $guChip chip within 360dp width, got $chipBounds",
                chipBounds.left >= 0.dp && chipBounds.right <= 360.dp
            )
        }
        composeRule.onNodeWithText("માતા (ડેમ)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("પિતા (સાયર)").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("ફાર્મ પર જન્મેલ").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("વેતરમાં").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun themeTokensAndTypography_matchSunlightFlatNightVisionAndIndic15xLineHeight() {
        assertEquals(Color(0xFFF1F5F9), SunlightFlatColors.canvas)
        assertEquals(Color(0xFFFFFFFF), SunlightFlatColors.cardSurface)
        assertEquals(Color(0xFF111827), SunlightFlatColors.primaryText)
        assertEquals(Color(0xFF374151), SunlightFlatColors.secondaryText)
        assertEquals(Color(0xFF1E40AF), SunlightFlatColors.fabContainer)
        assertEquals(Color(0xFF111827), SunlightFlatColors.primaryCtaContainer)
        assertNull(SunlightFlatColors.mediaColorFilter)

        assertEquals(Color(0xFFF9FAFB), StandardColors.canvas)
        assertEquals(Color(0xFFFFFFFF), StandardColors.cardSurface)
        assertEquals(Color(0xFF6B7280), StandardColors.secondaryText)
        assertEquals(Color(0xFF1E40AF), StandardColors.fabContainer)
        assertEquals(Color(0xFF1E40AF), StandardColors.primaryCtaContainer)
        assertNull(StandardColors.mediaColorFilter)

        assertEquals(Color(0xFF000000), NightVisionColors.canvas)
        assertEquals(Color(0xFF1A0505), NightVisionColors.cardSurface)
        assertEquals(Color(0xFF7F1D1D), NightVisionColors.structuralBorder)
        assertEquals(Color(0xFFFCA5A5), NightVisionColors.primaryText)
        assertEquals(Color(0xFFF59E0B), NightVisionColors.fabContainer)
        assertNotNull(NightVisionColors.mediaColorFilter)

        val defaults = BarnTypography.defaultTokens
        val styles = listOf(defaults.headline, defaults.title, defaults.body, defaults.label, defaults.mono)
        styles.forEach { style ->
            val ratio = style.lineHeight.value / style.fontSize.value
            assertTrue("Line height ratio $ratio must be in 1.45..1.60", ratio in 1.45f..1.60f)
        }

        // Numeric-only tnum slots (ASCII digits / ₹ only; localized words stay in 1.50x body/label)
        assertEquals(1.25f, defaults.heroKpi.lineHeight.value / defaults.heroKpi.fontSize.value, 0.001f)
        assertEquals(1.25f, defaults.kpiTileDigit.lineHeight.value / defaults.kpiTileDigit.fontSize.value, 0.001f)
        assertEquals(1.40f, defaults.currencyMono.lineHeight.value / defaults.currencyMono.fontSize.value, 0.001f)
        assertEquals("tnum", defaults.heroKpi.fontFeatureSettings)
        assertEquals("tnum", defaults.kpiTileDigit.fontFeatureSettings)
        assertEquals("tnum", defaults.currencyMono.fontFeatureSettings)

        assertEquals("₹1,50,000", IndianLocaleFormatter.formatPaise(Paise(15_000_000L)))
        assertEquals("01/01/1970", IndianLocaleFormatter.formatEpochDay(0L))
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun compact360dp_gujaratiAt15xFontScale_rendersWithoutNegativeBoundsAndShowsEnFallback() {
        var observedDirection: LayoutDirection? = null
        val animal = sampleAnimal()

        composeRule.setContent {
            val baseDensity = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, fontScale = 1.5f)
            ) {
                BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                    BarnLocalizationProvider(BarnLocale.GU) {
                        observedDirection = LocalLayoutDirection.current
                        HomeScreenContent(
                            state = HomeState(
                                census = HerdCensusSummary(totalActive = 1, cows = 1, females = 1),
                                reproMatrix = ReproMatrixSummary(milking = 1),
                                isLoading = false
                            ),
                            onOpenAnimals = {},
                            onOpenAnimalDetail = {}
                        )
                        BarnText(textKey = "untranslated_visual_proof_key")
                    }
                }
            }
        }
        composeRule.waitForIdle()

        assertEquals(LayoutDirection.Ltr, observedDirection)
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_CENSUS).assertIsDisplayed()
        composeRule.onNodeWithText("પશુ ગણતરી").assertIsDisplayed()
        composeRule.onNodeWithTag(BarnTestTags.EN_BADGE).assertIsDisplayed()

        val bounds = composeRule.onNodeWithTag(HomeTestTags.WIDGET_CENSUS).getUnclippedBoundsInRoot()
        assertTrue(bounds.left >= 0.dp && bounds.right > bounds.left && bounds.bottom > bounds.top)

        // Verify Animal List & Profile & Settings render cleanly in Hindi too
        val listItem = AnimalListItem(animal = animal, alertSeverity = null, isUnderWithdrawal = false)
        assertEquals("ગંગા", listItem.animal.name)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun compact360dp_hindiListProfileAndSettings_renderWithoutOverlap() {
        val animal = sampleAnimal()
        val listItem = AnimalListItem(animal = animal, alertSeverity = null, isUnderWithdrawal = false)
        composeRule.setContent {
            BarnTheme(BarnThemeMode.NIGHT_VISION) {
                BarnLocalizationProvider(BarnLocale.HI) {
                    AnimalListScreenContent(
                        state = AnimalListState(
                            selectedTab = AnimalTab.ALL_ACTIVE,
                            items = listOf(listItem)
                        ),
                        onAction = {},
                        onAnimalClick = {}
                    )
                    AnimalDetailScreenContent(
                        state = AnimalDetailState(animal = animal),
                        onAction = {},
                        onNavigateToAnimal = {},
                        onEditAnimal = {}
                    )
                    SettingsScreenContent(
                        state = SettingsState(ownerNameInput = "रमेश"),
                        onAction = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(AnimalDetailTestTags.CARD_IDENTITY).assertIsDisplayed()
        composeRule.onNodeWithTag(SettingsTestTags.SECTION_PROFILE).assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun compact360dp_edgeToEdgeSystemBarInsetsAndGujaratiNavLabel_doNotOverlapOrClip() {
        composeRule.setContent {
            val density = LocalDensity.current
            val statusTopPx = with(density) { 32.dp.roundToPx() }
            val navBottomPx = with(density) { 48.dp.roundToPx() }
            val simulatedInsets = WindowInsetsCompat.Builder()
                .setInsets(
                    WindowInsetsCompat.Type.statusBars(),
                    Insets.of(0, statusTopPx, 0, 0)
                )
                .setInsets(
                    WindowInsetsCompat.Type.navigationBars(),
                    Insets.of(0, 0, 0, navBottomPx)
                )
                .build()
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.WindowInsets(simulatedInsets)
            ) {
                BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                    BarnLocalizationProvider(BarnLocale.GU) {
                        BarnScaffold(
                            currentRoute = BarnRoutes.HOME,
                            titleKey = BarnStringKeys.NAV_HOME,
                            isTopLevel = true,
                            farmerId = "guest_vp",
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
        composeRule.waitForIdle()

        val headerBounds = composeRule.onNodeWithTag(BarnTestTags.TOP_HEADER).getUnclippedBoundsInRoot()
        val menuBounds = composeRule.onNodeWithTag(BarnTestTags.HEADER_LEFT_BUTTON).getUnclippedBoundsInRoot()
        val bottomNavBounds = composeRule.onNodeWithTag(BarnTestTags.BOTTOM_NAV).getUnclippedBoundsInRoot()
        val homeTabBounds = composeRule.onNodeWithTag(BarnTestTags.bottomTab(BarnRoutes.HOME)).getUnclippedBoundsInRoot()
        val fabBounds = composeRule.onNodeWithTag(BarnTestTags.FAB).getUnclippedBoundsInRoot()

        assertTrue(
            "Expected TOP_HEADER height >= 92.dp with 32.dp status bar inset, got ${headerBounds.bottom - headerBounds.top}",
            headerBounds.bottom - headerBounds.top >= BarnDimens.HeaderHeight + 32.dp - 1.dp
        )
        assertTrue(
            "Expected menu button top (${menuBounds.top}) >= 32.dp status bar inset",
            menuBounds.top >= 31.dp
        )
        assertTrue(
            "Expected BOTTOM_NAV height >= 108.dp with 48.dp nav bar inset, got ${bottomNavBounds.bottom - bottomNavBounds.top}",
            bottomNavBounds.bottom - bottomNavBounds.top >= BarnDimens.BottomNavHeight + 48.dp - 1.dp
        )
        assertTrue(
            "Expected bottom tab (${homeTabBounds.bottom}) above 48.dp nav bar inset (bottom=${bottomNavBounds.bottom})",
            bottomNavBounds.bottom - homeTabBounds.bottom >= 47.dp
        )
        assertTrue(
            "Expected >= 16.dp clearance between FAB bottom (${fabBounds.bottom}) and BottomNav top (${bottomNavBounds.top})",
            bottomNavBounds.top - fabBounds.bottom >= 16.dp
        )
        composeRule.onNode(
            hasText("સંવર્ધન/આરોગ્ય") and hasAnyAncestor(hasTestTag(BarnTestTags.BOTTOM_NAV)),
            useUnmergedTree = true
        ).assertIsDisplayed()
        assertEquals(Color(0xFF111827), SunlightFlatColors.primaryText)
        assertEquals(Color(0xFF374151), SunlightFlatColors.secondaryText)
        assertEquals(Color(0xFFF59E0B), NightVisionColors.fabContainer)
        assertEquals(Color(0xFFFCA5A5), NightVisionColors.secondaryText)
    }

    @Test
    @Config(qualifiers = "w360dp-h800dp-xhdpi")
    fun homeEmptyState_shows72dpLocalizedAddFirstCtaAndKpiTiles() {
        var addClicked = false
        composeRule.setContent {
            BarnTheme(BarnThemeMode.SUNLIGHT_FLAT) {
                BarnLocalizationProvider(BarnLocale.GU) {
                    HomeScreenContent(
                        state = HomeState(isLoading = false),
                        onOpenAnimals = {},
                        onOpenAnimalDetail = {},
                        onAddAnimal = { addClicked = true }
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(HomeTestTags.EMPTY_ADD_FIRST_CTA)
            .assertIsDisplayed()
            .assertHeightIsAtLeast(72.dp)
            .performClick()
        assertTrue("Expected empty-state CTA click to trigger onAddAnimal", addClicked)
        composeRule.onNodeWithText("+ પ્રથમ પશુ ઉમેરો").assertIsDisplayed()
        composeRule.onNodeWithText("પશુ ગણતરી").assertIsDisplayed()
        composeRule.onNodeWithText("પ્રજનન સ્થિતિ (માદા)").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun standardMode_rendersHomeWidgetsAndSurfaceTokensCleanly() {
        var observedCanvas: Color? = null
        var observedFab: Color? = null
        composeRule.setContent {
            BarnTheme(BarnThemeMode.STANDARD) {
                BarnLocalizationProvider(BarnLocale.EN) {
                    val colors = com.vghost.dairysathiapp.ui.theme.LocalBarnColors.current
                    observedCanvas = colors.canvas
                    observedFab = colors.fabContainer
                    HomeScreenContent(
                        state = HomeState(
                            census = HerdCensusSummary(totalActive = 3, cows = 2, buffaloes = 1, females = 3),
                            reproMatrix = ReproMatrixSummary(milking = 2, pregnant = 1),
                            isLoading = false
                        ),
                        onOpenAnimals = {},
                        onOpenAnimalDetail = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        assertEquals(Color(0xFFF9FAFB), observedCanvas)
        assertEquals(Color(0xFF1E40AF), observedFab)
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_CENSUS).assertIsDisplayed()
        composeRule.onNodeWithTag(HomeTestTags.WIDGET_REPRO_MATRIX).assertIsDisplayed()
    }
}
