package com.vghost.dairysathiapp.ui.animals

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import java.io.File

object AnimalListTestTags {
    fun tab(tab: AnimalTab) = "animal_list_tab_${tab.name}"
    fun row(animalId: String) = "animal_list_row_$animalId"
}

@Composable
fun AnimalListScreenContent(
    state: AnimalListState,
    onAction: (AnimalListAction) -> Unit,
    onAnimalClick: (AnimalId) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(16.dp)
    ) {
        // Sticky Filter Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                AnimalTab.ALL_ACTIVE to BarnStringKeys.LIST_TAB_ALL,
                AnimalTab.MILKING to BarnStringKeys.LIST_TAB_MILKING,
                AnimalTab.DRY_PREGNANT to BarnStringKeys.LIST_TAB_DRY_PREGNANT,
                AnimalTab.CALVES_YOUNG to BarnStringKeys.LIST_TAB_CALVES,
                AnimalTab.ARCHIVED to BarnStringKeys.LIST_TAB_ARCHIVED
            ).forEach { (tab, key) ->
                FilterChipButton(
                    selected = state.selectedTab == tab,
                    onClick = { onAction(AnimalListAction.SelectTab(tab)) },
                    modifier = Modifier.testTag(AnimalListTestTags.tab(tab))
                ) {
                    BarnText(textKey = key, style = BarnTypography.label)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Filter Chips: Cow/Buffalo, Shed, Quarantined, Withdrawal
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChipButton(
                selected = state.filter.species == Species.COW,
                onClick = { onAction(AnimalListAction.ToggleSpecies(Species.COW)) }
            ) {
                BarnText(textKey = BarnStringKeys.SPECIES_COW, style = BarnTypography.label)
            }
            FilterChipButton(
                selected = state.filter.species == Species.BUFFALO,
                onClick = { onAction(AnimalListAction.ToggleSpecies(Species.BUFFALO)) }
            ) {
                BarnText(textKey = BarnStringKeys.SPECIES_BUFFALO, style = BarnTypography.label)
            }
            FilterChipButton(
                selected = state.filter.quarantinedOnly,
                onClick = { onAction(AnimalListAction.ToggleQuarantined) }
            ) {
                BarnText(textKey = BarnStringKeys.FORM_QUARANTINED, style = BarnTypography.label)
            }
            FilterChipButton(
                selected = state.filter.withdrawalOnly,
                onClick = { onAction(AnimalListAction.ToggleWithdrawal) }
            ) {
                Text("Withdrawal", color = colors.primaryText, style = BarnTypography.label)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (state.items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BarnText(textKey = BarnStringKeys.LIST_EMPTY, style = BarnTypography.body)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.items, key = { it.animal.animalId.value }) { item ->
                    AnimalListRow(
                        item = item,
                        onClick = { onAnimalClick(item.animal.animalId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimalListRow(
    item: AnimalListItem,
    onClick: () -> Unit
) {
    val colors = LocalBarnColors.current
    val animal = item.animal
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clickable(onClick = onClick)
            .testTag(AnimalListTestTags.row(animal.animalId.value))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val bitmap = remember(animal.photoPath) {
                animal.photoPath?.let { path ->
                    val f = File(path)
                    if (f.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap() else null
                }
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap,
                    contentDescription = animal.name,
                    contentScale = ContentScale.Crop,
                    colorFilter = colors.mediaColorFilter,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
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

            if (item.alertSeverity != null) {
                Surface(
                    color = colors.canvas,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                    shadowElevation = BarnDimens.ZeroElevation
                ) {
                    Text(
                        text = item.alertSeverity.name,
                        color = colors.primaryText,
                        style = BarnTypography.label.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterChipButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = LocalBarnColors.current
    Surface(
        color = if (selected) colors.cardSurface else colors.canvas,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            BarnDimens.StructuralBorder,
            if (selected) colors.structuralBorder else colors.dividerBorder
        ),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier
            .defaultMinSize(minWidth = BarnDimens.MinTouchTarget, minHeight = BarnDimens.MinTouchTarget)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
