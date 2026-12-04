package com.vghost.dairysathiapp.ui.animals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.model.TagConflict
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object AnimalFormTestTags {
    const val MODE_TOGGLE_QUICK = "animal_form_mode_quick"
    const val MODE_TOGGLE_DETAILED = "animal_form_mode_detailed"
    const val RESUME_DRAFT_BANNER = "animal_form_resume_draft"
    const val RESUME_DRAFT_BUTTON = "animal_form_resume_draft_btn"
    const val DISCARD_DRAFT_BUTTON = "animal_form_discard_draft_btn"
    const val NAME_FIELD = "animal_form_name"
    const val TAG_FIELD = "animal_form_tag"
    const val RESTORE_TRASH_TAG_BUTTON = "animal_form_restore_trash_tag"
    const val SECTION_IDENTITY = "animal_form_section_identity"
    const val SECTION_SPECIES_BREED = "animal_form_section_species_breed"
    const val SECTION_AGE = "animal_form_section_age"
    const val SECTION_LINEAGE = "animal_form_section_lineage"
    const val SECTION_SHED = "animal_form_section_shed"
    const val SECTION_ACQUISITION = "animal_form_section_acquisition"
    const val SECTION_REPRO_STATUS = "animal_form_section_repro"
    const val SECTION_HEALTH_SAFETY = "animal_form_section_health"
    const val SECTION_NOTES = "animal_form_section_notes"
    const val SAVE_BUTTON = "animal_form_save_btn"
}

