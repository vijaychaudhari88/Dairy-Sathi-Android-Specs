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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.health.CMTScore
import com.vghost.dairysathiapp.domain.health.MastitisSeverity
import com.vghost.dairysathiapp.domain.health.QuarterCode
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.healthActionMastitis
import com.vghost.dairysathiapp.ui.i18n.healthSave
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object MastitisEvpTestTags {
    const val QUARTER_LF_BTN = "quarter_lf_btn"
    const val MASTITIS_SAVE_CTA = "mastitis_save_cta"
    const val EVP_DISCLAIMER_BANNER = "evp_disclaimer_banner"
    const val EVP_ACK_MODAL = "evp_ack_modal"
    const val EVP_ACK_CONFIRM_BTN = "evp_ack_confirm_btn"
    const val EVP_RED_FLAG_BANNER = "evp_red_flag_banner"
    const val EVP_VET_DIAL_BTN = "evp_vet_dial_btn"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MastitisMatrixScreen(
    state: MastitisAndEvpState,
    locale: BarnLocale,
    onAction: (MastitisEvpAction) -> Unit,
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
                onClick = { onAction(MastitisEvpAction.SaveMastitis()) },
                enabled = !state.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .defaultMinSize(minHeight = 72.dp)
                    .testTag(MastitisEvpTestTags.MASTITIS_SAVE_CTA),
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
                Text(BarnStrings.healthActionMastitis(locale), style = BarnTypography.headline, color = colors.primaryText)
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                ) {
                    Text("Back", color = colors.primaryText)
                }
            }

            // 2x2 Udder Quarter Grid (LF, RF, LH, RH)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuarterCode.entries.take(2).forEach { q ->
                    val tag = if (q == QuarterCode.LF) Modifier.testTag(MastitisEvpTestTags.QUARTER_LF_BTN) else Modifier
                    OutlinedButton(
                        onClick = { onAction(MastitisEvpAction.SelectQuarter(q)) },
                        modifier = tag
                            .weight(1f)
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                        border = BorderStroke(
                            BarnDimens.StructuralBorder,
                            if (state.activeQuarter == q) Color(0xFF111827) else colors.structuralBorder
                        )
                    ) {
                        Text("${q.name}: ${state.quarterCmts[q]?.name ?: "NEGATIVE"}", color = colors.primaryText)
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuarterCode.entries.drop(2).forEach { q ->
                    OutlinedButton(
                        onClick = { onAction(MastitisEvpAction.SelectQuarter(q)) },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                        border = BorderStroke(
                            BarnDimens.StructuralBorder,
                            if (state.activeQuarter == q) Color(0xFF111827) else colors.structuralBorder
                        )
                    ) {
                        Text("${q.name}: ${state.quarterCmts[q]?.name ?: "NEGATIVE"}", color = colors.primaryText)
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CMTScore.entries.forEach { score ->
                    FilterChip(
                        selected = state.quarterCmts[state.activeQuarter] == score,
                        onClick = { onAction(MastitisEvpAction.SetQuarterCmt(state.activeQuarter, score)) },
                        label = { Text(score.name) },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MastitisSeverity.entries.forEach { sev ->
                    FilterChip(
                        selected = state.mastitisSeverity == sev,
                        onClick = { onAction(MastitisEvpAction.SetMastitisSeverity(sev)) },
                        label = { Text(sev.name) },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    )
                }
            }
        }
    }
}
