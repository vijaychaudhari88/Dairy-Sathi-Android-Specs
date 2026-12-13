package com.vghost.dairysathiapp.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarrenReason
import com.vghost.dairysathiapp.ui.navigation.BarnRoutes
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import java.util.Locale

object BreedingHubTestTags {
    const val KPI_CR = "BREEDING_HUB_KPI_CR"
    const val KPI_SPC = "BREEDING_HUB_KPI_SPC"
    const val KPI_ICP = "BREEDING_HUB_KPI_ICP"
    const val KPI_HDR = "BREEDING_HUB_KPI_HDR"
    const val WATCHLIST = "BREEDING_HUB_WATCHLIST"
    const val MARK_BARREN_BTN = "BREEDING_HUB_MARK_BARREN_BUTTON"
    const val BARREN_REASON_PREFIX = "BREEDING_HUB_BARREN_REASON_"
    const val BARREN_CONFIRM_BTN = "BREEDING_HUB_BARREN_CONFIRM_BTN"
    const val QUICK_HEAT_BTN = "BREEDING_HUB_QUICK_HEAT"
    const val QUICK_AI_BTN = "BREEDING_HUB_QUICK_AI"
    const val QUICK_PD_BTN = "BREEDING_HUB_QUICK_PD"
    const val QUICK_CALVING_BTN = "BREEDING_HUB_QUICK_CALVING"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreedingHubScreenContent(
    state: BreedingHubState,
    locale: BarnLocale,
    onAction: (BreedingHubAction) -> Unit,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val isNight = colors.isNightVision

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = when (locale) {
                BarnLocale.GU -> "સંવર્ધન અને આરોગ્ય"
                BarnLocale.HI -> "प्रजनन और स्वास्थ्य"
                BarnLocale.EN -> "Breeding & Health Hub"
            },
            style = BarnTypography.headline,
            color = colors.primaryText
        )

        // 2x2 KPI Grid
        val cr = state.conceptionRatePercent
        val spc = state.servicesPerConception
        val icp = state.interCalvingPeriodDays
        val hdr = state.heatDetectionRatePercent

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KpiTile(
                title = "Conception Rate",
                value = cr?.let { String.format(Locale.US, "%.0f%%", it) } ?: "--",
                accent = when {
                    isNight -> Color(0xFFF59E0B)
                    cr != null && cr < 40.0 -> Color(0xFFDC2626)
                    else -> Color(0xFF16A34A)
                },
                tag = BreedingHubTestTags.KPI_CR,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                title = "Services / Conc.",
                value = spc?.let { String.format(Locale.US, "%.1f", it) } ?: "--",
                accent = when {
                    isNight -> Color(0xFFF59E0B)
                    spc != null && spc > 2.5 -> Color(0xFFDC2626)
                    else -> Color(0xFF16A34A)
                },
                tag = BreedingHubTestTags.KPI_SPC,
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KpiTile(
                title = "Inter-Calving",
                value = icp?.let { "${it}d" } ?: "--",
                accent = when {
                    isNight -> Color(0xFFF59E0B)
                    icp != null && icp > 450 -> Color(0xFFDC2626)
                    else -> Color(0xFF16A34A)
                },
                tag = BreedingHubTestTags.KPI_ICP,
                modifier = Modifier.weight(1f)
            )
            KpiTile(
                title = "Heat Detection",
                value = hdr?.let { String.format(Locale.US, "%.0f%%", it) } ?: "--",
                accent = if (isNight) Color(0xFFF59E0B) else Color(0xFFCA8A04),
                tag = BreedingHubTestTags.KPI_HDR,
                modifier = Modifier.weight(1f)
            )
        }