@Composable
fun AnimalFormScreen(
    viewModel: AnimalFormViewModel,
    onBack: () -> Unit,
    onSaved: (AnimalId) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAction(AnimalFormAction.FlushDraftNow)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is AnimalFormEvent.Saved -> onSaved(event.animalId)
                is AnimalFormEvent.RestoredFromTrash -> Unit
                is AnimalFormEvent.Error -> Unit
            }
        }
    }

    AnimalFormScreenContent(
        state = viewModel.state.value,
        onAction = viewModel::onAction,
        onBack = onBack,
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimalFormScreenContent(
    state: AnimalFormState,
    onAction: (AnimalFormAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val locale = LocalBarnLocale.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BarnOptionButton(
                selected = state.mode == FormMode.QUICK,
                onClick = { onAction(AnimalFormAction.SetMode(FormMode.QUICK)) },
                modifier = Modifier
                    .weight(1f)
                    .testTag(AnimalFormTestTags.MODE_TOGGLE_QUICK)
            ) {
                BarnText(textKey = BarnStringKeys.FORM_MODE_QUICK, style = BarnTypography.label, color = LocalContentColor.current)
            }
            BarnOptionButton(
                selected = state.mode == FormMode.DETAILED,
                onClick = { onAction(AnimalFormAction.SetMode(FormMode.DETAILED)) },
                modifier = Modifier
                    .weight(1f)
                    .testTag(AnimalFormTestTags.MODE_TOGGLE_DETAILED)
            ) {
                BarnText(textKey = BarnStringKeys.FORM_MODE_DETAILED, style = BarnTypography.label, color = LocalContentColor.current)
            }
        }

        if (state.draftRestorable) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = colors.cardSurface,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(AnimalFormTestTags.RESUME_DRAFT_BANNER)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BarnOptionButton(
                        selected = true,
                        onClick = { onAction(AnimalFormAction.ResumeDraft) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag(AnimalFormTestTags.RESUME_DRAFT_BUTTON)
                    ) {
                        BarnText(textKey = BarnStringKeys.FORM_RESUME_DRAFT, style = BarnTypography.label, color = LocalContentColor.current)
                    }
                    BarnOptionButton(
                        selected = false,
                        onClick = { onAction(AnimalFormAction.DiscardDraft) },
                        modifier = Modifier.testTag(AnimalFormTestTags.DISCARD_DRAFT_BUTTON)
                    ) {
                        BarnText(textKey = BarnStringKeys.FORM_DISCARD_DRAFT, style = BarnTypography.label, color = LocalContentColor.current)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section 1: Identity & Photo
            FormSectionCard(
                titleKey = BarnStringKeys.FORM_NAME,
                tag = AnimalFormTestTags.SECTION_IDENTITY
            ) {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = { onAction(AnimalFormAction.SetName(it)) },
                    isError = state.nameError != null,
                    supportingText = state.nameError?.let { err -> { Text(err) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                        .testTag(AnimalFormTestTags.NAME_FIELD)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = state.tagNumber,
                    onValueChange = { onAction(AnimalFormAction.SetTagNumber(it)) },
                    label = { BarnText(textKey = BarnStringKeys.FORM_TAG, style = BarnTypography.label) },
                    isError = state.tagError != null || state.tagConflict !is TagConflict.None,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                        .onFocusChanged { focus ->
                            if (!focus.isFocused) onAction(AnimalFormAction.BlurTagNumber)
                        }
                        .testTag(AnimalFormTestTags.TAG_FIELD)
                )

                when (val conflict = state.tagConflict) {
                    is TagConflict.ExistsInActive -> Text(
                        text = "Duplicate active tag: ${conflict.displayLabel}",
                        color = colors.primaryText,
                        style = BarnTypography.body
                    )
                    is TagConflict.ExistsInArchived -> Text(
                        text = "Duplicate archived tag: ${conflict.displayLabel}",
                        color = colors.primaryText,
                        style = BarnTypography.body
                    )
                    is TagConflict.ExistsInTrash -> {
                        Text(
                            text = "Tag in 30-day Trash: ${conflict.displayLabel}",
                            color = colors.primaryText,
                            style = BarnTypography.body
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        BarnOptionButton(
                            selected = true,
                            onClick = { onAction(AnimalFormAction.RestoreTrashedTagConflict) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(AnimalFormTestTags.RESTORE_TRASH_TAG_BUTTON)
                        ) {
                            BarnText(
                                textKey = BarnStringKeys.FORM_RESTORE_FROM_TRASH,
                                style = BarnTypography.label,
                                color = LocalContentColor.current
                            )
                        }
                    }
                    TagConflict.None -> Unit
                }
            }

            // Section 2: Species, Breed & Sex
            FormSectionCard(
                titleKey = BarnStringKeys.FORM_SPECIES,
                tag = AnimalFormTestTags.SECTION_SPECIES_BREED
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BarnOptionButton(
                        selected = state.species == Species.COW,
                        enabled = !state.speciesLocked,
                        onClick = { onAction(AnimalFormAction.SetSpecies(Species.COW)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        BarnText(textKey = BarnStringKeys.SPECIES_COW, style = BarnTypography.label, color = LocalContentColor.current)
                    }
                    BarnOptionButton(
                        selected = state.species == Species.BUFFALO,
                        enabled = !state.speciesLocked,
                        onClick = { onAction(AnimalFormAction.SetSpecies(Species.BUFFALO)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        BarnText(textKey = BarnStringKeys.SPECIES_BUFFALO, style = BarnTypography.label, color = LocalContentColor.current)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.availableBreeds.forEach { breedOption ->
                        BarnOptionButton(
                            selected = state.breed == breedOption,
                            onClick = { onAction(AnimalFormAction.SetBreed(breedOption)) }
                        ) {
                            Text(
                                text = BarnStrings.breedLabel(breedOption, locale),
                                color = LocalContentColor.current,
                                style = BarnTypography.label
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BarnOptionButton(
                        selected = state.sex == Sex.FEMALE,
                        onClick = { onAction(AnimalFormAction.SetSex(Sex.FEMALE)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        BarnText(textKey = BarnStringKeys.SEX_FEMALE, style = BarnTypography.label, color = LocalContentColor.current)
                    }
                    BarnOptionButton(
                        selected = state.sex == Sex.MALE,
                        onClick = { onAction(AnimalFormAction.SetSex(Sex.MALE)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        BarnText(textKey = BarnStringKeys.SEX_MALE, style = BarnTypography.label, color = LocalContentColor.current)
                    }
                }
            }

            // Section 3: Age / Lactation
            FormSectionCard(
                titleKey = BarnStringKeys.FORM_AGE_MODE,
                tag = AnimalFormTestTags.SECTION_AGE
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AgeEstimatorMode.entries.forEach { modeOption ->
                        BarnOptionButton(
                            selected = state.ageEstimatorMode == modeOption,
                            onClick = { onAction(AnimalFormAction.SetAgeEstimatorMode(modeOption)) }
                        ) {
                            BarnText(
                                textKey = BarnStrings.ageEstimatorModeKey(modeOption),
                                style = BarnTypography.label,
                                color = LocalContentColor.current
                            )
                        }
                    }
                }
                if (state.ageEstimatorMode == AgeEstimatorMode.AGE_GROUP) {
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgeGroup.entries.forEach { grp ->
                            BarnOptionButton(
                                selected = state.ageGroup == grp,
                                onClick = { onAction(AnimalFormAction.SetAgeGroup(grp)) }
                            ) {
                                BarnText(
                                    textKey = BarnStrings.ageGroupKey(grp),
                                    style = BarnTypography.label,
                                    color = LocalContentColor.current
                                )
                            }
                        }
                    }
                }
            }

            if (state.mode == FormMode.DETAILED) {
                // Section 4: Lineage
                FormSectionCard(
                    titleKey = BarnStringKeys.FORM_LINEAGE,
                    tag = AnimalFormTestTags.SECTION_LINEAGE
                ) {
                    OutlinedTextField(
                        value = state.motherId?.value.orEmpty(),
                        onValueChange = { raw ->
                            onAction(AnimalFormAction.SetMotherId(raw.trim().takeIf { it.isNotEmpty() }?.let(::AnimalId)))
                        },
                        label = { BarnText(textKey = BarnStringKeys.FORM_MOTHER_ID, style = BarnTypography.label) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.fatherId?.value.orEmpty(),
                        onValueChange = { raw ->
                            onAction(AnimalFormAction.SetFatherId(raw.trim().takeIf { it.isNotEmpty() }?.let(::AnimalId)))
                        },
                        label = { BarnText(textKey = BarnStringKeys.FORM_FATHER_ID, style = BarnTypography.label) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    )
                }

                // Section 5: Shed
                FormSectionCard(
                    titleKey = BarnStringKeys.FORM_SHED,
                    tag = AnimalFormTestTags.SECTION_SHED
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.availableSheds.forEach { shed ->
                            BarnOptionButton(
                                selected = state.shedId?.value == shed.shedId,
                                onClick = { onAction(AnimalFormAction.SetShedId(ShedId(shed.shedId))) }
                            ) {
                                Text(shed.name, color = LocalContentColor.current, style = BarnTypography.label)
                            }
                        }
                    }
                }

                // Section 6: Acquisition
                FormSectionCard(
                    titleKey = BarnStringKeys.FORM_ACQUISITION,
                    tag = AnimalFormTestTags.SECTION_ACQUISITION
                ) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AcquisitionType.entries.forEach { acq ->
                            BarnOptionButton(
                                selected = state.acquisitionType == acq,
                                onClick = { onAction(AnimalFormAction.SetAcquisitionType(acq)) }
                            ) {
                                BarnText(
                                    textKey = BarnStrings.acquisitionTypeKey(acq),
                                    style = BarnTypography.label,
                                    color = LocalContentColor.current
                                )
                            }
                        }
                    }
                }

                // Section 7: Reproductive Baseline (strictly hidden for Sex.MALE)
                if (state.sex == Sex.FEMALE) {
                    FormSectionCard(
                        titleKey = BarnStringKeys.FORM_REPRO_STATUS,
                        tag = AnimalFormTestTags.SECTION_REPRO_STATUS
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ReproStatus.entries.forEach { repro ->
                                BarnOptionButton(
                                    selected = state.reproStatus == repro,
                                    onClick = { onAction(AnimalFormAction.SetReproStatus(repro)) }
                                ) {
                                    BarnText(
                                        textKey = BarnStrings.reproStatusKey(repro),
                                        style = BarnTypography.label,
                                        color = LocalContentColor.current
                                    )
                                }
                            }
                        }
                    }
                }

                // Section 8: Health & Safety Flags
                FormSectionCard(
                    titleKey = BarnStringKeys.FORM_HEALTH_SAFETY,
                    tag = AnimalFormTestTags.SECTION_HEALTH_SAFETY
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BarnText(textKey = BarnStringKeys.FORM_QUARANTINED, style = BarnTypography.body)
                        Switch(
                            checked = state.isQuarantined,
                            onCheckedChange = { onAction(AnimalFormAction.SetQuarantined(it)) }
                        )
                    }
                }

                // Section 9: Notes
                FormSectionCard(
                    titleKey = BarnStringKeys.FORM_NOTES,
                    tag = AnimalFormTestTags.SECTION_NOTES
                ) {
                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = { onAction(AnimalFormAction.SetNotes(it)) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom thumb-zone primary CTA (>= 72.dp height, 2.dp border, 0.dp shadow)
        val saveContainerColor = if (colors.isNightVision) colors.fabContainer else Color(0xFF2563EB)
        Surface(
            color = saveContainerColor,
            contentColor = colors.fabContent,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .clickable(enabled = !state.isSaving) { onAction(AnimalFormAction.Submit) }
                .testTag(AnimalFormTestTags.SAVE_BUTTON)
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
}

@Composable
private fun FormSectionCard(
    titleKey: String,
    tag: String,
    content: @Composable () -> Unit
) {
    val colors = LocalBarnColors.current
    Surface(
        color = colors.cardSurface,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            BarnText(textKey = titleKey, style = BarnTypography.title)
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun BarnOptionButton(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = LocalBarnColors.current
    val containerColor = when {
        selected && colors.isNightVision -> colors.fabContainer
        selected -> colors.primaryText
        else -> colors.cardSurface
    }
    val contentColor = if (selected) colors.fabContent else colors.primaryText
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            width = BarnDimens.StructuralBorder,
            color = if (selected) colors.structuralBorder else colors.dividerBorder
        ),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = modifier
            .defaultMinSize(minWidth = BarnDimens.MinTouchTarget, minHeight = BarnDimens.MinTouchTarget)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            content()
        }
    }
}
