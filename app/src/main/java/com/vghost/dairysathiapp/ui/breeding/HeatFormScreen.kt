package com.vghost.dairysathiapp.ui.breeding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vghost.dairysathiapp.domain.model.AiWindowZone
import com.vghost.dairysathiapp.domain.model.CycleRegularity
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.HeatId
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.HeatTimePeriod
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object HeatFormTestTags {
    const val ANIMAL_PICKER = "HEAT_FORM_ANIMAL_PICKER"
    const val DATE_FIELD = "HEAT_FORM_DATE_FIELD"
    const val DATE_CHIPS = "HEAT_FORM_DATE_CHIPS"
    const val INTENSITY_CHIPS = "HEAT_FORM_INTENSITY_CHIPS"
    const val MODE_TOGGLE = "HEAT_FORM_MODE_TOGGLE"
    const val TIME_PERIOD_CHIPS = "HEAT_FORM_TIME_PERIOD_CHIPS"
    const val SYMPTOMS = "HEAT_FORM_SYMPTOMS"
    const val NOTES = "HEAT_FORM_NOTES"
    const val CYCLE_BADGE = "HEAT_FORM_CYCLE_BADGE"
    const val WMA_FORECAST = "HEAT_FORM_WMA_FORECAST"
    const val AI_WINDOW_CARD = "HEAT_FORM_AI_WINDOW_CARD"
    const val CATEGORY_C_DIALOG = "HEAT_FORM_CATEGORY_C_DIALOG"
    const val DRAFT_BANNER = "HEAT_FORM_DRAFT_BANNER"
    const val SAVE_BUTTON = "HEAT_FORM_SAVE_BUTTON"
}

