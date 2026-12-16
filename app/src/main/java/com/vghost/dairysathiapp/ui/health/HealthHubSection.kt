package com.vghost.dairysathiapp.ui.health

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.healthActionDehorning
import com.vghost.dairysathiapp.ui.i18n.healthActionDeworming
import com.vghost.dairysathiapp.ui.i18n.healthActionEvp
import com.vghost.dairysathiapp.ui.i18n.healthActionMastitis
import com.vghost.dairysathiapp.ui.i18n.healthActionTreatment
import com.vghost.dairysathiapp.ui.i18n.healthActionVaccination
import com.vghost.dairysathiapp.ui.i18n.healthAvgScoreLabel
import com.vghost.dairysathiapp.ui.i18n.healthDueCareLabel
import com.vghost.dairysathiapp.ui.i18n.healthHubTitle
import com.vghost.dairysathiapp.ui.i18n.healthQuarantineLabel
import com.vghost.dairysathiapp.ui.i18n.healthWithdrawalLabel
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HealthHubSectionContent(
    summary: HealthHubSummary,
    language: BarnLocale,
    onOpenVaccination: () -> Unit,
    onOpenDeworming: () -> Unit,
    onOpenDehorning: () -> Unit,
    onOpenTreatment: () -> Unit,
    onOpenMastitis: () -> Unit,
    onOpenEvp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = BarnStrings.healthHubTitle(language),
            fontSize = 20.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            color = colors.primaryText
        )

        // 2x2 KPI Grid (Roboto Mono tabular-nums)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HealthKpiTile(BarnStrings.healthAvgScoreLabel(language), summary.avgHealthScore.toString(), Modifier.weight(1f))
            HealthKpiTile(BarnStrings.healthWithdrawalLabel(language), summary.activeWithdrawalCount.toString(), Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HealthKpiTile(BarnStrings.healthQuarantineLabel(language), summary.quarantinedCount.toString(), Modifier.weight(1f))
            HealthKpiTile(BarnStrings.healthDueCareLabel(language), summary.duePreventiveCareCount.toString(), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Bottom-40% dominant thumb-zone quick-entry actions (>=60.dp targets)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onOpenVaccination,
                modifier = Modifier
                    .heightIn(min = 60.dp)
                    .testTag("health_cta_vaccination"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.fabContainer,
                    contentColor = colors.fabContent
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
            ) {
                Text(BarnStrings.healthActionVaccination(language), fontSize = 15.sp, lineHeight = 22.sp)
            }

            OutlinedButton(
                onClick = onOpenDeworming,
                modifier = Modifier
                    .heightIn(min = 60.dp)
                    .testTag("health_cta_deworming"),
                border = BorderStroke(2.dp, colors.structuralBorder)
            ) {
                Text(BarnStrings.healthActionDeworming(language), color = colors.primaryText, fontSize = 15.sp, lineHeight = 22.sp)
            }

            OutlinedButton(
                onClick = onOpenDehorning,
                modifier = Modifier
                    .heightIn(min = 60.dp)
                    .testTag("health_cta_dehorning"),
                border = BorderStroke(2.dp, colors.structuralBorder)
            ) {
                Text(BarnStrings.healthActionDehorning(language), color = colors.primaryText, fontSize = 15.sp, lineHeight = 22.sp)
            }

            OutlinedButton(
                onClick = onOpenTreatment,
                modifier = Modifier
                    .heightIn(min = 60.dp)
                    .testTag("health_cta_treatment"),
                border = BorderStroke(2.dp, colors.structuralBorder)
            ) {
                Text(BarnStrings.healthActionTreatment(language), color = colors.primaryText, fontSize = 15.sp, lineHeight = 22.sp)
            }

            OutlinedButton(
                onClick = onOpenMastitis,
                modifier = Modifier
                    .heightIn(min = 60.dp)
                    .testTag("health_cta_mastitis"),
                border = BorderStroke(2.dp, colors.structuralBorder)
            ) {
                Text(BarnStrings.healthActionMastitis(language), color = colors.primaryText, fontSize = 15.sp, lineHeight = 22.sp)
            }

            OutlinedButton(
                onClick = onOpenEvp,
                modifier = Modifier
                    .heightIn(min = 60.dp)
                    .testTag("health_cta_evp"),
                border = BorderStroke(2.dp, colors.structuralBorder)
            ) {
                Text(BarnStrings.healthActionEvp(language), color = colors.primaryText, fontSize = 15.sp, lineHeight = 22.sp)
            }
        }
    }
}

@Composable
private fun HealthKpiTile(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = LocalBarnColors.current
    Surface(
        modifier = modifier,
        color = colors.cardSurface,
        border = BorderStroke(2.dp, colors.structuralBorder),
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = colors.primaryText
            )
            Text(
                text = label,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = colors.secondaryText
            )
        }
    }
}
