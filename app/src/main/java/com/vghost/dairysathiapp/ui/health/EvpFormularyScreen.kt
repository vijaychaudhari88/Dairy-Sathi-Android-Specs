package com.vghost.dairysathiapp.ui.health

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.healthActionEvp
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

@Composable
fun EvpFormularyScreen(
    state: MastitisAndEvpState,
    locale: BarnLocale,
    vetPhone: String?,
    onAction: (MastitisEvpAction) -> Unit,
    onBack: () -> Unit,
    onDialVet: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        containerColor = colors.canvas
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(BarnStrings.healthActionEvp(locale), style = BarnTypography.headline, color = colors.primaryText)
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                ) {
                    Text("Back", color = colors.primaryText)
                }
            }

            // Persistent Non-Dismissible Amber Educational Disclaimer
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(MastitisEvpTestTags.EVP_DISCLAIMER_BANNER),
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFEF3C7),
                border = BorderStroke(BarnDimens.StructuralBorder, Color(0xFFD97706)),
                shadowElevation = BarnDimens.ZeroElevation
            ) {
                Text(
                    text = "Educational Information Only. This is NOT medical advice. Always consult a qualified veterinarian for diagnosis and treatment. Consult a vet if condition worsens or doesn't improve in 24–48 hours.",
                    style = BarnTypography.label,
                    color = Color(0xFF78350F),
                    modifier = Modifier.padding(12.dp)
                )
            }

            if (state.hasRedFlag) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(MastitisEvpTestTags.EVP_RED_FLAG_BANNER),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF991B1B),
                    border = BorderStroke(BarnDimens.StructuralBorder, Color(0xFF7F1D1D)),
                    shadowElevation = BarnDimens.ZeroElevation
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "URGENT: Contact veterinarian immediately. These symptoms require professional care.",
                            style = BarnTypography.title,
                            color = Color.White
                        )
                        Button(
                            onClick = { onDialVet(vetPhone ?: "") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                                .testTag(MastitisEvpTestTags.EVP_VET_DIAL_BTN),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF991B1B))
                        ) {
                            Text("Call Veterinarian")
                        }
                    }
                }
            } else if (!state.disclaimerAcknowledged) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(MastitisEvpTestTags.EVP_ACK_MODAL),
                    shape = RoundedCornerShape(8.dp),
                    color = colors.cardSurface,
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                    shadowElevation = BarnDimens.ZeroElevation
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Acknowledge Educational Limits: EVP protocols are first-aid only and do not replace veterinary care.",
                            style = BarnTypography.body,
                            color = colors.primaryText
                        )
                        Button(
                            onClick = { onAction(MastitisEvpAction.AcknowledgeDisclaimer) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 72.dp)
                                .testTag(MastitisEvpTestTags.EVP_ACK_CONFIRM_BTN),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (colors.isNightVision) Color(0xFFF59E0B) else Color(0xFF111827),
                                contentColor = if (colors.isNightVision) Color.Black else Color.White
                            )
                        ) {
                            Text("I Acknowledge & Continue")
                        }
                    }
                }
            } else if (state.isEvpBlocked) {
                Text(
                    text = "EVP protocols are strictly blocked for this condition or severity. Contact a veterinarian.",
                    style = BarnTypography.body,
                    color = Color(0xFF991B1B)
                )
            } else {
                state.protocols.forEach { protocol ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            val title = when (locale) {
                                BarnLocale.GU -> protocol.titleGu
                                BarnLocale.HI -> protocol.titleHi
                                BarnLocale.EN -> protocol.titleEn
                            }
                            Text(title, style = BarnTypography.title, color = colors.primaryText)
                            Text(protocol.ingredientsSummary, style = BarnTypography.body, color = colors.secondaryText)
                            Text(protocol.steps, style = BarnTypography.label, color = colors.primaryText)
                        }
                    }
                }
            }
        }
    }
}
