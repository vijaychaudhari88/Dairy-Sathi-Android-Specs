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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vghost.dairysathiapp.domain.model.AiId
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.BullType
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.SemenType
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object AiFormTestTags {
    const val ANIMAL_PICKER = "AI_FORM_ANIMAL_PICKER"
    const val HEAT_REF = "AI_FORM_HEAT_REF"
    const val DATE_FIELD = "AI_FORM_DATE_FIELD"
    const val MODE_TOGGLE = "AI_FORM_MODE_TOGGLE"
    const val SIRE_TYPE = "AI_FORM_SIRE_TYPE"
    const val SEMEN_TYPE_CHIPS = "AI_FORM_SEMEN_TYPE_CHIPS"
    const val COST_FIELD = "AI_FORM_COST_FIELD"
    const val VWP_WARNING = "AI_FORM_VWP_WARNING"
    const val NIGHT_WARNING = "AI_FORM_NIGHT_WARNING"
    const val INBREEDING_BANNER = "AI_FORM_INBREEDING_BANNER"
    const val PROXY_HEAT_MODAL = "AI_FORM_PROXY_HEAT_MODAL"
    const val PROXY_AUTO_BTN = "AI_FORM_PROXY_AUTO_BTN"
    const val PROXY_SKIP_BTN = "AI_FORM_PROXY_SKIP_BTN"
    const val PROXY_MANUAL_BTN = "AI_FORM_PROXY_MANUAL_BTN"
    const val AUTO_FAIL_DIALOG = "AI_FORM_AUTO_FAIL_DIALOG"
    const val AUTO_FAIL_CONFIRM_BTN = "AI_FORM_AUTO_FAIL_CONFIRM_BTN"
    const val SAVE_BUTTON = "AI_FORM_SAVE_BUTTON"
}

