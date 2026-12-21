package com.vghost.dairysathiapp.ui.chrome

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.BottomNavDestination
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.navigation.FormOrSettingsRoutes
import com.vghost.dairysathiapp.ui.navigation.FullScreenFormRoutes
import com.vghost.dairysathiapp.ui.navigation.MvpBottomNavDestinations
import com.vghost.dairysathiapp.ui.navigation.QuickActionItem
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import com.vghost.dairysathiapp.ui.theme.LocalBarnTypography
import kotlinx.coroutines.launch
import kotlin.math.min

object BarnTestTags {
    const val TOP_HEADER = "barn_top_header"
    const val HEADER_LEFT_BUTTON = "barn_header_left_btn"
    const val HEADER_SEARCH_BUTTON = "barn_header_search_btn"
    const val HEADER_NOTIFICATIONS_BUTTON = "barn_header_notifications_btn"
    const val HEADER_LANG_TOGGLE = "barn_header_lang_toggle"
    const val BOTTOM_NAV = "barn_bottom_nav"
    const val DRAWER_SHEET = "barn_drawer_sheet"
    const val DRAWER_CLOSE_BUTTON = "DRAWER_CLOSE_BUTTON"
    const val DRAWER_LOCK_APP_ITEM = "DRAWER_LOCK_APP_ITEM"
    const val DRAWER_FOOTER = "barn_drawer_footer"
    const val DRAWER_THEME_TOGGLE_ROW = "barn_drawer_theme_toggle_row"
    const val QUICK_ACTIONS_THEME_TOGGLE_ROW = "barn_quick_actions_theme_toggle_row"
    const val SNACKBAR_HOST = "barn_snackbar_host"
    const val FAB = "barn_fab"
    const val QUICK_ACTIONS_SHEET = "barn_quick_actions_sheet"
    const val EN_BADGE = "barn_en_fallback_badge"

    fun bottomTab(route: String) = "barn_bottom_tab_$route"
    fun drawerItem(route: String) = "barn_drawer_item_$route"
    fun quickActionCard(id: String) = "barn_quick_action_card_$id"
    fun drawerThemeChip(pref: BarnThemePreference) = "barn_drawer_theme_chip_${pref.name}"
    fun sheetThemeChip(pref: BarnThemePreference) = "barn_sheet_theme_chip_${pref.name}"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QuickThemeToggleRow(
    selectedPreference: BarnThemePreference,
    onSelect: (BarnThemePreference) -> Unit,
    chipTag: (BarnThemePreference) -> String,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val typography = LocalBarnTypography.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val locale = LocalBarnLocale.current

    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
        verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8)
    ) {
        BarnThemePreference.entries.forEach { pref ->
            val selected = pref == selectedPreference
            val labelText = BarnStrings.resolve(BarnStrings.themeShortKey(pref), locale).text
            Surface(
                shape = RoundedCornerShape(BarnDimens.ChipRadius),
                color = if (selected) colors.primaryCtaContainer else colors.cardSurface,
                contentColor = if (selected) colors.primaryCtaContent else colors.primaryText,
                border = BorderStroke(
                    width = if (selected || colors.isNightVision) BarnDimens.StructuralBorder else BarnDimens.CardBorder,
                    color = if (selected || colors.isNightVision) colors.structuralBorder else colors.cardBorder
                ),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .heightIn(min = BarnDimens.MinTouchTarget)
                    .testTag(chipTag(pref))
                    .clickable {
                        BarnHaptics.perform(context, haptic, BarnHapticPattern.TAP)
                        onSelect(pref)
                    }
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = BarnDimens.Space12, vertical = BarnDimens.Space8),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selected) "✓ $labelText" else labelText,
                        style = typography.chipLabel.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                        ),
                        color = if (selected) colors.primaryCtaContent else colors.primaryText,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

internal fun resolveAppVersionName(context: Context): String = runCatching {
    val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(0L)
        )
    } else {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(context.packageName, 0)
    }
    pkgInfo.versionName?.takeIf { it.isNotBlank() } ?: "1.0"
}.getOrDefault("1.0")

