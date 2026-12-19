package com.vghost.dairysathiapp.ui.health

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.health.WithdrawalCalculator
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.quarantineBadgeText
import com.vghost.dairysathiapp.ui.i18n.withdrawalBannerTitle
import com.vghost.dairysathiapp.ui.i18n.withdrawalCalfOverrideLabel
import com.vghost.dairysathiapp.ui.i18n.withdrawalSoldBlockedLabel
import com.vghost.dairysathiapp.ui.i18n.withdrawalWasteDefaultLabel
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object ClinicalTestTags {
    const val WITHDRAWAL_BANNER = "withdrawal_safety_banner"
    const val QUARANTINE_CARD = "quarantine_status_card"
    const val BRUCELLOSIS_DISMISS_BTN = "brucellosis_dismiss_btn"
    const val MILK_SOLD_LOCKED_BTN = "milk_sold_locked_btn"
    const val MILK_WASTE_ROUTE_BTN = "milk_waste_route_btn"
    const val MILK_CALF_OVERRIDE_BTN = "milk_calf_override_btn"
    const val MILK_CALF_CONFIRM_BTN = "milk_calf_confirm_btn"
    const val TREATMENT_SAVE_CTA = "treatment_save_cta"
    const val ISSUE_TYPE_ILLNESS_CHIP = "issue_type_illness_chip"
}

@Composable
fun ActiveMilkWithdrawalBanner(
    withdrawalEndEpochDay: Long?,
    todayEpochDay: Long,
    locale: BarnLocale,
    modifier: Modifier = Modifier
) {
    if (!WithdrawalCalculator.isWithdrawalActive(withdrawalEndEpochDay, todayEpochDay)) return
    val endDay = withdrawalEndEpochDay ?: return
    val daysRemaining = (endDay - todayEpochDay).coerceAtLeast(0L) + 1L
    val safeDate = LocalDate.ofEpochDay(endDay + 1L).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))

    val colors = LocalBarnColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(ClinicalTestTags.WITHDRAWAL_BANNER),
        shape = RoundedCornerShape(8.dp),
        color = if (colors.isNightVision) colors.dangerContainer else colors.dangerText,
        border = BorderStroke(BarnDimens.StructuralBorder, colors.dangerBorder),
        shadowElevation = BarnDimens.ZeroElevation
    ) {
        Text(
            text = BarnStrings.withdrawalBannerTitle(safeDate, daysRemaining, locale),
            style = BarnTypography.label,
            color = if (colors.isNightVision) colors.dangerText else colors.primaryCtaContent,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
fun QuarantineStatusCard(
    isQuarantined: Boolean,
    reason: String?,
    isBrucellosis: Boolean,
    governmentReportingDone: Boolean,
    locale: BarnLocale,
    onToggleQuarantine: () -> Unit,
    onConfirmGovtReporting: () -> Unit,
    onDismissBrucellosisAlert: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val quarantinedBg = if (colors.isNightVision) colors.dangerContainer else colors.dangerText
    val quarantinedFg = if (colors.isNightVision) colors.dangerText else colors.primaryCtaContent
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(ClinicalTestTags.QUARANTINE_CARD),
        shape = RoundedCornerShape(8.dp),
        color = if (isQuarantined) quarantinedBg else colors.cardSurface,
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isQuarantined) {
                Text(
                    text = BarnStrings.quarantineBadgeText(locale) + (reason?.let { " ($it)" } ?: ""),
                    style = BarnTypography.title,
                    color = quarantinedFg
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onToggleQuarantine,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryCtaContainer,
                        contentColor = colors.primaryCtaContent
                    )
                ) {
                    Text(if (isQuarantined) "Clear Quarantine" else "Enable Quarantine")
                }
                if (isBrucellosis) {
                    OutlinedButton(
                        onClick = onDismissBrucellosisAlert,
                        enabled = governmentReportingDone,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(ClinicalTestTags.BRUCELLOSIS_DISMISS_BTN),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                    ) {
                        Text("Dismiss Brucellosis", color = if (isQuarantined) quarantinedFg else colors.primaryText)
                    }
                }
            }
            if (isBrucellosis && !governmentReportingDone) {
                OutlinedButton(
                    onClick = onConfirmGovtReporting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                ) {
                    Text("Confirm Statutory Govt Reporting", color = if (isQuarantined) quarantinedFg else colors.primaryText)
                }
            }
        }
    }
}

@Composable
fun WithdrawalMilkRoutingGuard(
    isWithdrawalActive: Boolean,
    withdrawalEndEpochDay: Long?,
    todayEpochDay: Long,
    locale: BarnLocale,
    onRouteToWaste: () -> Unit,
    onBlockedSoldAttempt: () -> Unit,
    onConfirmCalfOverride: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    var showCalfOverrideDialog by remember { mutableStateOf(false) }

    if (!isWithdrawalActive) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ActiveMilkWithdrawalBanner(withdrawalEndEpochDay, todayEpochDay, locale)
        Button(
            onClick = onRouteToWaste,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                .testTag(ClinicalTestTags.MILK_WASTE_ROUTE_BTN),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.primaryCtaContainer,
                contentColor = colors.primaryCtaContent
            )
        ) {
            Text(BarnStrings.withdrawalWasteDefaultLabel(locale))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onBlockedSoldAttempt,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    .testTag(ClinicalTestTags.MILK_SOLD_LOCKED_BTN),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.dangerBorder)
            ) {
                Text(BarnStrings.withdrawalSoldBlockedLabel(locale), color = colors.primaryText)
            }
            OutlinedButton(
                onClick = { showCalfOverrideDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    .testTag(ClinicalTestTags.MILK_CALF_OVERRIDE_BTN),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
            ) {
                Text(BarnStrings.withdrawalCalfOverrideLabel(locale), color = colors.primaryText)
            }
        }
    }

    if (showCalfOverrideDialog) {
        AlertDialog(
            onDismissRequest = { showCalfOverrideDialog = false },
            containerColor = colors.cardSurface,
            titleContentColor = colors.primaryText,
            textContentColor = colors.primaryText,
            title = { Text("WITHDRAWAL_CALF_FEED_OVERRIDE") },
            text = { Text("Confirm feeding withdrawal milk to calf per veterinary guidance. Commercial sale remains locked (Sold = 0).") },
            confirmButton = {
                Button(
                    onClick = {
                        showCalfOverrideDialog = false
                        onConfirmCalfOverride()
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                        .testTag(ClinicalTestTags.MILK_CALF_CONFIRM_BTN)
                ) {
                    Text("Confirm Override")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showCalfOverrideDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
