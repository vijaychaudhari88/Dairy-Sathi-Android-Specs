package com.vghost.dairysathiapp.ui.stubs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

@Composable
fun BreedingHealthStubScreen(modifier: Modifier = Modifier) {
    val colors = LocalBarnColors.current
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = colors.cardSurface,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Breeding & Health (Slice 1 Read-Only)", style = BarnTypography.title, color = colors.primaryText)
                Text(
                    "Gestation rules: Cow 280 days (min 250d), Buffalo 310 days (min 270d). Male animals are excluded from female breeding workflows.",
                    style = BarnTypography.body,
                    color = colors.secondaryText
                )
                Text(
                    "Active withdrawal & quarantine locks are enforced in Animal Profile and Home Alerts.",
                    style = BarnTypography.body,
                    color = colors.secondaryText
                )
            }
        }
    }
}

@Composable
fun EvpGuideStubScreen(modifier: Modifier = Modifier) {
    val colors = LocalBarnColors.current
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = colors.cardSurface,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("NDDB Ethno-Veterinary Practice (EVP) Guide", style = BarnTypography.title, color = colors.primaryText)
                Text(
                    "Read-only reference for supportive traditional care. Severe fever, bloat, mastitis, or acute distress requires a licensed veterinarian.",
                    style = BarnTypography.body,
                    color = colors.secondaryText
                )
            }
        }
    }
}

@Composable
fun HelpAboutStubScreen(modifier: Modifier = Modifier) {
    val colors = LocalBarnColors.current
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = colors.cardSurface,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dairy Sathi · Offline-First Barn Companion", style = BarnTypography.title, color = colors.primaryText)
                Text(
                    "100% offline Room SQLite WAL storage · Zero cloud cost · Gujarati, Hindi & English.",
                    style = BarnTypography.body,
                    color = colors.secondaryText
                )
            }
        }
    }
}
