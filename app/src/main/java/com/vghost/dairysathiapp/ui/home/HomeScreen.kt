package com.vghost.dairysathiapp.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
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
}

@Composable
fun HomeScreenContent(
    state: HomeState,
    onOpenAnimals: () -> Unit,
    onOpenAnimalDetail: (AnimalId) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Widget 1: Herd Demographic Census
        HomeWidgetCard(
            testTag = HomeTestTags.WIDGET_CENSUS,
            onClick = onOpenAnimals
        ) {
            Text("Herd Demographic Census", style = BarnTypography.title, color = colors.primaryText)
            Text(
                text = "Active: ${state.census.totalActive} · Cows: ${state.census.cows} · Buffaloes: ${state.census.buffaloes}",
                style = BarnTypography.body,
                color = colors.primaryText
            )
            Text(
                text = "Female: ${state.census.females} · Male: ${state.census.males} · <30d Dehorning: ${state.census.dehorningEligibleCalves}",
                style = BarnTypography.body,
                color = colors.secondaryText
            )
        }

        // Widget 2: Reproductive & Fertility Matrix (Female-only)
        HomeWidgetCard(
            testTag = HomeTestTags.WIDGET_REPRO_MATRIX,
            onClick = onOpenAnimals
        ) {
            Text("Reproductive Matrix (Female)", style = BarnTypography.title, color = colors.primaryText)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("In Heat: ${state.reproMatrix.inHeat}", style = BarnTypography.body, color = colors.primaryText)
                Text("AI/Bred: ${state.reproMatrix.bredAi}", style = BarnTypography.body, color = colors.primaryText)
                Text("Pregnant: ${state.reproMatrix.pregnant}", style = BarnTypography.body, color = colors.primaryText)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Dry: ${state.reproMatrix.dry}", style = BarnTypography.body, color = colors.secondaryText)
                Text("Milking: ${state.reproMatrix.milking}", style = BarnTypography.body, color = colors.secondaryText)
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
                Text("Priority Alerts (${state.alerts.size})", style = BarnTypography.title, color = colors.primaryText)
                if (state.alerts.isEmpty()) {
                    Text("No active alerts", style = BarnTypography.body, color = colors.secondaryText)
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
                Text("Recent Farm Activities", style = BarnTypography.title, color = colors.primaryText)
                if (state.activities.isEmpty()) {
                    Text("No activities yet", style = BarnTypography.body, color = colors.secondaryText)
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
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            content()
        }
    }
}
