package com.vghost.dairysathiapp.ui.trash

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object TrashTestTags {
    fun restoreButton(animalId: String) = "trash_restore_$animalId"
    fun deleteForeverButton(animalId: String) = "trash_delete_forever_$animalId"
    const val RENAME_INPUT = "trash_rename_input"
    const val CONFIRM_RENAME_BUTTON = "trash_confirm_rename_btn"
    const val DELETE_CONFIRM_INPUT = "trash_delete_confirm_input"
    const val CONFIRM_PURGE_BUTTON = "trash_confirm_purge_btn"
}

@Composable
fun TrashScreenContent(
    state: TrashState,
    onAction: (TrashAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(16.dp)
    ) {
        state.pendingRestoreCollision?.let { collision ->
            var renameText by remember(collision.animalId.value) {
                mutableStateOf(collision.suggestedName)
            }
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Name collision: ${collision.conflictingName}",
                        color = colors.primaryText,
                        style = BarnTypography.title
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = renameText,
                        onValueChange = { renameText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(TrashTestTags.RENAME_INPUT)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            onAction(TrashAction.ConfirmRestoreWithName(collision.animalId, renameText))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(TrashTestTags.CONFIRM_RENAME_BUTTON)
                    ) {
                        BarnText(textKey = BarnStringKeys.TRASH_RESTORE, style = BarnTypography.label)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        state.pendingPermanentDelete?.let { target ->
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    BarnText(textKey = BarnStringKeys.TRASH_CONFIRM_DELETE, style = BarnTypography.title)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.deleteConfirmInput,
                        onValueChange = { onAction(TrashAction.UpdateDeleteConfirmInput(it)) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(TrashTestTags.DELETE_CONFIRM_INPUT)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        enabled = state.canConfirmPermanentDelete && !state.isProcessing,
                        onClick = { onAction(TrashAction.ConfirmPermanentDelete) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(TrashTestTags.CONFIRM_PURGE_BUTTON)
                    ) {
                        BarnText(textKey = BarnStringKeys.TRASH_DELETE_FOREVER, style = BarnTypography.label)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (state.items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BarnText(textKey = BarnStringKeys.TRASH_EMPTY, style = BarnTypography.body)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.items, key = { it.animal.animalId.value }) { item ->
                    Surface(
                        color = colors.cardSurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = AnimalDomainRules.formatDisplayLabel(item.animal.name, item.animal.tagNumber),
                                color = colors.primaryText,
                                style = BarnTypography.title.copy(fontWeight = FontWeight.Bold),
                                maxLines = 2
                            )
                            Text(
                                text = "${item.remainingDays} days left",
                                color = colors.secondaryText,
                                style = BarnTypography.body
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = colors.canvas,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                                    shadowElevation = BarnDimens.ZeroElevation,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                                        .clickable { onAction(TrashAction.RequestRestore(item.animal.animalId)) }
                                        .testTag(TrashTestTags.restoreButton(item.animal.animalId.value))
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                        BarnText(textKey = BarnStringKeys.TRASH_RESTORE, style = BarnTypography.label)
                                    }
                                }
                                Surface(
                                    color = colors.canvas,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                                    shadowElevation = BarnDimens.ZeroElevation,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                                        .clickable { onAction(TrashAction.RequestPermanentDelete(item)) }
                                        .testTag(TrashTestTags.deleteForeverButton(item.animal.animalId.value))
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                                        BarnText(
                                            textKey = BarnStringKeys.TRASH_DELETE_FOREVER,
                                            style = BarnTypography.label
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
