package com.vghost.dairysathiapp.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

object BarnDimens {
    // Progressive 4.dp spacing scale
    val Space4 = 4.dp
    val Space8 = 8.dp
    val Space12 = 12.dp
    val Space16 = 16.dp
    val Space20 = 20.dp
    val Space24 = 24.dp
    val Space32 = 32.dp
    val Space48 = 48.dp
    val Space64 = 64.dp

    // Ergonomic & gloved-hand touch targets
    val MinTouchTarget = 60.dp
    val PrimaryCtaHeight = 72.dp
    val ListRowMinHeight = 72.dp
    val QuickActionCardMinHeight = 80.dp
    val InteractiveGap = 16.dp

    // Chrome dimensions
    val HeaderHeight = 60.dp
    val HeaderHorizontalBuffer = 16.dp
    val BottomNavHeight = 60.dp
    val DrawerWidth = 280.dp
    val DrawerTabletWidth = 320.dp
    val FabNormal = 56.dp
    val FabLarge = 64.dp
    val FabBottomClearance = 16.dp
    val FabBarClearance = 16.dp

    // Borders, corners & flat elevation invariant
    val StructuralBorder = 2.dp
    val CardBorder = 1.dp
    val DividerBorder = 1.dp
    val CardRadius = 12.dp
    val HeroCardRadius = 16.dp
    val ChipRadius = 8.dp
    val NavPillRadius = 12.dp
    val ZeroElevation = 0.dp
}

val LocalBarnDimens = staticCompositionLocalOf { BarnDimens }
