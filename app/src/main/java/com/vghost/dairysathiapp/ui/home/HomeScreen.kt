package com.vghost.dairysathiapp.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.DashboardSectionId
import com.vghost.dairysathiapp.domain.model.DashboardViewMode
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import java.time.Instant
import java.time.ZoneId

object HomeTestTags {
    const val ALERT_19_BANNER = "DASHBOARD_ALERT_19_BANNER"
    const val VIEW_ALL_ALERTS = "DASHBOARD_VIEW_ALL_ALERTS"
    const val VIEW_ALL_ACTIVITIES = "DASHBOARD_VIEW_ALL_ACTIVITIES"
    const val WIDGET_CENSUS = "home_widget_census"
    const val WIDGET_REPRO_MATRIX = "home_widget_repro_matrix"
    const val WIDGET_ALERTS = "home_widget_alerts"
    const val WIDGET_ACTIVITIES = "home_widget_activities"
    const val EMPTY_ADD_FIRST_CTA = "home_empty_add_first_cta"
    const val QUICK_ACTIONS_STRIP = "home_quick_actions_strip"
    const val QUICK_ACTION_ADD_ANIMAL = "home_quick_action_add_animal"
    const val QUICK_ACTION_HEAT = "home_quick_action_heat"
    const val QUICK_ACTION_HEALTH = "home_quick_action_health"
    const val ACTIVITIES_EMPTY_CTA = "home_activities_empty_cta"

    fun sectionTag(id: DashboardSectionId): String = "DASHBOARD_SECTION_${id.name}"
    fun eventDayTag(epochDay: Long): String = "DASHBOARD_EVENT_DAY_$epochDay"
}

