package com.vghost.dairysathiapp.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

data class EligibleFemaleUi(
    val animalId: String,
    val name: String,
    val tagNumber: String?,
    val species: String,
    val daysOpen: Long,
    val fatherId: String?,
    val isPregnant: Boolean,
    val isBarren: Boolean,
    val daysPostCalving: Long?
)

@Composable
fun BreedingModeToggleBar(
    mode: FormMode,
    toggleTag: String,
    onToggle: (FormMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val nextMode = if (mode == FormMode.QUICK) FormMode.DETAILED else FormMode.QUICK
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BreedingBarnChip(
            selected = mode == FormMode.QUICK,
            onClick = { onToggle(FormMode.QUICK) },
            modifier = Modifier.weight(1f)
        ) {
            BarnText(
                textKey = BarnStringKeys.FORM_MODE_QUICK,
                color = if (mode == FormMode.QUICK) colors.fabContent else colors.primaryText,
                style = BarnTypography.label.copy(fontWeight = FontWeight.Bold)
            )
        }
        BreedingBarnChip(
            selected = mode == FormMode.DETAILED,
            onClick = { onToggle(nextMode) },
            modifier = Modifier
                .weight(1f)
                .testTag(toggleTag)
        ) {
            BarnText(
                textKey = BarnStringKeys.FORM_MODE_DETAILED,
                color = if (mode == FormMode.DETAILED) colors.fabContent else colors.primaryText,
                style = BarnTypography.label.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

@Composable
fun BreedingBarnChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = LocalBarnColors.current
    val bg = if (selected) colors.fabContainer else colors.cardSurface
    val fg = if (selected) colors.fabContent else colors.primaryText

    Surface(
        color = bg,
        contentColor = fg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier
            .defaultMinSize(minWidth = BarnDimens.MinTouchTarget, minHeight = BarnDimens.MinTouchTarget)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
            content()
        }
    }
}

@Composable
fun BreedingFormSectionCard(
    titleKey: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = LocalBarnColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            BarnText(textKey = titleKey, style = BarnTypography.title)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
fun BreedingPrimarySaveButton(
    enabled: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    // Sunlight Flat: #111827 fill + #FFFFFF contentColor (>= 17:1)
    // Night Vision: #F59E0B fill + #000000 contentColor
    Surface(
        color = colors.fabContainer,
        contentColor = colors.fabContent,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = colors.fabContent
            )
            Spacer(modifier = Modifier.width(8.dp))
            BarnText(
                textKey = BarnStringKeys.FORM_SAVE,
                color = colors.fabContent,
                style = BarnTypography.title.copy(
                    fontSize = 18.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EligibleFemalePickerSheet(
    females: List<EligibleFemaleUi>,
    onSelect: (AnimalId) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalBarnColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(females, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) females
        else females.filter {
            it.name.lowercase().contains(q) || (it.tagNumber?.lowercase()?.contains(q) == true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        scrimColor = colors.modalScrim,
        containerColor = colors.cardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BarnText(textKey = BarnStringKeys.BREEDING_SELECT_FEMALE, style = BarnTypography.title)
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                singleLine = true
            )
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.animalId }) { animal ->
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .clickable {
                                onSelect(AnimalId(animal.animalId))
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val label = if (animal.tagNumber.isNullOrBlank()) animal.name else "${animal.name} (${animal.tagNumber})"
                            Text(
                                text = label,
                                style = BarnTypography.body.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.primaryText
                            )
                            val badgeColor = when {
                                colors.isNightVision -> colors.brandAccent
                                animal.daysOpen >= 121L -> colors.dangerAccent
                                else -> colors.secondaryText
                            }
                            Text(
                                text = "${animal.daysOpen}d",
                                style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold),
                                color = badgeColor
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
