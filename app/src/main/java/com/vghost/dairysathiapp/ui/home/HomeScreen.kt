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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.model.AnimalId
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
}

private val AccentCobalt = Color(0xFF2563EB)
private val AccentGreen = Color(0xFF16A34A)
private val AccentAmber = Color(0xFFCA8A04)
private val AccentRed = Color(0xFFDC2626)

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
    val homeCanvas = if (colors.isNightVision) colors.canvas else Color(0xFFF1F5F9)
    val homeCardSurface = if (colors.isNightVision) colors.cardSurface else Color(0xFFFFFFFF)
    val homeCardBorder = if (colors.isNightVision) colors.structuralBorder else Color(0xFFCBD5E1)
    val ctaContainer = if (colors.isNightVision) colors.fabContainer else AccentCobalt
    val ctaContent = colors.fabContent

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(homeCanvas)
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick Actions Strip (3 equal >=60.dp pills)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(HomeTestTags.QUICK_ACTIONS_STRIP),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionPill(
                labelKey = BarnStringKeys.QA_ADD_ANIMAL,
                icon = Icons.Rounded.Add,
                accentColor = AccentCobalt,
                onClick = onAddAnimal,
                testTag = HomeTestTags.QUICK_ACTION_ADD_ANIMAL,
                modifier = Modifier.weight(1f)
            )
            QuickActionPill(
                labelKey = BarnStringKeys.REPRO_IN_HEAT,
                icon = Icons.Rounded.Favorite,
                accentColor = AccentAmber,
                onClick = onOpenBreeding,
                testTag = HomeTestTags.QUICK_ACTION_HEAT,
                modifier = Modifier.weight(1f)
            )
            QuickActionPill(
                labelKey = BarnStringKeys.NAV_HEALTH,
                icon = Icons.Rounded.Info,
                accentColor = AccentGreen,
                onClick = onOpenHealth,
                testTag = HomeTestTags.QUICK_ACTION_HEALTH,
                modifier = Modifier.weight(1f)
            )
        }

        if (state.census.totalActive == 0) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ctaContainer,
                contentColor = ctaContent,
                border = BorderStroke(BarnDimens.DividerBorder, if (colors.isNightVision) colors.structuralBorder else Color(0xFF1D4ED8)),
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
        HomeWidgetCard(
            testTag = HomeTestTags.WIDGET_CENSUS,
            surfaceColor = homeCardSurface,
            borderColor = homeCardBorder,
            onClick = onOpenAnimals
        ) {
            SectionHeader(
                titleKey = BarnStringKeys.HOME_CENSUS_TITLE,
                icon = Icons.Rounded.Star,
                accentColor = AccentCobalt
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_TOTAL_ACTIVE,
                    count = state.census.totalActive,
                    accentColor = AccentCobalt,
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_COWS,
                    count = state.census.cows,
                    accentColor = AccentGreen,
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_BUFFALOES,
                    count = state.census.buffaloes,
                    accentColor = AccentCobalt,
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_FEMALES,
                    count = state.census.females,
                    accentColor = AccentGreen,
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_MALES,
                    count = state.census.males,
                    accentColor = AccentAmber,
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_DEHORNING,
                    count = state.census.dehorningEligibleCalves,
                    accentColor = if (state.census.dehorningEligibleCalves > 0) AccentRed else AccentAmber,
                    icon = Icons.Rounded.Info,
                    modifier = Modifier.weight(1f)
                )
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
                accentColor = AccentGreen
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_IN_HEAT,
                    count = state.reproMatrix.inHeat,
                    accentColor = AccentAmber,
                    icon = Icons.Rounded.Favorite,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_BRED_AI,
                    count = state.reproMatrix.bredAi,
                    accentColor = AccentCobalt,
                    icon = Icons.Rounded.Favorite,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_PREGNANT,
                    count = state.reproMatrix.pregnant,
                    accentColor = AccentGreen,
                    icon = Icons.Rounded.CheckCircle,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_MILKING,
                    count = state.reproMatrix.milking,
                    accentColor = AccentGreen,
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_DRY,
                    count = state.reproMatrix.dry,
                    accentColor = AccentAmber,
                    icon = Icons.Rounded.Star,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Widget 3: Top-Priority Ranked Alerts Carousel
        val hasAlerts = state.alerts.isNotEmpty()
        val alertsSurface = when {
            colors.isNightVision -> homeCardSurface
            hasAlerts -> Color(0xFFFEF2F2)
            else -> Color(0xFFF0FDF4)
        }
        val alertsBorder = when {
            colors.isNightVision -> homeCardBorder
            hasAlerts -> AccentRed
            else -> AccentGreen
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
                        tint = if (colors.isNightVision) colors.fabContainer else if (hasAlerts) AccentRed else AccentGreen,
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
                    accentColor = AccentCobalt
                )
                if (state.activities.isEmpty()) {
                    BarnText(
                        textKey = BarnStringKeys.HOME_ACTIVITIES_EMPTY,
                        style = BarnTypography.body,
                        color = colors.secondaryText
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (colors.isNightVision) Color(0xFF260909) else Color(0xFFEFF6FF),
                        border = BorderStroke(BarnDimens.DividerBorder, if (colors.isNightVision) colors.fabContainer else AccentCobalt),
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
                                tint = if (colors.isNightVision) colors.fabContainer else AccentCobalt,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            BarnText(
                                textKey = BarnStringKeys.ACTION_ADD_ANIMAL,
                                style = BarnTypography.label.copy(fontWeight = FontWeight.Bold),
                                color = if (colors.isNightVision) colors.fabContainer else AccentCobalt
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
    }
}

@Composable
private fun QuickActionPill(
    labelKey: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val resolvedAccent = if (colors.isNightVision) colors.fabContainer else accentColor
    val bg = if (colors.isNightVision) Color(0xFF1A0505) else Color(0xFFFFFFFF)
    val border = if (colors.isNightVision) colors.structuralBorder else Color(0xFFCBD5E1)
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
private fun KpiMetricTile(
    labelKey: String,
    count: Int,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val isActive = count > 0
    val resolvedAccent = if (colors.isNightVision) colors.fabContainer else accentColor
    val tileFill = when {
        colors.isNightVision && isActive -> Color(0xFF260909)
        colors.isNightVision -> Color(0xFF120303)
        !isActive -> Color(0xFFF8FAFC)
        accentColor == AccentCobalt -> Color(0xFFEFF6FF)
        accentColor == AccentGreen -> Color(0xFFF0FDF4)
        accentColor == AccentAmber -> Color(0xFFFEFCE8)
        else -> Color(0xFFFEF2F2)
    }
    val tileBorder = when {
        colors.isNightVision -> colors.structuralBorder
        isActive -> resolvedAccent
        else -> Color(0xFFCBD5E1)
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
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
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