@Composable
fun HomeScreenContent(
    state: HomeState,
    onOpenAnimals: () -> Unit,
    onOpenAnimalDetail: (AnimalId) -> Unit,
    modifier: Modifier = Modifier,
    onAddAnimal: () -> Unit = {},
    onOpenBreeding: () -> Unit = onOpenAnimals,
    onOpenHealth: () -> Unit = onOpenAnimals
) {
    val colors = LocalBarnColors.current
    val locale = LocalBarnLocale.current
    val accentCobalt = colors.brandAccent
    val accentGreen = colors.healthyAccent
    val accentAmber = colors.cautionAccent
    val accentRed = colors.dangerAccent
    val homeCanvas = colors.canvas
    val homeCardSurface = colors.cardSurface
    val homeCardBorder = colors.cardBorder
    val ctaContainer = colors.fabContainer
    val ctaContent = colors.fabContent
    val fabBottomClearance = BarnDimens.FabLarge + BarnDimens.FabBarClearance
    val stackSingleColumn = LocalDensity.current.fontScale >= 1.8f && LocalConfiguration.current.screenWidthDp < 400

    val isCompact = state.dashboardViewMode == DashboardViewMode.COMPACT
    val sectionSpacing = if (isCompact) 8.dp else 12.dp
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(homeCanvas)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = sectionSpacing, bottom = fabBottomClearance),
        verticalArrangement = Arrangement.spacedBy(sectionSpacing)
    ) {
        if (state.alert19Active) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.dangerContainer,
                border = BorderStroke(BarnDimens.StructuralBorder, colors.dangerBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(HomeTestTags.ALERT_19_BANNER)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = null,
                        tint = colors.dangerText,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Alert 19: >=3 pregnancy losses in last 30 days — veterinary review recommended",
                        style = BarnTypography.label.copy(fontWeight = FontWeight.Bold),
                        color = colors.dangerText
                    )
                }
            }
        }
        // Quick Actions Strip (3 equal >=60.dp pills; stacks vertically on compact 2.0x displays)
        if (stackSingleColumn) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(HomeTestTags.QUICK_ACTIONS_STRIP),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionPill(
                    labelKey = BarnStringKeys.QA_ADD_ANIMAL,
                    icon = Icons.Rounded.Add,
                    accentColor = accentCobalt,
                    onClick = onAddAnimal,
                    testTag = HomeTestTags.QUICK_ACTION_ADD_ANIMAL,
                    stackSingleColumn = true,
                    modifier = Modifier.fillMaxWidth()
                )
                QuickActionPill(
                    labelKey = BarnStringKeys.REPRO_IN_HEAT,
                    icon = Icons.Rounded.Favorite,
                    accentColor = accentAmber,
                    onClick = onOpenBreeding,
                    testTag = HomeTestTags.QUICK_ACTION_HEAT,
                    stackSingleColumn = true,
                    modifier = Modifier.fillMaxWidth()
                )
                QuickActionPill(
                    labelKey = BarnStringKeys.NAV_HEALTH,
                    icon = Icons.Rounded.Info,
                    accentColor = accentGreen,
                    onClick = onOpenHealth,
                    testTag = HomeTestTags.QUICK_ACTION_HEALTH,
                    stackSingleColumn = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(HomeTestTags.QUICK_ACTIONS_STRIP),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionPill(
                    labelKey = BarnStringKeys.QA_ADD_ANIMAL,
                    icon = Icons.Rounded.Add,
                    accentColor = accentCobalt,
                    onClick = onAddAnimal,
                    testTag = HomeTestTags.QUICK_ACTION_ADD_ANIMAL,
                    modifier = Modifier.weight(1f)
                )
                QuickActionPill(
                    labelKey = BarnStringKeys.REPRO_IN_HEAT,
                    icon = Icons.Rounded.Favorite,
                    accentColor = accentAmber,
                    onClick = onOpenBreeding,
                    testTag = HomeTestTags.QUICK_ACTION_HEAT,
                    modifier = Modifier.weight(1f)
                )
                QuickActionPill(
                    labelKey = BarnStringKeys.NAV_HEALTH,
                    icon = Icons.Rounded.Info,
                    accentColor = accentGreen,
                    onClick = onOpenHealth,
                    testTag = HomeTestTags.QUICK_ACTION_HEALTH,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (state.census.totalActive == 0) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ctaContainer,
                contentColor = ctaContent,
                border = BorderStroke(
                    BarnDimens.DividerBorder,
                    if (colors.isNightVision) colors.structuralBorder else colors.pressedAccent
                ),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp)
                    .clickable(onClick = onAddAnimal)
                    .testTag(HomeTestTags.EMPTY_ADD_FIRST_CTA)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BarnText(
                        textKey = BarnStringKeys.HOME_EMPTY_ADD_FIRST,
                        color = ctaContent,
                        style = BarnTypography.title.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Widget 1: Herd Demographic Census (2x3 KPI Metric Tiles)
        Box(modifier = Modifier.fillMaxWidth().testTag(HomeTestTags.sectionTag(DashboardSectionId.HERD_SUMMARY))) {
        HomeWidgetCard(
            testTag = HomeTestTags.WIDGET_CENSUS,
            surfaceColor = homeCardSurface,
            borderColor = homeCardBorder,
            onClick = onOpenAnimals
        ) {
            SectionHeader(
                titleKey = BarnStringKeys.HOME_CENSUS_TITLE,
                icon = Icons.Rounded.Star,
                accentColor = accentCobalt
            )
            KpiTileGroup(stackSingleColumn = stackSingleColumn) { itemModifier ->
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_TOTAL_ACTIVE,
                    count = state.census.totalActive,
                    accentColor = accentCobalt,
                    icon = Icons.Rounded.Star,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_COWS,
                    count = state.census.cows,
                    accentColor = accentGreen,
                    icon = Icons.Rounded.Star,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_BUFFALOES,
                    count = state.census.buffaloes,
                    accentColor = accentCobalt,
                    icon = Icons.Rounded.Star,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
            }
            KpiTileGroup(stackSingleColumn = stackSingleColumn) { itemModifier ->
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_FEMALES,
                    count = state.census.females,
                    accentColor = accentGreen,
                    icon = Icons.Rounded.Star,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_MALES,
                    count = state.census.males,
                    accentColor = accentAmber,
                    icon = Icons.Rounded.Star,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_DEHORNING,
                    count = state.census.dehorningEligibleCalves,
                    accentColor = if (state.census.dehorningEligibleCalves > 0) accentRed else accentAmber,
                    icon = Icons.Rounded.Info,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
            }
        }
        }

        // Widget 2: Reproductive & Fertility Matrix (Female-only KPI Tiles)
        HomeWidgetCard(
            testTag = HomeTestTags.WIDGET_REPRO_MATRIX,
            surfaceColor = homeCardSurface,
            borderColor = homeCardBorder,
            onClick = onOpenBreeding
        ) {
            SectionHeader(
                titleKey = BarnStringKeys.HOME_REPRO_TITLE,
                icon = Icons.Rounded.Favorite,
                accentColor = accentGreen
            )
            KpiTileGroup(stackSingleColumn = stackSingleColumn) { itemModifier ->
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_IN_HEAT,
                    count = state.reproMatrix.inHeat,
                    accentColor = accentAmber,
                    icon = Icons.Rounded.Favorite,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_BRED_AI,
                    count = state.reproMatrix.bredAi,
                    accentColor = accentCobalt,
                    icon = Icons.Rounded.Favorite,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_PREGNANT,
                    count = state.reproMatrix.pregnant,
                    accentColor = accentGreen,
                    icon = Icons.Rounded.CheckCircle,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
            }
            KpiTileGroup(stackSingleColumn = stackSingleColumn) { itemModifier ->
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_MILKING,
                    count = state.reproMatrix.milking,
                    accentColor = accentGreen,
                    icon = Icons.Rounded.Star,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_DRY,
                    count = state.reproMatrix.dry,
                    accentColor = accentAmber,
                    icon = Icons.Rounded.Star,
                    stackSingleColumn = stackSingleColumn,
                    modifier = itemModifier
                )
            }
        }

        // Widget 3: Top-Priority Ranked Alerts Carousel
        val hasAlerts = state.alerts.isNotEmpty()
        val alertsSurface = when {
            colors.isNightVision -> homeCardSurface
            hasAlerts -> colors.dangerContainer
            else -> colors.healthyContainer
        }
        val alertsBorder = when {
            colors.isNightVision -> homeCardBorder
            hasAlerts -> accentRed
            else -> accentGreen
        }
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = alertsSurface,
            border = BorderStroke(BarnDimens.DividerBorder, alertsBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(HomeTestTags.WIDGET_ALERTS)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val alertsTitle = "${BarnStrings.resolve(BarnStringKeys.HOME_ALERTS_TITLE, locale).text} (${state.alerts.size})"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (hasAlerts) Icons.Rounded.Notifications else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (colors.isNightVision) colors.fabContainer else if (hasAlerts) accentRed else accentGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(alertsTitle, style = BarnTypography.title, color = colors.primaryText)
                }
                if (!hasAlerts) {
                    BarnText(
                        textKey = BarnStringKeys.HOME_ALERTS_EMPTY,
                        style = BarnTypography.body,
                        color = colors.secondaryText
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.alerts, key = { it.alertId }) { alert ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = homeCardSurface,
                                border = BorderStroke(BarnDimens.DividerBorder, alertsBorder),
                                shadowElevation = BarnDimens.ZeroElevation,
                                modifier = Modifier
                                    .width(240.dp)
                                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                                    .clickable { onOpenAnimalDetail(alert.animalId) }
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("[${alert.severity.name}] ${alert.animalName}", style = BarnTypography.label, color = colors.primaryText)
                                    Text(alert.messageKey, style = BarnTypography.body, color = colors.secondaryText)
                                    Text(
                                        text = IndianLocaleFormatter.formatEpochDay(alert.dueOrExpiryEpochDay),
                                        style = BarnTypography.label,
                                        color = colors.secondaryText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Widget 4: Chronological Recent Farm Activities Feed
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = homeCardSurface,
            border = BorderStroke(BarnDimens.DividerBorder, homeCardBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(HomeTestTags.WIDGET_ACTIVITIES)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    titleKey = BarnStringKeys.HOME_ACTIVITIES_TITLE,
                    icon = Icons.Rounded.Info,
                    accentColor = accentCobalt
                )
                if (state.activities.isEmpty()) {
                    BarnText(
                        textKey = BarnStringKeys.HOME_ACTIVITIES_EMPTY,
                        style = BarnTypography.body,
                        color = colors.secondaryText
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.infoContainer,
                        border = BorderStroke(BarnDimens.DividerBorder, if (colors.isNightVision) colors.fabContainer else accentCobalt),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = BarnDimens.MinTouchTarget)
                            .clickable(onClick = onAddAnimal)
                            .testTag(HomeTestTags.ACTIVITIES_EMPTY_CTA)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = if (colors.isNightVision) colors.fabContainer else accentCobalt,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            BarnText(
                                textKey = BarnStringKeys.ACTION_ADD_ANIMAL,
                                style = BarnTypography.label.copy(fontWeight = FontWeight.Bold),
                                color = if (colors.isNightVision) colors.fabContainer else accentCobalt
                            )
                        }
                    }
                } else {
                    state.activities.take(10).forEach { act ->
                        val date = Instant.ofEpochMilli(act.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                                .clickable(enabled = act.animalId != null) {
                                    act.animalId?.let { onOpenAnimalDetail(AnimalId(it)) }
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${IndianLocaleFormatter.formatEpochDay(date)} · ${act.summaryKey}",
                                style = BarnTypography.body,
                                color = colors.primaryText
                            )
                        }
                    }
                }
            }
        }

        // Section 4: Quick Insights (Gated Slice 6 AI Placeholder)
        HomeWidgetCard(
            testTag = HomeTestTags.sectionTag(DashboardSectionId.QUICK_INSIGHTS),
            surfaceColor = homeCardSurface,
            borderColor = homeCardBorder,
            onClick = {}
        ) {
            Text(
                text = "Quick Insights (AI)",
                style = BarnTypography.title,
                color = colors.primaryText
            )
            Text(
                text = "Coming in Slice 6",
                style = BarnTypography.body,
                color = colors.secondaryText
            )
        }

        // Section 8: Quick Stats (Gated Slice 4/5 Placeholder)
        HomeWidgetCard(
            testTag = HomeTestTags.sectionTag(DashboardSectionId.QUICK_STATS),
            surfaceColor = homeCardSurface,
            borderColor = homeCardBorder,
            onClick = {}
        ) {
            Text(
                text = "Quick Stats",
                style = BarnTypography.title,
                color = colors.primaryText
            )
            Text(
                text = "Coming in Slice 4/5 (Milk & Finance)",
                style = BarnTypography.body,
                color = colors.secondaryText
            )
        }
    }
}

