package com.vghost.dairysathiapp.ui

import androidx.compose.ui.graphics.Color
import com.vghost.dairysathiapp.ui.chrome.BarnSnackbarController
import com.vghost.dairysathiapp.ui.chrome.BarnSnackbarPriority
import com.vghost.dairysathiapp.ui.chrome.quickActionGridColumns
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.MvpBottomNavDestinations
import com.vghost.dairysathiapp.ui.theme.NightVisionColors
import com.vghost.dairysathiapp.ui.theme.StandardColors
import com.vghost.dairysathiapp.ui.theme.SunlightFlatColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class T03ShellCleanupTest {

    @Test
    fun barnColors_haveShimmerTokensAndUnifiedScrim() {
        assertEquals(Color(0xFFE2E8F0), SunlightFlatColors.shimmerBase)
        assertEquals(Color(0xFFF1F5F9), SunlightFlatColors.shimmerHighlight)
        assertEquals(Color(0xFFE5E7EB), StandardColors.shimmerBase)
        assertEquals(Color(0xFFF3F4F6), StandardColors.shimmerHighlight)
        assertEquals(Color(0xFF1A0505), NightVisionColors.shimmerBase)
        assertEquals(Color(0xFF3B0A0A), NightVisionColors.shimmerHighlight)

        // Night vision shimmer has low green/blue channels (no glare)
        assertTrue(NightVisionColors.shimmerBase.green < 0.05f)
        assertTrue(NightVisionColors.shimmerBase.blue < 0.05f)
        assertTrue(NightVisionColors.shimmerHighlight.green < 0.05f)
        assertTrue(NightVisionColors.shimmerHighlight.blue < 0.05f)

        val expectedScrim = Color.Black.copy(alpha = 0.80f)
        assertEquals(expectedScrim, SunlightFlatColors.modalScrim)
        assertEquals(expectedScrim, StandardColors.modalScrim)
        assertEquals(expectedScrim, NightVisionColors.modalScrim)
    }

    @Test
    fun mvpBottomNav_hasFourTabs_andBreedingHealthIsNotStub() {
        assertEquals(4, MvpBottomNavDestinations.size)
        val breedingHealth = MvpBottomNavDestinations.first { it.route == BarnRoutes.BREEDING_HEALTH }
        assertFalse(breedingHealth.isReadOnlyStub)
    }

    @Test
    fun quickActionGridColumns_respectsWidthAndFontScale() {
        assertEquals(4, quickActionGridColumns(widthDp = 640, fontScale = 1.0f))
        assertEquals(4, quickActionGridColumns(widthDp = 800, fontScale = 1.8f))
        assertEquals(2, quickActionGridColumns(widthDp = 360, fontScale = 1.8f))
        assertEquals(2, quickActionGridColumns(widthDp = 399, fontScale = 2.0f))
        assertEquals(3, quickActionGridColumns(widthDp = 360, fontScale = 1.0f))
        assertEquals(3, quickActionGridColumns(widthDp = 412, fontScale = 1.8f))
        assertEquals(3, quickActionGridColumns(widthDp = 412, fontScale = 1.5f))
    }

    @Test
    fun snackbarController_dropsInfoWhileUndoActive_andAllowsInfoAfterDismiss() {
        val controller = BarnSnackbarController()
        assertTrue(controller.canShow(BarnSnackbarPriority.UNDO))
        controller.onShowStarted(BarnSnackbarPriority.UNDO)
        assertTrue(controller.activeIsUndo)

        // Incoming INFO must not overwrite active UNDO
        assertFalse(controller.canShow(BarnSnackbarPriority.INFO))

        // After UNDO ends, INFO is allowed again
        controller.onDismissed()
        assertFalse(controller.activeIsUndo)
        assertTrue(controller.canShow(BarnSnackbarPriority.INFO))
    }
}
