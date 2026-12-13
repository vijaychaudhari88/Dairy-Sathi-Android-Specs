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
import com.vghost.dairysathiapp.domain.model.CalfBirthStatus
import com.vghost.dairysathiapp.domain.model.CalfCountType
import com.vghost.dairysathiapp.domain.model.CalvingId
import com.vghost.dairysathiapp.domain.model.CalvingType
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object CalvingFormTestTags {
    const val MOTHER_PICKER = "CALVING_FORM_MOTHER_PICKER"
    const val TYPE_CHIPS = "CALVING_FORM_TYPE_CHIPS"
    const val EASE_CHIPS = "CALVING_FORM_EASE_CHIPS"
    const val COMPLICATIONS = "CALVING_FORM_COMPLICATIONS"
    const val CALF_COUNT = "CALVING_FORM_CALF_COUNT"
    const val SAVE_BUTTON = "CALVING_FORM_SAVE_BUTTON"
}

@Composable
fun CalvingFormScreen(
    viewModel: CalvingFormViewModel,
    onBack: () -> Unit,
    onSaved: (CalvingId?) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CalvingFormEvent.Saved -> onSaved(event.calvingId)
                CalvingFormEvent.AbortionRecorded -> onSaved(null)
                is CalvingFormEvent.Error -> Unit
            }
        }
    }

    CalvingFormScreenContent(
        state = viewModel.state.value,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CalvingFormScreenContent(
    state: CalvingFormState,
    onAction: (CalvingFormAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    var showMotherPicker by remember { mutableStateOf(false) }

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
            if (state.isAbortionRoute) {
                Surface(
                    color = if (colors.isNightVision) Color(0xFF1A0505) else colors.cardSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                    shadowElevation = BarnDimens.ZeroElevation,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    BarnText(
                        textKey = BarnStringKeys.CALVING_ABORTION_ROUTE_WARN,
                        color = if (colors.isNightVision) Color(0xFFF59E0B) else Color(0xFFCA8A04),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // 1. Mother Selector
            BreedingFormSectionCard(titleKey = BarnStringKeys.BREEDING_SELECT_FEMALE) {
                val mother = state.selectedMother
                Surface(
                    color = colors.canvas,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                    shadowElevation = BarnDimens.ZeroElevation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                        .clickable { showMotherPicker = true }
                        .testTag(CalvingFormTestTags.MOTHER_PICKER)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val label = mother?.let {
                            if (it.tagNumber.isNullOrBlank()) it.name else "${it.name} (${it.tagNumber})"
                        } ?: "—"
                        Text(text = label, style = BarnTypography.body.copy(fontWeight = FontWeight.Bold), color = colors.primaryText)
                        Text(
                            text = IndianLocaleFormatter.formatEpochDay(state.calvingDateEpochDay),
                            style = BarnTypography.mono,
                            color = colors.secondaryText
                        )
                    }
                }
            }

            // 2. Calving Type
            BreedingFormSectionCard(titleKey = BarnStringKeys.CALVING_TYPE_LABEL) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().testTag(CalvingFormTestTags.TYPE_CHIPS),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        CalvingType.NORMAL to BarnStringKeys.CALVING_TYPE_NORMAL,
                        CalvingType.ASSISTED to BarnStringKeys.CALVING_TYPE_ASSISTED,
                        CalvingType.C_SECTION to BarnStringKeys.CALVING_TYPE_C_SECTION
                    ).forEach { (type, key) ->
                        val selected = state.calvingType == type
                        BreedingBarnChip(selected = selected, onClick = { onAction(CalvingFormAction.SetCalvingType(type)) }) {
                            BarnText(textKey = key, color = if (selected) colors.fabContent else colors.primaryText)
                        }
                    }
                }
            }

            // 3. Delivery Ease 1-5
            BreedingFormSectionCard(titleKey = BarnStringKeys.CALVING_EASE_LABEL) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().testTag(CalvingFormTestTags.EASE_CHIPS),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (1..5).forEach { ease ->
                        val selected = state.deliveryEase == ease
                        BreedingBarnChip(selected = selected, onClick = { onAction(CalvingFormAction.SetDeliveryEase(ease)) }) {
                            Text(
                                text = ease.toString(),
                                style = BarnTypography.mono.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) colors.fabContent else colors.primaryText
                            )
                        }
                    }
                }
            }

            // 4. Complications
            BreedingFormSectionCard(titleKey = BarnStringKeys.CALVING_COMPLICATIONS_LABEL) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().testTag(CalvingFormTestTags.COMPLICATIONS),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Retained placenta" to BarnStringKeys.CALVING_COMP_PLACENTA,
                        "Uterine prolapse" to BarnStringKeys.CALVING_COMP_PROLAPSE
                    ).forEach { (comp, key) ->
                        val selected = comp in state.complications
                        BreedingBarnChip(selected = selected, onClick = { onAction(CalvingFormAction.ToggleComplication(comp)) }) {
                            BarnText(textKey = key, color = if (selected) colors.fabContent else colors.primaryText)
                        }
                    }
                }
            }

            // 5. Calf Count (SINGLE vs TWIN)
            BreedingFormSectionCard(titleKey = BarnStringKeys.CALVING_COUNT_LABEL) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().testTag(CalvingFormTestTags.CALF_COUNT),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        CalfCountType.SINGLE to BarnStringKeys.CALVING_COUNT_SINGLE,
                        CalfCountType.TWIN to BarnStringKeys.CALVING_COUNT_TWIN
                    ).forEach { (count, key) ->
                        val selected = state.calfCountType == count
                        BreedingBarnChip(selected = selected, onClick = { onAction(CalvingFormAction.SetCalfCountType(count)) }) {
                            BarnText(textKey = key, color = if (selected) colors.fabContent else colors.primaryText)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                CalfInputBlock(
                    titleKey = BarnStringKeys.CALVING_CALF_1,
                    sex = state.calf1Sex,
                    birthStatus = state.calf1BirthStatus,
                    tag = state.calf1Tag,
                    onSexChange = { onAction(CalvingFormAction.SetCalf1Sex(it)) },
                    onBirthStatusChange = { onAction(CalvingFormAction.SetCalf1BirthStatus(it)) },
                    onTagChange = { onAction(CalvingFormAction.SetCalf1Tag(it)) }
                )

                if (state.calfCountType == CalfCountType.TWIN) {
                    Spacer(modifier = Modifier.height(10.dp))
                    CalfInputBlock(
                        titleKey = BarnStringKeys.CALVING_CALF_2,
                        sex = state.calf2Sex,
                        birthStatus = state.calf2BirthStatus,
                        tag = state.calf2Tag,
                        onSexChange = { onAction(CalvingFormAction.SetCalf2Sex(it)) },
                        onBirthStatusChange = { onAction(CalvingFormAction.SetCalf2BirthStatus(it)) },
                        onTagChange = { onAction(CalvingFormAction.SetCalf2Tag(it)) }
                    )
                }

                state.twinTagErrorKey?.let { errKey ->
                    Spacer(modifier = Modifier.height(6.dp))
                    BarnText(
                        textKey = errKey,
                        color = if (colors.isNightVision) Color(0xFFF59E0B) else Color(0xFFDC2626),
                        style = BarnTypography.label.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // 6. Colostrum & Cost
            BreedingFormSectionCard(titleKey = BarnStringKeys.CALVING_COLOSTRUM_LABEL) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "<2h" to BarnStringKeys.CALVING_COLOSTRUM_UNDER_2H,
                        "No" to BarnStringKeys.CALVING_COLOSTRUM_NO
                    ).forEach { (value, key) ->
                        val selected = state.colostrumFed == value
                        BreedingBarnChip(selected = selected, onClick = { onAction(CalvingFormAction.SetColostrumFed(value)) }) {
                            BarnText(textKey = key, color = if (selected) colors.fabContent else colors.primaryText)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = state.costRupeesText,
                    onValueChange = { onAction(CalvingFormAction.SetCostRupees(it)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        BreedingPrimarySaveButton(
            enabled = !state.isSaving && state.selectedMother != null && !state.dateBlocked && state.twinTagErrorKey == null,
            tag = CalvingFormTestTags.SAVE_BUTTON,
            onClick = { onAction(CalvingFormAction.Submit) }
        )
    }

    if (showMotherPicker) {
        EligibleFemalePickerSheet(
            females = state.eligibleMothers,
            onSelect = { onAction(CalvingFormAction.SelectMother(it)) },
            onDismiss = { showMotherPicker = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalfInputBlock(
    titleKey: String,
    sex: Sex,
    birthStatus: CalfBirthStatus,
    tag: String,
    onSexChange: (Sex) -> Unit,
    onBirthStatusChange: (CalfBirthStatus) -> Unit,
    onTagChange: (String) -> Unit
) {
    val colors = LocalBarnColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BarnText(textKey = titleKey, style = BarnTypography.label.copy(fontWeight = FontWeight.Bold))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Sex.FEMALE to BarnStringKeys.SEX_FEMALE,
                Sex.MALE to BarnStringKeys.SEX_MALE
            ).forEach { (s, key) ->
                val selected = sex == s
                BreedingBarnChip(selected = selected, onClick = { onSexChange(s) }) {
                    BarnText(textKey = key, color = if (selected) colors.fabContent else colors.primaryText)
                }
            }
            listOf(
                CalfBirthStatus.ALIVE_HEALTHY to BarnStringKeys.CALVING_CALF_ALIVE,
                CalfBirthStatus.STILLBORN to BarnStringKeys.CALVING_CALF_STILLBORN
            ).forEach { (st, key) ->
                val selected = birthStatus == st
                BreedingBarnChip(selected = selected, onClick = { onBirthStatusChange(st) }) {
                    BarnText(textKey = key, color = if (selected) colors.fabContent else colors.primaryText)
                }
            }
        }
        OutlinedTextField(
            value = tag,
            onValueChange = onTagChange,
            singleLine = true,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
        )
    }
}