@Composable
fun AiFormScreen(
    viewModel: AiFormViewModel,
    onBack: () -> Unit,
    onSaved: (AiId) -> Unit,
    onOpenManualHeat: (AnimalId) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAction(AiFormAction.FlushDraftNow)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is AiFormEvent.Saved -> onSaved(event.aiId)
                is AiFormEvent.NavigateToManualHeat -> onOpenManualHeat(event.animalId)
                is AiFormEvent.Error -> Unit
            }
        }
    }

    AiFormScreenContent(
        state = viewModel.state.value,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiFormScreenContent(
    state: AiFormState,
    onAction: (AiFormAction) -> Unit,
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
            if (state.inbreedingBlocked) {
                Surface(
                    color = colors.dangerContainer,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.dangerBorder),
                    shadowElevation = BarnDimens.ZeroElevation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(AiFormTestTags.INBREEDING_BANNER)
                ) {
                    BarnText(
                        textKey = BarnStringKeys.AI_INBREEDING_BLOCK,
                        color = colors.dangerText,
                        style = BarnTypography.body.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            BreedingModeToggleBar(
                mode = state.mode,
                toggleTag = AiFormTestTags.MODE_TOGGLE,
                onToggle = { onAction(AiFormAction.SetMode(it)) }
            )

            // 1. Female Picker + <45d VWP warning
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
                        .testTag(AiFormTestTags.ANIMAL_PICKER)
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
                    }
                }
                if (state.showVwpWarning) {
                    Spacer(modifier = Modifier.height(6.dp))
                    BarnText(
                        textKey = BarnStringKeys.AI_VWP_WARNING,
                        color = colors.cautionText,
                        modifier = Modifier.testTag(AiFormTestTags.VWP_WARNING)
                    )
                }
            }

            // 2. Heat Reference
            BreedingFormSectionCard(titleKey = BarnStringKeys.AI_HEAT_REF_LABEL) {
                Text(
                    text = state.linkedHeat?.let { IndianLocaleFormatter.formatEpochDay(it.heatDateEpochDay) } ?: "—",
                    style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryText,
                    modifier = Modifier.testTag(AiFormTestTags.HEAT_REF)
                )
            }

            // 3. AI Date + >48h warning
            BreedingFormSectionCard(titleKey = BarnStringKeys.HEAT_AI_BRED_LABEL) {
                Text(
                    text = IndianLocaleFormatter.formatEpochDay(state.aiDateEpochDay),
                    style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryText,
                    modifier = Modifier.testTag(AiFormTestTags.DATE_FIELD)
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0L to BarnStringKeys.BREEDING_DATE_TODAY,
                        1L to BarnStringKeys.BREEDING_DATE_YESTERDAY
                    ).forEach { (offset, key) ->
                        val target = state.todayEpochDay - offset
                        val selected = state.aiDateEpochDay == target
                        BreedingBarnChip(
                            selected = selected,
                            onClick = { onAction(AiFormAction.SetAiDate(target)) }
                        ) {
                            BarnText(
                                textKey = key,
                                color = if (selected) colors.fabContent else colors.primaryText
                            )
                        }
                    }
                }
                if (state.showOver48hWarning) {
                    Spacer(modifier = Modifier.height(6.dp))
                    BarnText(
                        textKey = BarnStringKeys.AI_DATE_OVER_48H_WARNING,
                        color = colors.cautionText
                    )
                }
            }

            if (state.mode == FormMode.DETAILED) {
                if (state.showNightWarning) {
                    BarnText(
                        textKey = BarnStringKeys.AI_NIGHT_TIME_WARNING,
                        color = colors.cautionText,
                        modifier = Modifier.testTag(AiFormTestTags.NIGHT_WARNING)
                    )
                }

                BreedingFormSectionCard(titleKey = BarnStringKeys.AI_SIRE_TYPE_LABEL) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(AiFormTestTags.SIRE_TYPE),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            BullType.REGISTERED_SEMEN to BarnStringKeys.AI_SIRE_REGISTERED,
                            BullType.LOCAL_BULL to BarnStringKeys.AI_SIRE_LOCAL_BULL
                        ).forEach { (type, key) ->
                            val selected = state.bullType == type
                            BreedingBarnChip(
                                selected = selected,
                                onClick = { onAction(AiFormAction.SetBullType(type)) }
                            ) {
                                BarnText(
                                    textKey = key,
                                    color = if (selected) colors.fabContent else colors.primaryText
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(AiFormTestTags.SEMEN_TYPE_CHIPS),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            SemenType.CONVENTIONAL to BarnStringKeys.AI_SEMEN_CONVENTIONAL,
                            SemenType.SEX_SORTED to BarnStringKeys.AI_SEMEN_SEX_SORTED
                        ).forEach { (type, key) ->
                            val selected = state.semenType == type
                            BreedingBarnChip(
                                selected = selected,
                                onClick = { onAction(AiFormAction.SetSemenType(type)) }
                            ) {
                                BarnText(
                                    textKey = key,
                                    color = if (selected) colors.fabContent else colors.primaryText
                                )
                            }
                        }
                    }
                }

                BreedingFormSectionCard(titleKey = BarnStringKeys.AI_COST_RUPEES_LABEL) {
                    OutlinedTextField(
                        value = state.costRupeesText,
                        onValueChange = { onAction(AiFormAction.SetCostRupees(it)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(AiFormTestTags.COST_FIELD)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        BreedingPrimarySaveButton(
            enabled = !state.isSaving && state.selectedAnimal != null && !state.inbreedingBlocked,
            tag = AiFormTestTags.SAVE_BUTTON,
            onClick = { onAction(AiFormAction.Submit) }
        )
    }

    if (showAnimalPicker) {
        EligibleFemalePickerSheet(
            females = state.eligibleFemales,
            onSelect = { onAction(AiFormAction.SelectAnimal(it)) },
            onDismiss = { showAnimalPicker = false }
        )
    }

    if (state.showProxyHeatModal) {
        AlertDialog(
            onDismissRequest = { onAction(AiFormAction.DismissProxyModal) },
            modifier = Modifier.testTag(AiFormTestTags.PROXY_HEAT_MODAL),
            containerColor = colors.cardSurface,
            titleContentColor = colors.primaryText,
            textContentColor = colors.primaryText,
            title = { BarnText(textKey = BarnStringKeys.AI_PROXY_MODAL_TITLE, style = BarnTypography.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BarnText(textKey = BarnStringKeys.AI_PROXY_MODAL_BODY)
                    BreedingBarnChip(
                        selected = true,
                        onClick = { onAction(AiFormAction.ChooseProxyAutoCreate) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(AiFormTestTags.PROXY_AUTO_BTN)
                    ) {
                        BarnText(textKey = BarnStringKeys.AI_PROXY_AUTO_BTN, color = colors.fabContent)
                    }
                    BreedingBarnChip(
                        selected = false,
                        onClick = { onAction(AiFormAction.ChooseProxySkip) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(AiFormTestTags.PROXY_SKIP_BTN)
                    ) {
                        BarnText(textKey = BarnStringKeys.AI_PROXY_SKIP_BTN)
                    }
                    BreedingBarnChip(
                        selected = false,
                        onClick = { onAction(AiFormAction.ChooseProxyManualHeat) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(AiFormTestTags.PROXY_MANUAL_BTN)
                    ) {
                        BarnText(textKey = BarnStringKeys.AI_PROXY_MANUAL_BTN)
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (state.showAutoFailDialog) {
        AlertDialog(
            onDismissRequest = { onAction(AiFormAction.DismissAutoFailDialog) },
            modifier = Modifier.testTag(AiFormTestTags.AUTO_FAIL_DIALOG),
            containerColor = colors.cardSurface,
            titleContentColor = colors.primaryText,
            textContentColor = colors.primaryText,
            title = { BarnText(textKey = BarnStringKeys.AI_AUTO_FAIL_TITLE, style = BarnTypography.title) },
            text = { BarnText(textKey = BarnStringKeys.AI_AUTO_FAIL_BODY) },
            confirmButton = {
                BreedingBarnChip(
                    selected = true,
                    onClick = { onAction(AiFormAction.ConfirmAutoFail) },
                    modifier = Modifier.testTag(AiFormTestTags.AUTO_FAIL_CONFIRM_BTN)
                ) {
                    BarnText(textKey = BarnStringKeys.AI_AUTO_FAIL_CONFIRM, color = colors.fabContent)
                }
            },
            dismissButton = {
                BreedingBarnChip(
                    selected = false,
                    onClick = { onAction(AiFormAction.DismissAutoFailDialog) }
                ) {
                    BarnText(textKey = BarnStringKeys.BREEDING_CANCEL)
                }
            }
        )
    }
}