        // Quick Entry Actions (>= 60.dp)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickEntryButton("🔥 વેતર / Heat", BreedingHubTestTags.QUICK_HEAT_BTN) {
                onNavigateToRoute(BarnRoutes.HEAT_FORM)
            }
            QuickEntryButton("💉 બીજદાન / AI", BreedingHubTestTags.QUICK_AI_BTN) {
                onNavigateToRoute(BarnRoutes.AI_FORM)
            }
            QuickEntryButton("🔬 ચેકઅપ / PD", BreedingHubTestTags.QUICK_PD_BTN) {
                onNavigateToRoute(BarnRoutes.PD_FORM)
            }
            QuickEntryButton("🐄 વિયાણ / Calving", BreedingHubTestTags.QUICK_CALVING_BTN) {
                onNavigateToRoute(BarnRoutes.CALVING_FORM)
            }
        }

        // Live Breeding Alerts
        if (state.alerts.isNotEmpty()) {
            BreedingFormSectionCard(titleKey = "Breeding Alerts (${state.alerts.size})") {
                state.alerts.take(5).forEach { alert ->
                    val badgeColor = when {
                        isNight -> Color(0xFFF59E0B)
                        alert.severity == AlertSeverity.RED -> Color(0xFFDC2626)
                        alert.severity == AlertSeverity.ORANGE -> Color(0xFFEA580C)
                        else -> Color(0xFFCA8A04)
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.canvas,
                        border = BorderStroke(BarnDimens.StructuralBorder, badgeColor),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "${alert.animalName} • ${alert.messageKey}",
                                style = BarnTypography.body.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryText
                            )
                        }
                    }
                }
            }
        }

        // Barren & Problem Animals Watchlist
        BreedingFormSectionCard(
            titleKey = "Barren Watchlist (${state.watchlist.size})",
            modifier = Modifier.testTag(BreedingHubTestTags.WATCHLIST)
        ) {
            if (state.watchlist.isEmpty()) {
                Text("No problem animals flagged.", style = BarnTypography.body, color = colors.secondaryText)
            } else {
                state.watchlist.forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = colors.canvas,
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "${item.displayLabel} • AI Fails: ${item.consecutiveAiFailures}",
                                style = BarnTypography.body.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryText
                            )
                            Button(
                                onClick = { onAction(BreedingHubAction.OpenBarrenModal(item.animalId)) },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.cardSurface,
                                    contentColor = colors.primaryText
                                ),
                                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = BarnDimens.MinTouchTarget)
                                    .testTag(BreedingHubTestTags.MARK_BARREN_BTN)
                            ) {
                                Text("બાંઝ તરીકે ચિહ્નિત કરો / Mark as Barren", style = BarnTypography.body)
                            }
                        }
                    }
                }
            }
        }
    }

    // [Mark as Barren] Modal
    if (state.barrenModalAnimalId != null) {
        val ctaBg = if (isNight) Color(0xFFF59E0B) else Color(0xFF111827)
        val ctaFg = if (isNight) Color(0xFF000000) else Color(0xFFFFFFFF)
        AlertDialog(
            onDismissRequest = { onAction(BreedingHubAction.DismissBarrenModal) },
            containerColor = colors.cardSurface,
            title = {
                Text("Mark as Barren (બાંઝ)", style = BarnTypography.title, color = colors.primaryText)
            },
            text = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BarrenReason.entries.forEach { reason ->
                        BreedingBarnChip(
                            selected = state.selectedBarrenReason == reason,
                            onClick = { onAction(BreedingHubAction.SelectBarrenReason(reason)) },
                            modifier = Modifier.testTag("${BreedingHubTestTags.BARREN_REASON_PREFIX}${reason.name}")
                        ) {
                            Text(reason.name, style = BarnTypography.body)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onAction(BreedingHubAction.ConfirmMarkAsBarren) },
                    enabled = state.selectedBarrenReason != null,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ctaBg, contentColor = ctaFg),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .testTag(BreedingHubTestTags.BARREN_CONFIRM_BTN)
                ) {
                    Text("✓ Confirm Barren", style = BarnTypography.body.copy(fontWeight = FontWeight.Bold))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onAction(BreedingHubAction.DismissBarrenModal) },
                    modifier = Modifier.heightIn(min = BarnDimens.MinTouchTarget)
                ) {
                    Text("Cancel", color = colors.primaryText)
                }
            }
        )
    }
}

@Composable
private fun KpiTile(
    title: String,
    value: String,
    accent: Color,
    tag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.cardSurface,
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier.testTag(tag)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(accent)
            )
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = BarnTypography.label, color = colors.secondaryText)
                Text(
                    text = value,
                    style = BarnTypography.headline.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.primaryText
                )
            }
        }
    }
}

@Composable
private fun QuickEntryButton(
    label: String,
    tag: String,
    onClick: () -> Unit
) {
    val colors = LocalBarnColors.current
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = colors.cardSurface, contentColor = colors.primaryText),
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        modifier = Modifier
            .heightIn(min = BarnDimens.MinTouchTarget)
            .testTag(tag)
    ) {
        Text(label, style = BarnTypography.body.copy(fontWeight = FontWeight.SemiBold))
    }
}
