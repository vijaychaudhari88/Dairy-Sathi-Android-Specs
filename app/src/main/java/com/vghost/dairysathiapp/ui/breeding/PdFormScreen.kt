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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vghost.dairysathiapp.domain.model.PdId
import com.vghost.dairysathiapp.domain.model.PdTestOutcome
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.domain.rules.PdAndBreedingKpiCalculator.PdWindowStatus
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object PdFormTestTags {
    const val ANIMAL_PICKER = "PD_FORM_ANIMAL_PICKER"
    const val LINKED_AI = "PD_FORM_LINKED_AI"
    const val DATE_FIELD = "PD_FORM_DATE_FIELD"
    const val DAYS_POST_AI = "PD_FORM_DAYS_POST_AI"
    const val WINDOW_BANNER = "PD_FORM_WINDOW_BANNER"
    const val RESULT_CHIPS = "PD_FORM_RESULT_CHIPS"
    const val COST_FIELD = "PD_FORM_COST_FIELD"
    const val SAVE_BUTTON = "PD_FORM_SAVE_BUTTON"
}

@Composable
fun PdFormScreen(
    viewModel: PdFormViewModel,
    onBack: () -> Unit,
    onSaved: (PdId) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAction(PdFormAction.FlushDraftNow)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is PdFormEvent.Saved -> onSaved(event.pdId)
                is PdFormEvent.Error -> Unit
            }
        }
    }

    PdFormScreenContent(
        state = viewModel.state.value,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PdFormScreenContent(
    state: PdFormState,
    onAction: (PdFormAction) -> Unit,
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
            // 1. Animal Picker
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
                        .testTag(PdFormTestTags.ANIMAL_PICKER)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val label = animal?.let {
                            if (it.tagNumber.isNullOrBlank()) it.name else "${it.name} (${it.tagNumber})"
                        } ?: "—"
                        Text(text = label, style = BarnTypography.body.copy(fontWeight = FontWeight.Bold), color = colors.primaryText)
                    }
                }
            }

            // 2. Linked AI + Days Post-AI
            BreedingFormSectionCard(titleKey = BarnStringKeys.PD_LINKED_AI_LABEL) {
                val aiText = state.selectedAi?.let {
                    "AI ${IndianLocaleFormatter.formatEpochDay(it.aiDateEpochDay)} · ${it.sireId ?: it.bullType ?: "—"}"
                } ?: "—"
                Text(
                    text = aiText,
                    style = BarnTypography.body,
                    color = colors.primaryText,
                    modifier = Modifier.testTag(PdFormTestTags.LINKED_AI)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    BarnText(textKey = BarnStringKeys.PD_DAYS_POST_AI_LABEL)
                    Text(
                        text = "${state.daysPostAi}d",
                        style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryText,
                        modifier = Modifier.testTag(PdFormTestTags.DAYS_POST_AI)
                    )
                }
            }

            // 3. Temporal Window Banner (Night Vision zero-blue/green)
            val bannerKey = when (state.windowStatus) {
                PdWindowStatus.HARD_BLOCK -> BarnStringKeys.PD_WINDOW_HARD_BLOCK
                PdWindowStatus.CATEGORY_B_EARLY_WARNING -> BarnStringKeys.PD_WINDOW_EARLY_WARN
                PdWindowStatus.OPTIMAL -> BarnStringKeys.PD_WINDOW_OPTIMAL
                PdWindowStatus.LATE_WARN -> BarnStringKeys.PD_WINDOW_LATE_WARN
            }
            val bannerBg = if (colors.isNightVision) Color(0xFF1A0505) else colors.cardSurface
            val bannerAccent = when {
                colors.isNightVision -> Color(0xFFF59E0B)
                state.windowStatus == PdWindowStatus.HARD_BLOCK -> Color(0xFFDC2626)
                state.windowStatus == PdWindowStatus.OPTIMAL -> Color(0xFF16A34A)
                else -> Color(0xFFCA8A04)
            }
            Surface(
                color = bannerBg,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(PdFormTestTags.WINDOW_BANNER)
            ) {
                BarnText(
                    textKey = bannerKey,
                    color = bannerAccent,
                    style = BarnTypography.body.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(12.dp)
                )
            }

            if (state.windowStatus == PdWindowStatus.CATEGORY_B_EARLY_WARNING) {
                BreedingFormSectionCard(titleKey = BarnStringKeys.PD_OVERRIDE_REASON_LABEL) {
                    OutlinedTextField(
                        value = state.overrideReason,
                        onValueChange = { onAction(PdFormAction.SetOverrideReason(it)) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    )
                }
            }

            // 4. Test Date
            BreedingFormSectionCard(titleKey = BarnStringKeys.PD_CHECKUP_BADGE) {
                Text(
                    text = IndianLocaleFormatter.formatEpochDay(state.testDateEpochDay),
                    style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryText,
                    modifier = Modifier.testTag(PdFormTestTags.DATE_FIELD)
                )
            }

            // 5. Outcome Radio Cards + ECD & Dry Date
            BreedingFormSectionCard(titleKey = BarnStringKeys.PD_FORM_TITLE) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(PdFormTestTags.RESULT_CHIPS),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        PdTestOutcome.PREGNANT to BarnStringKeys.PD_OUTCOME_PREGNANT,
                        PdTestOutcome.NOT_PREGNANT to BarnStringKeys.PD_OUTCOME_NOT_PREGNANT,
                        PdTestOutcome.INCONCLUSIVE to BarnStringKeys.PD_OUTCOME_INCONCLUSIVE
                    ).forEach { (outcome, key) ->
                        val selected = state.outcome == outcome
                        BreedingBarnChip(
                            selected = selected,
                            onClick = { onAction(PdFormAction.SetOutcome(outcome)) }
                        ) {
                            BarnText(textKey = key, color = if (selected) colors.fabContent else colors.primaryText)
                        }
                    }
                }
                if (state.outcome == PdTestOutcome.PREGNANT) {
                    Spacer(modifier = Modifier.height(8.dp))
                    state.expectedCalvingEpochDay?.let { ecd ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BarnText(textKey = BarnStringKeys.PD_ECD_LABEL)
                            Text(text = IndianLocaleFormatter.formatEpochDay(ecd), style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold), color = colors.primaryText)
                        }
                    }
                    state.dryTargetEpochDay?.let { dry ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BarnText(textKey = BarnStringKeys.PD_DRY_DATE_LABEL)
                            Text(text = IndianLocaleFormatter.formatEpochDay(dry), style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold), color = colors.primaryText)
                        }
                    }
                }
            }

            // 6. Cost
            BreedingFormSectionCard(titleKey = BarnStringKeys.AI_COST_RUPEES_LABEL) {
                OutlinedTextField(
                    value = state.costRupeesText,
                    onValueChange = { onAction(PdFormAction.SetCostRupees(it)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                        .testTag(PdFormTestTags.COST_FIELD)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        BreedingPrimarySaveButton(
            enabled = !state.isSaving && state.selectedAnimal != null && !state.hardBlocked,
            tag = PdFormTestTags.SAVE_BUTTON,
            onClick = { onAction(PdFormAction.Submit) }
        )
    }

    if (showAnimalPicker) {
        EligibleFemalePickerSheet(
            females = state.eligibleFemales,
            onSelect = { onAction(PdFormAction.SelectAnimal(it)) },
            onDismiss = { showAnimalPicker = false }
        )
    }
}
