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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    onAddAnimal: () -> Unit = {}
) {
    val colors = LocalBarnColors.current
    val locale = LocalBarnLocale.current
    val ctaContainer = if (colors.isNightVision) colors.fabContainer else AccentCobalt
    val ctaContent = colors.fabContent

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.census.totalActive == 0) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ctaContainer,
                contentColor = ctaContent,
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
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
            onClick = onOpenAnimals
        ) {
            BarnText(
                textKey = BarnStringKeys.HOME_CENSUS_TITLE,
                style = BarnTypography.title,
                color = colors.primaryText
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_TOTAL_ACTIVE,
                    count = state.census.totalActive,
                    accentColor = AccentCobalt,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_COWS,
                    count = state.census.cows,
                    accentColor = AccentGreen,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_BUFFALOES,
                    count = state.census.buffaloes,
                    accentColor = AccentCobalt,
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
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_MALES,
                    count = state.census.males,
                    accentColor = AccentAmber,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.HOME_KPI_DEHORNING,
                    count = state.census.dehorningEligibleCalves,
                    accentColor = if (state.census.dehorningEligibleCalves > 0) AccentRed else AccentAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Widget 2: Reproductive & Fertility Matrix (Female-only KPI Tiles)
        HomeWidgetCard(
            testTag = HomeTestTags.WIDGET_REPRO_MATRIX,
            onClick = onOpenAnimals
        ) {
            BarnText(
                textKey = BarnStringKeys.HOME_REPRO_TITLE,
                style = BarnTypography.title,
                color = colors.primaryText
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_IN_HEAT,
                    count = state.reproMatrix.inHeat,
                    accentColor = AccentAmber,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_BRED_AI,
                    count = state.reproMatrix.bredAi,
                    accentColor = AccentCobalt,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_PREGNANT,
                    count = state.reproMatrix.pregnant,
                    accentColor = AccentGreen,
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
                    modifier = Modifier.weight(1f)
                )
                KpiMetricTile(
                    labelKey = BarnStringKeys.REPRO_DRY,
                    count = state.reproMatrix.dry,
                    accentColor = AccentAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Widget 3: Top-Priority Ranked Alerts Carousel
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = colors.cardSurface,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier.fillMaxWidth().testTag(HomeTestTags.WIDGET_ALERTS)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val alertsTitle = "${BarnStrings.resolve(BarnStringKeys.HOME_ALERTS_TITLE, locale).text} (${state.alerts.size})"
                Text(alertsTitle, style = BarnTypography.title, color = colors.primaryText)
                if (state.alerts.isEmpty()) {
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
                                shape = RoundedCornerShape(8.dp),
                                color = colors.canvas,
                                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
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
            shape = RoundedCornerShape(8.dp),
            color = colors.cardSurface,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier.fillMaxWidth().testTag(HomeTestTags.WIDGET_ACTIVITIES)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BarnText(
                    textKey = BarnStringKeys.HOME_ACTIVITIES_TITLE,
                    style = BarnTypography.title,
                    color = colors.primaryText
                )
                if (state.activities.isEmpty()) {
                    BarnText(
                        textKey = BarnStringKeys.HOME_ACTIVITIES_EMPTY,
                        style = BarnTypography.body,
                        color = colors.secondaryText
                    )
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
                            horizontalArrangement = Arrangement.SpaceBetween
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
        Spacer(Modifier.height(72.dp))
    }
}

@Composable
private fun KpiMetricTile(
    labelKey: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val resolvedAccent = if (colors.isNightVision) colors.fabContainer else accentColor
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.canvas,
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(resolvedAccent)
            )
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = count.toString(),
                    style = BarnTypography.mono.copy(
                        fontSize = 28.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.primaryText,
                    maxLines = 1
                )
                BarnText(
                    textKey = labelKey,
                    style = BarnTypography.label.copy(
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Bold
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
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = LocalBarnColors.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.cardSurface,
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}
