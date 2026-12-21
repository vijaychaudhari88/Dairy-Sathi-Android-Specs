package com.vghost.dairysathiapp.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object OfflineSearchTestTags {
    const val OVERLAY = "offline_search_overlay"
    const val SEARCH_INPUT = "offline_search_input"
    const val CLOSE_BUTTON = "offline_search_close"
    const val VOICE_STUB = "offline_search_voice_stub"
    const val QR_STUB = "offline_search_qr_stub"
    fun resultRow(animalId: String) = "offline_search_result_$animalId"
}

@Composable
fun OfflineSearchOverlay(
    state: OfflineSearchState,
    onAction: (OfflineSearchAction) -> Unit,
    onSelectAnimal: (AnimalId) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!state.isOpen) return
    val colors = LocalBarnColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(16.dp)
            .testTag(OfflineSearchTestTags.OVERLAY)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = { onAction(OfflineSearchAction.SetQuery(it)) },
                label = { BarnText(textKey = BarnStringKeys.SEARCH_HINT, style = BarnTypography.label) },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    .testTag(OfflineSearchTestTags.SEARCH_INPUT)
            )
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .defaultMinSize(minWidth = BarnDimens.MinTouchTarget, minHeight = BarnDimens.MinTouchTarget)
                    .clickable { onAction(OfflineSearchAction.Close) }
                    .testTag(OfflineSearchTestTags.CLOSE_BUTTON)
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    BarnText(textKey = BarnStringKeys.ACTION_BACK, style = BarnTypography.label)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = colors.tileMutedSurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(BarnDimens.CardBorder, colors.cardBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    .testTag(OfflineSearchTestTags.VOICE_STUB)
            ) {
                Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                    BarnText(
                        textKey = BarnStringKeys.SEARCH_VOICE_SLICE6_STUB,
                        style = BarnTypography.label,
                        color = colors.secondaryText
                    )
                }
            }
            Surface(
                color = colors.tileMutedSurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(BarnDimens.CardBorder, colors.cardBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    .testTag(OfflineSearchTestTags.QR_STUB)
            ) {
                Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                    BarnText(
                        textKey = BarnStringKeys.SEARCH_QR_SLICE6_STUB,
                        style = BarnTypography.label,
                        color = colors.secondaryText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (state.query.trim().length >= 2 && state.results.isEmpty() && !state.isSearching) {
            BarnText(textKey = BarnStringKeys.SEARCH_NO_RESULTS, style = BarnTypography.body)
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.results, key = { it.animalId.value }) { animal ->
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp)
                            .clickable {
                                onAction(OfflineSearchAction.Close)
                                onSelectAnimal(animal.animalId)
                            }
                            .testTag(OfflineSearchTestTags.resultRow(animal.animalId.value))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = AnimalDomainRules.formatDisplayLabel(animal.name, animal.tagNumber),
                                color = colors.primaryText,
                                style = BarnTypography.title.copy(fontWeight = FontWeight.Bold),
                                maxLines = 2
                            )
                            Text(
                                text = "${animal.species.name} · ${animal.breed}",
                                color = colors.secondaryText,
                                style = BarnTypography.body,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}