@Composable
fun BarnTopHeader(
    titleKey: String,
    isTopLevel: Boolean,
    onNavClick: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val locale = LocalBarnLocale.current
    val navContentDesc = BarnStrings.resolve(
        if (isTopLevel) BarnStringKeys.ACTION_MENU else BarnStringKeys.ACTION_BACK,
        locale
    ).text
    val searchDesc = BarnStrings.resolve(BarnStringKeys.ACTION_SEARCH, locale).text
    val notificationsDesc = BarnStrings.resolve(BarnStringKeys.ACTION_NOTIFICATIONS, locale).text

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(BarnTestTags.TOP_HEADER),
        color = colors.cardSurface,
        shadowElevation = BarnDimens.ZeroElevation
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .heightIn(min = BarnDimens.HeaderHeight)
                    .padding(horizontal = BarnDimens.HeaderHorizontalBuffer),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(BarnDimens.MinTouchTarget)
                        .testTag(BarnTestTags.HEADER_LEFT_BUTTON)
                        .clickable(onClick = onNavClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isTopLevel) Icons.Default.Menu else Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = navContentDesc,
                        tint = colors.primaryText
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BarnText(
                        textKey = titleKey,
                        style = LocalBarnTypography.current.title,
                        color = colors.primaryText,
                        maxLines = 2
                    )
                }

                // Max 2 right slots: Search + Notifications. Language toggle is strictly isolated.
                Box(
                    modifier = Modifier
                        .size(BarnDimens.MinTouchTarget)
                        .testTag(BarnTestTags.HEADER_SEARCH_BUTTON)
                        .clickable(onClick = onSearchClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = searchDesc,
                        tint = colors.primaryText
                    )
                }

                Box(
                    modifier = Modifier
                        .size(BarnDimens.MinTouchTarget)
                        .testTag(BarnTestTags.HEADER_NOTIFICATIONS_BUTTON)
                        .clickable(onClick = onNotificationsClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = notificationsDesc,
                        tint = colors.primaryText
                    )
                }
            }
            HorizontalDivider(
                thickness = BarnDimens.DividerBorder,
                color = colors.dividerBorder
            )
        }
    }
}