@Composable
fun HeatFormScreen(
    viewModel: HeatFormViewModel,
    onBack: () -> Unit,
    onSaved: (HeatId) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAction(HeatFormAction.FlushDraftNow)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HeatFormEvent.Saved -> onSaved(event.heatId)
                is HeatFormEvent.Error -> Unit
            }
        }
    }

    HeatFormScreenContent(
        state = viewModel.state.value,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HeatFormScreenContent(
    state: HeatFormState,
    onAction: (HeatFormAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    var showAnimalPicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.draftRestorable) {
                Surface(
                    color = colors.cardSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                    shadowElevation = BarnDimens.ZeroElevation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(HeatFormTestTags.DRAFT_BANNER)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BarnText(
                            textKey = BarnStringKeys.FORM_RESUME_DRAFT,
                            modifier = Modifier.weight(1f)
                        )
                        BreedingBarnChip(
                            selected = true,
                            onClick = { onAction(HeatFormAction.ResumeDraft) }
                        ) {
                            BarnText(textKey = BarnStringKeys.FORM_RESUME_DRAFT, color = colors.fabContent)
                        }
                        BreedingBarnChip(
                            selected = false,
                            onClick = { onAction(HeatFormAction.DiscardDraft) }
                        ) {
                            BarnText(textKey = BarnStringKeys.FORM_DISCARD_DRAFT)
                        }
                    }
                }
            }

            BreedingModeToggleBar(
                mode = state.mode,
                toggleTag = HeatFormTestTags.MODE_TOGGLE,
                onToggle = { onAction(HeatFormAction.SetMode(it)) }
            )

            // 1. Searchable Active Female Picker
            BreedingFormSectionCard(titleKey = BarnStringKeys.BREEDING_SELECT_FEMALE) {
                val animal = state.selectedAnimal
                Surface(
                    color = colors.canvas,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                    shadowElevation = BarnDimens.ZeroElevation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                        .clickable { showAnimalPicker = true }
                        .testTag(HeatFormTestTags.ANIMAL_PICKER)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val label = animal?.let {
                            if (it.tagNumber.isNullOrBlank()) it.name else "${it.name} (${it.tagNumber})"
                        } ?: "—"
                        Text(
                            text = label,
                            style = BarnTypography.body.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryText
                        )
                        if (animal != null) {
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

            // 2. Heat Date + Quick Date Chips
            BreedingFormSectionCard(titleKey = BarnStringKeys.REPRO_IN_HEAT) {
                Text(
                    text = IndianLocaleFormatter.formatEpochDay(state.heatDateEpochDay),
                    style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryText,
                    modifier = Modifier.testTag(HeatFormTestTags.DATE_FIELD)
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(HeatFormTestTags.DATE_CHIPS),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0L to BarnStringKeys.BREEDING_DATE_TODAY,
                        1L to BarnStringKeys.BREEDING_DATE_YESTERDAY,
                        2L to BarnStringKeys.BREEDING_DATE_TWO_DAYS_AGO
                    ).forEach { (offset, key) ->
                        val target = state.todayEpochDay - offset
                        val selected = state.heatDateEpochDay == target
                        BreedingBarnChip(
                            selected = selected,
                            onClick = { onAction(HeatFormAction.SetHeatDate(target)) }
                        ) {
                            BarnText(
                                textKey = key,
                                color = if (selected) colors.fabContent else colors.primaryText
                            )
                        }
                    }
                }
                state.dateErrorKey?.let { errKey ->
                    Spacer(modifier = Modifier.height(6.dp))
                    BarnText(
                        textKey = errKey,
                        color = if (colors.isNightVision) colors.brandAccent else colors.dangerAccent,
                        style = BarnTypography.label.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // 3. Optional Intensity FlowRow
            BreedingFormSectionCard(titleKey = BarnStringKeys.HEAT_INTENSITY_LABEL) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(HeatFormTestTags.INTENSITY_CHIPS),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf(
                        HeatIntensity.NOT_SPECIFIED to BarnStringKeys.HEAT_INTENSITY_NOT_SPECIFIED,
                        HeatIntensity.STRONG to BarnStringKeys.HEAT_INTENSITY_STRONG,
                        HeatIntensity.VERY_STRONG to BarnStringKeys.HEAT_INTENSITY_VERY_STRONG,
                        HeatIntensity.MODERATE to BarnStringKeys.HEAT_INTENSITY_MODERATE,
                        HeatIntensity.WEAK to BarnStringKeys.HEAT_INTENSITY_WEAK,
                        HeatIntensity.SILENT to BarnStringKeys.HEAT_INTENSITY_SILENT
                    )
                    options.forEach { (intensity, key) ->
                        val selected = state.intensity == intensity
                        BreedingBarnChip(
                            selected = selected,
                            onClick = { onAction(HeatFormAction.SetIntensity(intensity)) }
                        ) {
                            BarnText(
                                textKey = key,
                                color = if (selected) colors.fabContent else colors.primaryText
                            )
                        }
                    }
                }
            }

            // Detailed Mode sections
            if (state.mode == FormMode.DETAILED) {
                BreedingFormSectionCard(titleKey = BarnStringKeys.HEAT_TIME_PERIOD_LABEL) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(HeatFormTestTags.TIME_PERIOD_CHIPS),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            HeatTimePeriod.MORNING to BarnStringKeys.HEAT_PERIOD_MORNING,
                            HeatTimePeriod.AFTERNOON to BarnStringKeys.HEAT_PERIOD_AFTERNOON,
                            HeatTimePeriod.EVENING to BarnStringKeys.HEAT_PERIOD_EVENING,
                            HeatTimePeriod.NIGHT to BarnStringKeys.HEAT_PERIOD_NIGHT
                        ).forEach { (period, key) ->
                            val selected = state.timePeriod == period
                            BreedingBarnChip(
                                selected = selected,
                                onClick = { onAction(HeatFormAction.SetTimePeriod(period)) }
                            ) {
                                BarnText(
                                    textKey = key,
                                    color = if (selected) colors.fabContent else colors.primaryText
                                )
                            }
                        }
                    }
                }

                BreedingFormSectionCard(titleKey = BarnStringKeys.HEAT_SYMPTOMS_LABEL) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(HeatFormTestTags.SYMPTOMS),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            "Standing Heat" to BarnStringKeys.HEAT_SYMPTOM_STANDING,
                            "Mucus Discharge" to BarnStringKeys.HEAT_SYMPTOM_MUCUS,
                            "Swollen Vulva" to BarnStringKeys.HEAT_SYMPTOM_VULVA,
                            "Restlessness" to BarnStringKeys.HEAT_SYMPTOM_RESTLESS,
                            "Reduced milk" to BarnStringKeys.HEAT_SYMPTOM_REDUCED_MILK
                        ).forEach { (symptom, key) ->
                            val selected = symptom in state.selectedSymptoms
                            BreedingBarnChip(
                                selected = selected,
                                onClick = { onAction(HeatFormAction.ToggleSymptom(symptom)) }
                            ) {
                                BarnText(
                                    textKey = key,
                                    color = if (selected) colors.fabContent else colors.primaryText
                                )
                            }
                        }
                    }
                }

                BreedingFormSectionCard(titleKey = BarnStringKeys.FORM_NOTES) {
                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = { onAction(HeatFormAction.SetNotes(it)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(HeatFormTestTags.NOTES)
                    )
                }
            }

            // Live Cycle Regularity, WMA Forecast & Night-Aware Optimal AI Window Card
            // Night Vision rule: zero #E3F2FD blue or #22C55E green -> use #1A0505 + #7F1D1D + #F59E0B/#FCA5A5
            val windowBg = if (colors.isNightVision) colors.cardSurface else colors.infoContainer
            val windowAccent = when {
                colors.isNightVision -> colors.brandAccent
                state.aiWindowZone == AiWindowZone.GREEN -> colors.healthyAccent
                state.aiWindowZone == AiWindowZone.YELLOW -> colors.cautionAccent
                else -> colors.dangerAccent
            }
            Surface(
                color = windowBg,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(HeatFormTestTags.AI_WINDOW_CARD)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BarnText(
                        textKey = BarnStringKeys.HEAT_AI_WINDOW_TITLE,
                        style = BarnTypography.title,
                        color = windowAccent
                    )
                    val regKey = when (state.cycleRegularity) {
                        CycleRegularity.REGULAR -> BarnStringKeys.HEAT_CYCLE_REGULAR
                        CycleRegularity.SLIGHTLY_IRREGULAR,
                        CycleRegularity.SHORT_CYCLE,
                        CycleRegularity.LONG_CYCLE -> BarnStringKeys.HEAT_CYCLE_SLIGHTLY_IRREGULAR
                        CycleRegularity.IRREGULAR -> BarnStringKeys.HEAT_CYCLE_IRREGULAR
                    }
                    BarnText(
                        textKey = regKey,
                        modifier = Modifier.testTag(HeatFormTestTags.CYCLE_BADGE)
                    )
                    state.predictedNextHeatEpochDay?.let { nextDay ->
                        Row(
                            modifier = Modifier.testTag(HeatFormTestTags.WMA_FORECAST),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            BarnText(textKey = BarnStringKeys.HEAT_WMA_FORECAST_LABEL)
                            Text(
                                text = "${IndianLocaleFormatter.formatEpochDay(nextDay)} (±${state.predictionConfidenceDays}d)",
                                style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold),
                                color = colors.primaryText
                            )
                        }
                    }
                    if (state.aiWindowNightShift) {
                        BarnText(
                            textKey = BarnStringKeys.HEAT_AI_WINDOW_NIGHT_SHIFT,
                            color = windowAccent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        BreedingPrimarySaveButton(
            enabled = !state.isSaving && state.selectedAnimal != null && state.dateErrorKey == null,
            tag = HeatFormTestTags.SAVE_BUTTON,
            onClick = { onAction(HeatFormAction.Submit) }
        )
    }

    if (showAnimalPicker) {
        EligibleFemalePickerSheet(
            females = state.eligibleFemales,
            onSelect = { onAction(HeatFormAction.SelectAnimal(it)) },
            onDismiss = { showAnimalPicker = false }
        )
    }

    if (state.showCategoryCPrompt) {
        AlertDialog(
            onDismissRequest = { onAction(HeatFormAction.DismissCategoryCPrompt) },
            modifier = Modifier.testTag(HeatFormTestTags.CATEGORY_C_DIALOG),
            containerColor = colors.cardSurface,
            titleContentColor = colors.primaryText,
            textContentColor = colors.primaryText,
            title = { BarnText(textKey = BarnStringKeys.HEAT_CATEGORY_C_TITLE, style = BarnTypography.title) },
            text = { BarnText(textKey = BarnStringKeys.HEAT_CATEGORY_C_BODY) },
            confirmButton = {
                BreedingBarnChip(
                    selected = true,
                    onClick = { onAction(HeatFormAction.ConfirmCategoryC) }
                ) {
                    BarnText(textKey = BarnStringKeys.HEAT_CATEGORY_C_CONFIRM, color = colors.fabContent)
                }
            },
            dismissButton = {
                BreedingBarnChip(
                    selected = false,
                    onClick = { onAction(HeatFormAction.DismissCategoryCPrompt) }
                ) {
                    BarnText(textKey = BarnStringKeys.BREEDING_CANCEL)
                }
            }
        )
    }
}
