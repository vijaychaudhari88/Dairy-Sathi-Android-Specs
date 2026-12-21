package com.vghost.dairysathiapp.ui.animals

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.ui.chrome.BarnHapticPattern
import com.vghost.dairysathiapp.ui.chrome.BarnHaptics
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import java.io.File

object AnimalListTestTags {
    const val QUICK_STAT_TOTAL = "list_quick_stat_total"
    const val QUICK_STAT_ACTIVE = "list_quick_stat_active"
    const val QUICK_STAT_ALERTS = "list_quick_stat_alerts"
    const val SELECT_BUTTON = "list_select_button"
    const val BULK_BAR = "list_bulk_bar"
    const val BULK_VACCINATE = "list_bulk_vaccinate"
    const val BULK_DEWORM = "list_bulk_deworm"
    const val SHIMMER_SKELETON = "list_shimmer_skeleton"
    const val EMPTY_ADD_FIRST = "list_empty_add_first"
    fun tab(tab: AnimalTab) = "animal_list_tab_${tab.name}"
    fun row(animalId: String) = "animal_list_row_$animalId"
}

@Composable
fun AnimalListScreenContent(
    state: AnimalListState,
    onAction: (AnimalListAction) -> Unit,
    onAnimalClick: (AnimalId) -> Unit,
    modifier: Modifier = Modifier,
    onBulkVaccinate: (() -> Unit)? = null,
    onBulkDeworm: (() -> Unit)? = null,
    onAddFirstAnimal: (() -> Unit)? = null
) {
    val colors = LocalBarnColors.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val config = LocalConfiguration.current
    val stackSingleColumn = density.fontScale >= 1.8f && config.screenWidthDp < 400
    val reduceMotion = remember(context) { BarnHaptics.isReduceMotionEnabled(context) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(16.dp)
    ) {
        // 3-card Quick Stats bar (F-12 copy)
        if (stackSingleColumn) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickStatCard(
                    labelKey = BarnStringKeys.LIST_STAT_TOTAL,
                    count = state.totalCount,
                    onClick = { onAction(AnimalListAction.SelectTab(AnimalTab.ALL_ACTIVE)) },
                    modifier = Modifier.fillMaxWidth().testTag(AnimalListTestTags.QUICK_STAT_TOTAL)
                )
                QuickStatCard(
                    labelKey = BarnStringKeys.LIST_STAT_ACTIVE,
                    count = state.activeCount,
                    onClick = { onAction(AnimalListAction.SelectTab(AnimalTab.ALL_ACTIVE)) },
                    modifier = Modifier.fillMaxWidth().testTag(AnimalListTestTags.QUICK_STAT_ACTIVE)
                )
                QuickStatCard(
                    labelKey = BarnStringKeys.LIST_STAT_ALERTS,
                    count = state.alertAnimalCount,
                    onClick = { onAction(AnimalListAction.ToggleAlertsOnly) },
                    modifier = Modifier.fillMaxWidth().testTag(AnimalListTestTags.QUICK_STAT_ALERTS)
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickStatCard(
                    labelKey = BarnStringKeys.LIST_STAT_TOTAL,
                    count = state.totalCount,
                    onClick = { onAction(AnimalListAction.SelectTab(AnimalTab.ALL_ACTIVE)) },
                    modifier = Modifier.weight(1f).testTag(AnimalListTestTags.QUICK_STAT_TOTAL)
                )
                QuickStatCard(
                    labelKey = BarnStringKeys.LIST_STAT_ACTIVE,
                    count = state.activeCount,
                    onClick = { onAction(AnimalListAction.SelectTab(AnimalTab.ALL_ACTIVE)) },
                    modifier = Modifier.weight(1f).testTag(AnimalListTestTags.QUICK_STAT_ACTIVE)
                )
                QuickStatCard(
                    labelKey = BarnStringKeys.LIST_STAT_ALERTS,
                    count = state.alertAnimalCount,
                    onClick = { onAction(AnimalListAction.ToggleAlertsOnly) },
                    modifier = Modifier.weight(1f).testTag(AnimalListTestTags.QUICK_STAT_ALERTS)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bulk selection bar (Vaccination & Deworming ONLY)
        if (state.isSelectionMode) {
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(AnimalListTestTags.BULK_BAR)
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${state.selectedIds.size}",
                            color = colors.primaryText,
                            style = BarnTypography.title.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChipButton(
                                selected = false,
                                onClick = { onAction(AnimalListAction.SelectAllVisible) }
                            ) {
                                BarnText(textKey = BarnStringKeys.LIST_BULK_SELECT_ALL, style = BarnTypography.label)
                            }
                            FilterChipButton(
                                selected = false,
                                onClick = { onAction(AnimalListAction.ClearSelection) }
                            ) {
                                BarnText(textKey = BarnStringKeys.LIST_BULK_CLEAR, style = BarnTypography.label)
                            }
                            FilterChipButton(
                                selected = false,
                                onClick = { onAction(AnimalListAction.ExitSelectionMode) }
                            ) {
                                Text("X", color = colors.primaryText, style = BarnTypography.label)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilterChipButton(
                            selected = false,
                            onClick = { onBulkVaccinate?.invoke() },
                            modifier = Modifier.weight(1f).testTag(AnimalListTestTags.BULK_VACCINATE)
                        ) {
                            BarnText(textKey = BarnStringKeys.LIST_BULK_VACCINATE, style = BarnTypography.label)
                        }
                        FilterChipButton(
                            selected = false,
                            onClick = { onBulkDeworm?.invoke() },
                            modifier = Modifier.weight(1f).testTag(AnimalListTestTags.BULK_DEWORM)
                        ) {
                            BarnText(textKey = BarnStringKeys.LIST_BULK_DEWORM, style = BarnTypography.label)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Sticky Filter Tabs + [Select] button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(BarnDimens.InteractiveGap)
        ) {
            listOf(
                AnimalTab.ALL_ACTIVE to BarnStringKeys.LIST_TAB_ALL,
                AnimalTab.MILKING to BarnStringKeys.LIST_TAB_MILKING,
                AnimalTab.DRY_PREGNANT to BarnStringKeys.LIST_TAB_DRY_PREGNANT,
                AnimalTab.CALVES_YOUNG to BarnStringKeys.LIST_TAB_CALVES,
                AnimalTab.ARCHIVED to BarnStringKeys.LIST_TAB_ARCHIVED
            ).forEach { (tab, key) ->
                FilterChipButton(
                    selected = state.selectedTab == tab && !state.filter.alertsOnly,
                    onClick = { onAction(AnimalListAction.SelectTab(tab)) },
                    modifier = Modifier.testTag(AnimalListTestTags.tab(tab))
                ) {
                    BarnText(textKey = key, style = BarnTypography.label)
                }
            }
            FilterChipButton(
                selected = state.isSelectionMode,
                onClick = {
                    if (state.isSelectionMode) onAction(AnimalListAction.ExitSelectionMode)
                    else onAction(AnimalListAction.EnterSelectionMode)
                },
                modifier = Modifier.testTag(AnimalListTestTags.SELECT_BUTTON)
            ) {
                BarnText(textKey = BarnStringKeys.LIST_BULK_SELECT, style = BarnTypography.label)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Filter Chips: Cow/Buffalo, Alerts, Quarantined, Withdrawal
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(BarnDimens.InteractiveGap)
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
                selected = state.filter.alertsOnly,
                onClick = { onAction(AnimalListAction.ToggleAlertsOnly) }
            ) {
                BarnText(textKey = BarnStringKeys.LIST_FILTER_ALERTS, style = BarnTypography.label)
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

        if (state.isInitialLoading) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(6) {
                    ShimmerSkeletonCard(staticOnly = reduceMotion)
                }
            }
        } else if (state.items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    BarnText(textKey = BarnStringKeys.LIST_EMPTY, style = BarnTypography.body)
                    Surface(
                        color = colors.primaryCtaContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                        shadowElevation = BarnDimens.ZeroElevation,
                        modifier = Modifier
                            .defaultMinSize(minHeight = BarnDimens.PrimaryCtaHeight)
                            .clickable { onAddFirstAnimal?.invoke() }
                            .testTag(AnimalListTestTags.EMPTY_ADD_FIRST)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
                            BarnText(
                                textKey = BarnStringKeys.LIST_EMPTY_ADD_FIRST,
                                style = BarnTypography.label.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryCtaContent
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(state.items, key = { it.animal.animalId.value }) { item ->
                    AnimalListRow(
                        item = item,
                        isSelectionMode = state.isSelectionMode,
                        isSelected = item.animal.animalId in state.selectedIds,
                        onClick = {
                            if (state.isSelectionMode) {
                                onAction(AnimalListAction.ToggleSelectAnimal(item.animal.animalId))
                            } else {
                                onAnimalClick(item.animal.animalId)
                            }
                        },
                        onLongClick = {
                            BarnHaptics.perform(context, haptics, BarnHapticPattern.FAB_LONG_PRESS)
                            onAction(AnimalListAction.ToggleSelectAnimal(item.animal.animalId))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickStatCard(
    labelKey: String,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier
            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                color = colors.primaryText,
                style = BarnTypography.title.copy(fontWeight = FontWeight.Bold)
            )
            BarnText(textKey = labelKey, style = BarnTypography.label, color = colors.secondaryText)
        }
    }
}

@Composable
private fun ShimmerSkeletonCard(staticOnly: Boolean) {
    val colors = LocalBarnColors.current
    val fill = if (staticOnly) colors.shimmerBase else colors.shimmerHighlight
    Surface(
        color = colors.shimmerBase,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(BarnDimens.CardBorder, colors.cardBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = BarnDimens.ListRowMinHeight)
            .testTag(AnimalListTestTags.SHIMMER_SKELETON)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(fill, RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.fillMaxWidth(0.6f).height(14.dp).background(fill, RoundedCornerShape(4.dp)))
                Box(modifier = Modifier.fillMaxWidth(0.4f).height(12.dp).background(fill, RoundedCornerShape(4.dp)))
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AnimalListRow(
    item: AnimalListItem,
    isSelectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colors = LocalBarnColors.current
    val animal = item.animal
    val isArchived = animal.status == AnimalStatus.ARCHIVED
    val dotColor = when (item.alertSeverity) {
        AlertSeverity.RED -> colors.dangerAccent
        AlertSeverity.ORANGE -> colors.warningAccent
        AlertSeverity.YELLOW -> colors.cautionAccent
        null -> colors.healthyAccent
    }
    val rowAlpha = if (isArchived && !colors.isNightVision) 0.72f else 1f

    Surface(
        color = if (isSelected) colors.selectedPillContainer else colors.cardSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            BarnDimens.StructuralBorder,
            if (isSelected) colors.selectedPillContent else colors.structuralBorder
        ),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .alpha(rowAlpha)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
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
                    modifier = Modifier.size(64.dp)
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

            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(dotColor, CircleShape)
            )

            if (item.alertSeverity != null) {
                Spacer(modifier = Modifier.width(8.dp))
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

            if (isSelectionMode && isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Text("✓", color = colors.selectedPillContent, style = BarnTypography.title)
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
        color = if (selected) colors.selectedPillContainer else colors.canvas,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            BarnDimens.StructuralBorder,
            if (selected) colors.selectedPillContent else colors.dividerBorder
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