@Composable
fun BarnBottomNavBar(
    destinations: List<BottomNavDestination>,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    hiddenRoutes: Set<String> = FullScreenFormRoutes,
    isMediaViewerOpen: Boolean = false
) {
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    if (isImeVisible || currentRoute in hiddenRoutes || isMediaViewerOpen) return

    val colors = LocalBarnColors.current
    val typography = LocalBarnTypography.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val locale = LocalBarnLocale.current
    val activeTabColor = colors.selectedPillContent
    val inactiveTabColor = colors.secondaryText
    val clampedLabelDensity = remember(density.density, density.fontScale) {
        Density(density = density.density, fontScale = min(density.fontScale, 1.5f))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(BarnTestTags.BOTTOM_NAV),
        color = colors.cardSurface,
        shadowElevation = BarnDimens.ZeroElevation
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(
                thickness = BarnDimens.DividerBorder,
                color = colors.dividerBorder
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = BarnDimens.BottomNavHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEach { dest ->
                    val selected = dest.route == currentRoute
                    val itemColor = if (selected) activeTabColor else inactiveTabColor
                    val label = BarnStrings.resolve(dest.labelResKey, locale).text
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = BarnDimens.BottomNavHeight)
                            .testTag(BarnTestTags.bottomTab(dest.route))
                            .clickable {
                                BarnHaptics.perform(context, haptic, BarnHapticPattern.TAP)
                                onNavigate(dest.route)
                            }
                            .padding(horizontal = BarnDimens.Space4, vertical = BarnDimens.Space4),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val pillColor = if (selected) colors.selectedPillContainer else Color.Transparent
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(BarnDimens.NavPillRadius))
                                .background(pillColor)
                                .padding(horizontal = BarnDimens.Space12, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = label,
                                tint = itemColor
                            )
                        }
                        CompositionLocalProvider(LocalDensity provides clampedLabelDensity) {
                            Text(
                                text = label,
                                style = typography.badgeLabel.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = itemColor,
                                maxLines = 2,
                                softWrap = true,
                                overflow = TextOverflow.Clip,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BarnNavigationDrawerContent(
    farmerId: String,
    ownerName: String,
    farmSubtitle: String?,
    isOffline: Boolean,
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    activeThemePreference: BarnThemePreference = BarnThemePreference.AUTO_SCHEDULE,
    onThemePreferenceSelect: ((BarnThemePreference) -> Unit)? = null,
    isAppLockEnabled: Boolean = false,
    onLockAppClick: (() -> Unit)? = null
) {
    val colors = LocalBarnColors.current
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val drawerWidth = if (screenWidthDp >= 600) BarnDimens.DrawerTabletWidth else BarnDimens.DrawerWidth
    val appVersion = remember(context) { resolveAppVersionName(context) }
    val drawerRoutes = listOf(
        BarnRoutes.HOME to BarnStringKeys.NAV_HOME,
        BarnRoutes.ANIMALS to BarnStringKeys.NAV_ANIMALS,
        BarnRoutes.TRASH to BarnStringKeys.NAV_TRASH,
        BarnRoutes.BREEDING_HEALTH to BarnStringKeys.NAV_BREEDING_HEALTH,
        BarnRoutes.EVP_GUIDE to BarnStringKeys.NAV_EVP_GUIDE,
        BarnRoutes.SETTINGS to BarnStringKeys.NAV_SETTINGS,
        BarnRoutes.BACKUP_RESTORE to BarnStringKeys.NAV_BACKUP_RESTORE,
        BarnRoutes.HELP_ABOUT to BarnStringKeys.NAV_HELP_ABOUT
    )

    ModalDrawerSheet(
        modifier = modifier
            .width(drawerWidth)
            .testTag(BarnTestTags.DRAWER_SHEET),
        drawerContainerColor = colors.cardSurface,
        drawerContentColor = colors.primaryText
    ) {
        Column(modifier = Modifier.fillMaxHeight()) {
            // Sticky Farm Profile Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.canvas)
                    .statusBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = ownerName.ifBlank { "Dairy Sathi" },
                        style = BarnTypography.title,
                        color = colors.primaryText,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(BarnDimens.MinTouchTarget)
                            .testTag(BarnTestTags.DRAWER_CLOSE_BUTTON)
                            .clickable(onClick = onClose),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = BarnStrings.resolve(BarnStringKeys.DRAWER_CLOSE, LocalBarnLocale.current).text,
                            tint = colors.primaryText
                        )
                    }
                }
                if (!farmSubtitle.isNullOrBlank()) {
                    Text(
                        text = farmSubtitle,
                        style = BarnTypography.body,
                        color = colors.secondaryText,
                        maxLines = 2
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation
                    ) {
                        Text(
                            text = farmerId,
                            style = BarnTypography.mono,
                            color = colors.primaryText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(BarnDimens.DividerBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation
                    ) {
                        BarnText(
                            textKey = if (isOffline) BarnStringKeys.STATUS_OFFLINE else BarnStringKeys.STATUS_SYNCED,
                            style = BarnTypography.label,
                            color = colors.primaryText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (onThemePreferenceSelect != null) {
                    Spacer(modifier = Modifier.height(BarnDimens.Space4))
                    QuickThemeToggleRow(
                        selectedPreference = activeThemePreference,
                        onSelect = onThemePreferenceSelect,
                        chipTag = BarnTestTags::drawerThemeChip,
                        modifier = Modifier.testTag(BarnTestTags.DRAWER_THEME_TOGGLE_ROW)
                    )
                }
            }

            HorizontalDivider(thickness = BarnDimens.StructuralBorder, color = colors.structuralBorder)

            // Scrollable MVP Routes
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
            ) {
                drawerRoutes.forEach { (route, labelKey) ->
                    val selected = route == currentRoute
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(BarnTestTags.drawerItem(route))
                            .background(if (selected) colors.canvas else colors.cardSurface)
                            .clickable {
                                onClose()
                                onNavigate(route)
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BarnText(
                            textKey = labelKey,
                            style = BarnTypography.body.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            ),
                            color = colors.primaryText,
                            maxLines = 2
                        )
                    }
                }
                if (isAppLockEnabled && onLockAppClick != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(BarnTestTags.DRAWER_LOCK_APP_ITEM)
                            .background(colors.cardSurface)
                            .clickable {
                                onClose()
                                onLockAppClick()
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        BarnText(
                            textKey = BarnStringKeys.DRAWER_LOCK_APP,
                            style = BarnTypography.body.copy(fontWeight = FontWeight.Bold),
                            color = colors.dangerAccent,
                            maxLines = 2
                        )
                    }
                }
            }

            HorizontalDivider(thickness = BarnDimens.DividerBorder, color = colors.dividerBorder)

            // Sticky Schema Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.canvas)
                    .padding(BarnDimens.Space16)
                    .testTag(BarnTestTags.DRAWER_FOOTER),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Room v${DairySathiDatabase.SCHEMA_VERSION}",
                    style = BarnTypography.mono,
                    color = colors.secondaryText
                )
                Text(
                    text = "v$appVersion",
                    style = BarnTypography.mono,
                    color = colors.secondaryText
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContextAwareFab(
    currentRoute: String,
    fabSize: FabSize,
    onPrimaryClick: () -> Unit,
    onLongPressQuickActions: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (currentRoute in FormOrSettingsRoutes) return

    val colors = LocalBarnColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val locale = LocalBarnLocale.current
    val diameter = if (fabSize == FabSize.LARGE) BarnDimens.FabLarge else BarnDimens.FabNormal
    val addDesc = BarnStrings.resolve(BarnStringKeys.ACTION_ADD_ANIMAL, locale).text

    Surface(
        modifier = modifier
            .padding(bottom = BarnDimens.FabBarClearance)
            .size(diameter)
            .testTag(BarnTestTags.FAB)
            .combinedClickable(
                onClick = onPrimaryClick,
                onLongClick = {
                    BarnHaptics.perform(context, haptic, BarnHapticPattern.FAB_LONG_PRESS)
                    onLongPressQuickActions()
                }
            ),
        shape = CircleShape,
        color = colors.fabContainer,
        contentColor = colors.fabContent,
        border = BorderStroke(
            BarnDimens.DividerBorder,
            if (colors.isNightVision) colors.structuralBorder else colors.pressedAccent
        ),
        shadowElevation = BarnDimens.ZeroElevation
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = addDesc,
                tint = colors.fabContent
            )
        }
    }
}

fun quickActionGridColumns(widthDp: Int, fontScale: Float): Int = when {
    widthDp >= 640 -> 4
    fontScale >= 1.8f && widthDp < 400 -> 2
    else -> 3
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionsSheet(
    actions: List<QuickActionItem>,
    onActionClick: (String) -> Unit,
    onDismiss: () -> Unit,
    activeThemePreference: BarnThemePreference = BarnThemePreference.AUTO_SCHEDULE,
    onThemePreferenceSelect: ((BarnThemePreference) -> Unit)? = null,
    isAppLockEnabled: Boolean = false,
    onLockAppClick: (() -> Unit)? = null
) {
    val colors = LocalBarnColors.current
    val configuration = LocalConfiguration.current
    val gridColumns = quickActionGridColumns(configuration.screenWidthDp, configuration.fontScale)
    val effectiveActions = if (actions.size >= 3) actions else DefaultQuickActions

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        scrimColor = colors.modalScrim,
        containerColor = colors.cardSurface,
        contentColor = colors.primaryText,
        modifier = Modifier.testTag(BarnTestTags.QUICK_ACTIONS_SHEET)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(BarnDimens.Space16),
            verticalArrangement = Arrangement.spacedBy(BarnDimens.Space12)
        ) {
            BarnText(
                textKey = BarnStringKeys.QUICK_ACTIONS_TITLE,
                style = LocalBarnTypography.current.title,
                color = colors.primaryText
            )
            if (onThemePreferenceSelect != null) {
                QuickThemeToggleRow(
                    selectedPreference = activeThemePreference,
                    onSelect = onThemePreferenceSelect,
                    chipTag = BarnTestTags::sheetThemeChip,
                    modifier = Modifier.testTag(BarnTestTags.QUICK_ACTIONS_THEME_TOGGLE_ROW)
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(gridColumns),
                horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space12),
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space12),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(effectiveActions, key = { it.id }) { action ->
                    Surface(
                        shape = RoundedCornerShape(BarnDimens.CardRadius),
                        color = colors.tileSurface,
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = BarnDimens.QuickActionCardMinHeight)
                            .testTag(BarnTestTags.quickActionCard(action.id))
                            .clickable {
                                onDismiss()
                                onActionClick(action.id)
                            }
                    ) {
                        Box(
                            modifier = Modifier.padding(12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BarnText(
                                textKey = action.labelResKey,
                                style = BarnTypography.label,
                                color = colors.primaryText,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun BarnScaffold(
    currentRoute: String,
    titleKey: String,
    isTopLevel: Boolean,
    farmerId: String,
    ownerName: String,
    farmSubtitle: String?,
    isOffline: Boolean,
    fabSize: FabSize,
    pinnedQuickActionIds: List<String>,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onFabPrimaryClick: () -> Unit,
    onQuickActionClick: (String) -> Unit,
    destinations: List<BottomNavDestination> = MvpBottomNavDestinations,
    isMediaViewerOpen: Boolean = false,
    snackbarHostState: SnackbarHostState? = null,
    snackbarController: BarnSnackbarController? = null,
    isAppLockEnabled: Boolean = false,
    onLockAppClick: (() -> Unit)? = null,
    activeThemePreference: BarnThemePreference = BarnThemePreference.AUTO_SCHEDULE,
    onThemePreferenceSelect: ((BarnThemePreference) -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val colors = LocalBarnColors.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val resolvedSnackbarHostState = snackbarHostState ?: remember { SnackbarHostState() }
    @Suppress("UNUSED_VARIABLE")
    val resolvedSnackbarController = snackbarController ?: remember { BarnSnackbarController() }
    var showQuickActions by remember { mutableStateOf(false) }

    val resolvedQuickActions = remember(pinnedQuickActionIds) {
        val byId = DefaultQuickActions.associateBy { it.id }
        val pinned = pinnedQuickActionIds.mapNotNull { byId[it] }
        if (pinned.size >= 3) pinned else DefaultQuickActions
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isTopLevel,
        drawerContent = {
            BarnNavigationDrawerContent(
                farmerId = farmerId,
                ownerName = ownerName,
                farmSubtitle = farmSubtitle,
                isOffline = isOffline,
                currentRoute = currentRoute,
                onNavigate = onNavigate,
                onClose = { scope.launch { drawerState.close() } },
                activeThemePreference = activeThemePreference,
                onThemePreferenceSelect = onThemePreferenceSelect,
                isAppLockEnabled = isAppLockEnabled,
                onLockAppClick = onLockAppClick
            )
        }
    ) {
        Scaffold(
            containerColor = colors.canvas,
            topBar = {
                BarnTopHeader(
                    titleKey = titleKey,
                    isTopLevel = isTopLevel,
                    onNavClick = {
                        if (isTopLevel) {
                            scope.launch { drawerState.open() }
                        } else {
                            onBack()
                        }
                    },
                    onSearchClick = onSearchClick,
                    onNotificationsClick = onNotificationsClick
                )
            },
            bottomBar = {
                BarnBottomNavBar(
                    destinations = destinations,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate,
                    isMediaViewerOpen = isMediaViewerOpen
                )
            },
            snackbarHost = {
                BarnSnackbarHost(hostState = resolvedSnackbarHostState)
            },
            floatingActionButton = {
                ContextAwareFab(
                    currentRoute = currentRoute,
                    fabSize = fabSize,
                    onPrimaryClick = onFabPrimaryClick,
                    onLongPressQuickActions = { showQuickActions = true }
                )
            },
            content = content
        )
    }

    if (showQuickActions) {
        QuickActionsSheet(
            actions = resolvedQuickActions,
            onActionClick = onQuickActionClick,
            onDismiss = { showQuickActions = false },
            activeThemePreference = activeThemePreference,
            onThemePreferenceSelect = onThemePreferenceSelect
        )
    }
}
