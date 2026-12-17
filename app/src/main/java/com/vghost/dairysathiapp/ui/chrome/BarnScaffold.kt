package com.vghost.dairysathiapp.ui.chrome

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.navigation.BottomNavDestination
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.navigation.FormOrSettingsRoutes
import com.vghost.dairysathiapp.ui.navigation.MvpBottomNavDestinations
import com.vghost.dairysathiapp.ui.navigation.QuickActionItem
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import kotlinx.coroutines.launch

object BarnTestTags {
    const val TOP_HEADER = "barn_top_header"
    const val HEADER_LEFT_BUTTON = "barn_header_left_btn"
    const val HEADER_SEARCH_BUTTON = "barn_header_search_btn"
    const val HEADER_NOTIFICATIONS_BUTTON = "barn_header_notifications_btn"
    const val HEADER_LANG_TOGGLE = "barn_header_lang_toggle"
    const val BOTTOM_NAV = "barn_bottom_nav"
    const val DRAWER_SHEET = "barn_drawer_sheet"
    const val FAB = "barn_fab"
    const val QUICK_ACTIONS_SHEET = "barn_quick_actions_sheet"
    const val EN_BADGE = "barn_en_fallback_badge"

    fun bottomTab(route: String) = "barn_bottom_tab_$route"
    fun drawerItem(route: String) = "barn_drawer_item_$route"
}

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
        color = colors.canvas,
        shadowElevation = BarnDimens.ZeroElevation
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .defaultMinSize(minHeight = BarnDimens.HeaderHeight)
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
                        style = BarnTypography.title,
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
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val haptic = LocalHapticFeedback.current
    val locale = LocalBarnLocale.current
    val activeTabColor = if (colors.isNightVision) colors.fabContainer else colors.primaryText
    val inactiveTabColor = colors.secondaryText

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(BarnTestTags.BOTTOM_NAV),
        color = colors.canvas,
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
                    .defaultMinSize(minHeight = BarnDimens.BottomNavHeight),
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEach { dest ->
                    val selected = dest.route == currentRoute
                    val itemColor = if (selected) activeTabColor else inactiveTabColor
                    val label = BarnStrings.resolve(dest.labelResKey, locale).text
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = BarnDimens.BottomNavHeight)
                            .testTag(BarnTestTags.bottomTab(dest.route))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNavigate(dest.route)
                            }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val pillColor = when {
                            selected && colors.isNightVision -> colors.cardSurface
                            selected -> Color(0xFFDBEAFE)
                            else -> Color.Transparent
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(pillColor)
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = label,
                                tint = itemColor
                            )
                        }
                        Text(
                            text = label,
                            style = BarnTypography.label.copy(
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = itemColor,
                            maxLines = 2,
                            softWrap = true,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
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
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val drawerRoutes = listOf(
        BarnRoutes.HOME to BarnStringKeys.NAV_HOME,
        BarnRoutes.ANIMALS to BarnStringKeys.NAV_ANIMALS,
        BarnRoutes.TRASH to BarnStringKeys.NAV_TRASH,
        BarnRoutes.BREEDING_STUB to BarnStringKeys.NAV_BREEDING,
        BarnRoutes.HEALTH_STUB to BarnStringKeys.NAV_HEALTH,
        BarnRoutes.EVP_GUIDE to BarnStringKeys.NAV_EVP_GUIDE,
        BarnRoutes.SETTINGS to BarnStringKeys.NAV_SETTINGS,
        BarnRoutes.BACKUP_RESTORE to BarnStringKeys.NAV_BACKUP_RESTORE,
        BarnRoutes.HELP_ABOUT to BarnStringKeys.NAV_HELP_ABOUT
    )

    ModalDrawerSheet(
        modifier = modifier
            .width(BarnDimens.DrawerWidth)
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
                Text(
                    text = ownerName.ifBlank { "Dairy Sathi" },
                    style = BarnTypography.title,
                    color = colors.primaryText,
                    maxLines = 2
                )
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
            }

            HorizontalDivider(thickness = BarnDimens.DividerBorder, color = colors.dividerBorder)

            // Sticky Schema Footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.canvas)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "schema_v3.2.0",
                    style = BarnTypography.mono,
                    color = colors.secondaryText
                )
                Text(
                    text = "v1.0",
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
    val haptic = LocalHapticFeedback.current
    val locale = LocalBarnLocale.current
    val diameter = if (fabSize == FabSize.LARGE) BarnDimens.FabLarge else BarnDimens.FabNormal
    val addDesc = BarnStrings.resolve(BarnStringKeys.ACTION_ADD_ANIMAL, locale).text

    Surface(
        modifier = modifier
            .padding(bottom = BarnDimens.FabBottomClearance)
            .size(diameter)
            .testTag(BarnTestTags.FAB)
            .combinedClickable(
                onClick = onPrimaryClick,
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongPressQuickActions()
                }
            ),
        shape = CircleShape,
        color = if (colors.isNightVision) colors.fabContainer else Color(0xFF2563EB),
        contentColor = colors.fabContent,
        border = BorderStroke(BarnDimens.DividerBorder, if (colors.isNightVision) colors.structuralBorder else Color(0xFF1D4ED8)),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickActionsSheet(
    actions: List<QuickActionItem>,
    onActionClick: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalBarnColors.current
    val effectiveActions = if (actions.size >= 3) actions else DefaultQuickActions

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.cardSurface,
        contentColor = colors.primaryText,
        modifier = Modifier.testTag(BarnTestTags.QUICK_ACTIONS_SHEET)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BarnText(
                textKey = BarnStringKeys.QUICK_ACTIONS_TITLE,
                style = BarnTypography.title,
                color = colors.primaryText
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(effectiveActions, key = { it.id }) { action ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.canvas,
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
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
    content: @Composable (PaddingValues) -> Unit
) {
    val colors = LocalBarnColors.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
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
                onClose = { scope.launch { drawerState.close() } }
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
                    onNavigate = onNavigate
                )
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
            onDismiss = { showQuickActions = false }
        )
    }
}