@Composable
private fun QuickActionPill(
    labelKey: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    stackSingleColumn: Boolean = false
) {
    val colors = LocalBarnColors.current
    val resolvedAccent = if (colors.isNightVision) colors.fabContainer else accentColor
    val bg = colors.cardSurface
    val border = colors.cardBorder
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(BarnDimens.DividerBorder, border),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier
            .heightIn(min = BarnDimens.MinTouchTarget)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = resolvedAccent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            BarnText(
                textKey = labelKey,
                style = BarnTypography.label.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                color = colors.primaryText,
                maxLines = if (stackSingleColumn) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Clip
            )
        }
    }
}

@Composable
private fun SectionHeader(
    titleKey: String,
    icon: ImageVector,
    accentColor: Color
) {
    val colors = LocalBarnColors.current
    val resolvedAccent = if (colors.isNightVision) colors.fabContainer else accentColor
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = resolvedAccent,
            modifier = Modifier.size(20.dp)
        )
        BarnText(
            textKey = titleKey,
            style = BarnTypography.title,
            color = colors.primaryText
        )
    }
}

@Composable
private fun KpiTileGroup(
    stackSingleColumn: Boolean,
    content: @Composable (itemModifier: Modifier) -> Unit
) {
    if (stackSingleColumn) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content(Modifier.weight(1f))
        }
    }
}

