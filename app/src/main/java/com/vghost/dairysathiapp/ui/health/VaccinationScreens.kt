package com.vghost.dairysathiapp.ui.health

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.health.DiseaseTarget
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.healthActionVaccination
import com.vghost.dairysathiapp.ui.i18n.healthDiseaseTargetLabel
import com.vghost.dairysathiapp.ui.i18n.healthSave
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VaccinationFormContent(
    selectedTarget: DiseaseTarget,
    language: BarnLocale,
    onSelectTarget: (DiseaseTarget) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    Surface(modifier = modifier.fillMaxSize(), color = colors.canvas) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = BarnStrings.healthActionVaccination(language),
                    fontSize = 20.sp,
                    lineHeight = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.primaryText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DiseaseTarget.entries.forEach { target ->
                        val selected = target == selectedTarget
                        OutlinedButton(
                            onClick = { onSelectTarget(target) },
                            modifier = Modifier.heightIn(min = 60.dp),
                            border = BorderStroke(2.dp, if (selected) colors.fabContainer else colors.structuralBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) colors.fabContainer else colors.cardSurface,
                                contentColor = if (selected) colors.fabContent else colors.primaryText
                            )
                        ) {
                            Text(BarnStrings.healthDiseaseTargetLabel(target, language), fontSize = 14.sp, lineHeight = 21.sp)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSave,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .testTag("vaccination_save_cta"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.fabContainer,
                        contentColor = colors.fabContent
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
                ) {
                    Text(BarnStrings.healthSave(language), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp),
                    border = BorderStroke(2.dp, colors.structuralBorder)
                ) {
                    Text("←", color = colors.primaryText, fontSize = 16.sp)
                }
            }
        }
    }
}
