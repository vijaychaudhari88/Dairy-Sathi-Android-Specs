package com.vghost.dairysathiapp.ui.health

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.health.ClinicalSeverity
import com.vghost.dairysathiapp.domain.health.IssueType
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.clinicalDetailedMode
import com.vghost.dairysathiapp.ui.i18n.clinicalIssueTypeLabel
import com.vghost.dairysathiapp.ui.i18n.clinicalQuickMode
import com.vghost.dairysathiapp.ui.i18n.clinicalSeverityLabel
import com.vghost.dairysathiapp.ui.i18n.clinicalTreatmentTitle
import com.vghost.dairysathiapp.ui.i18n.healthSave
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TreatmentFormScreen(
    state: ClinicalHealthState,
    locale: BarnLocale,
    onAction: (ClinicalHealthAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = colors.canvas,
        bottomBar = {
            Button(
                onClick = { onAction(ClinicalHealthAction.SaveTreatment()) },
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .defaultMinSize(minHeight = 72.dp)
                    .testTag(ClinicalTestTags.TREATMENT_SAVE_CTA),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (colors.isNightVision) Color(0xFFF59E0B) else Color(0xFF111827),
                    contentColor = if (colors.isNightVision) Color.Black else Color.White
                )
            ) {
                Text(BarnStrings.healthSave(locale), style = BarnTypography.title)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(BarnStrings.clinicalTreatmentTitle(locale), style = BarnTypography.headline, color = colors.primaryText)
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                ) {
                    Text("Back", color = colors.primaryText)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !state.isDetailedMode,
                    onClick = { onAction(ClinicalHealthAction.ToggleDetailedMode(false)) },
                    label = { Text(BarnStrings.clinicalQuickMode(locale)) },
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                )
                FilterChip(
                    selected = state.isDetailedMode,
                    onClick = { onAction(ClinicalHealthAction.ToggleDetailedMode(true)) },
                    label = { Text(BarnStrings.clinicalDetailedMode(locale)) },
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IssueType.entries.forEach { type ->
                    val tag = if (type == IssueType.ILLNESS_DISEASE) {
                        Modifier.testTag(ClinicalTestTags.ISSUE_TYPE_ILLNESS_CHIP)
                    } else {
                        Modifier
                    }
                    FilterChip(
                        selected = state.issueType == type,
                        onClick = { onAction(ClinicalHealthAction.SetIssueType(type)) },
                        label = { Text(BarnStrings.clinicalIssueTypeLabel(type, locale)) },
                        modifier = tag.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    )
                }
            }

            OutlinedTextField(
                value = state.diagnosis,
                onValueChange = { onAction(ClinicalHealthAction.SetDiagnosis(it)) },
                label = { Text("Condition / Diagnosis") },
                modifier = Modifier.fillMaxWidth()
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClinicalSeverity.entries.forEach { sev ->
                    FilterChip(
                        selected = state.effectiveSeverity == sev,
                        onClick = { onAction(ClinicalHealthAction.SetSeverity(sev)) },
                        label = { Text(BarnStrings.clinicalSeverityLabel(sev, locale)) },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    )
                }
            }

            if (state.isDetailedMode) {
                OutlinedTextField(
                    value = state.bodyTemperatureF,
                    onValueChange = { onAction(ClinicalHealthAction.SetBodyTemperature(it)) },
                    label = { Text("Temperature (°F)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.milkWithdrawalDays,
                    onValueChange = { onAction(ClinicalHealthAction.SetMilkWithdrawalDays(it)) },
                    label = { Text("Milk Withdrawal Days") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.meatWithdrawalDays,
                    onValueChange = { onAction(ClinicalHealthAction.SetMeatWithdrawalDays(it)) },
                    label = { Text("Meat Withdrawal Days") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.costRupees,
                    onValueChange = { onAction(ClinicalHealthAction.SetCostRupees(it)) },
                    label = { Text("Cost (₹)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