@Composable
private fun KpiMetricTile(
    labelKey: String,
    count: Int,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    stackSingleColumn: Boolean = false
) {
    val colors = LocalBarnColors.current
    val isActive = count > 0
    val resolvedAccent = if (colors.isNightVision) colors.fabContainer else accentColor
    val tileFill = when {
        !isActive -> colors.tileMutedSurface
        accentColor == colors.brandAccent -> colors.infoContainer
        accentColor == colors.healthyAccent -> colors.healthyContainer
        accentColor == colors.cautionAccent -> colors.cautionContainer
        else -> colors.dangerContainer
    }
    val tileBorder = when {
        colors.isNightVision -> colors.structuralBorder
        isActive -> resolvedAccent
        else -> colors.cardBorder
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tileFill,
        border = BorderStroke(BarnDimens.DividerBorder, tileBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(if (isActive) resolvedAccent else tileBorder)
            )
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = count.toString(),
                        style = BarnTypography.mono.copy(
                            fontSize = 28.sp,
                            lineHeight = 34.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isActive) colors.primaryText else colors.secondaryText,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isActive) resolvedAccent else colors.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                BarnText(
                    textKey = labelKey,
                    style = BarnTypography.label.copy(
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = colors.secondaryText,
                    maxLines = if (stackSingleColumn) Int.MAX_VALUE else 2,
                    overflow = TextOverflow.Clip
                )
            }
        }
    }
}

@Composable
private fun HomeWidgetCard(
    testTag: String,
    surfaceColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor,
        border = BorderStroke(BarnDimens.DividerBorder, borderColor),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            content()
        }
    }
}
