package com.vghost.dairysathiapp.ui.animals

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.DehorningEligibility
import com.vghost.dairysathiapp.domain.model.HeatId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import java.io.File
import java.time.Instant
import java.time.ZoneId

object AnimalDetailTestTags {
    const val CARD_IDENTITY = "detail_card_identity"
    const val CARD_AGE_ACQUISITION = "detail_card_age"
    const val CARD_LINEAGE = "detail_card_lineage"
    const val CARD_SHED = "detail_card_shed"
    const val CARD_REPRO = "detail_card_repro"
    const val CARD_HEALTH_SAFETY = "detail_card_health"
    const val CARD_TAG_TIMELINE = "detail_card_tags_timeline"
    const val DEHORNING_BADGE = "detail_dehorning_badge"
    const val ARCHIVED_BANNER = "detail_archived_banner"
    const val DELETE_BUTTON = "detail_delete_button"
    const val PROFILE_STICKY_HEADER = "profile_sticky_header"
    const val PROFILE_AVATAR_FULLSCREEN = "profile_avatar_fullscreen"
    const val PROFILE_COPY_TAG = "profile_copy_tag"
    const val PROFILE_DAM_LINK = "profile_dam_link"
    const val PROFILE_SIRE_LINK = "profile_sire_link"
    const val PROFILE_HEALTH_GAUGE = "profile_health_gauge"
    const val PROFILE_REPLACE_TAG_BUTTON = "profile_replace_tag_button"
    fun offspringCardTag(animalId: String) = "profile_offspring_card_$animalId"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimalDetailScreenContent(
    state: AnimalDetailState,
    onAction: (AnimalDetailAction) -> Unit,
    onNavigateToAnimal: (AnimalId) -> Unit,
    onEditAnimal: (AnimalId) -> Unit,
    onQuickLogHealth: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val locale = LocalBarnLocale.current
    val animal = state.animal

    if (animal == null) {
        Column(
            modifier = modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Animal not found", style = BarnTypography.title, color = colors.primaryText)
        }
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Sticky compact header pinned above scrollable accordions (preserves >=50% viewport at w360dp @ 2.0x)
        Surface(
            color = colors.cardSurface,
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
            shadowElevation = BarnDimens.ZeroElevation,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(AnimalDetailTestTags.PROFILE_STICKY_HEADER)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AnimalDomainRules.formatDisplayLabel(animal.name, animal.tagNumber),
                        style = BarnTypography.title.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryText
                    )
                    Text(
                        text = "${animal.species.name} · ${animal.breed} · ${animal.sex.name}",
                        style = BarnTypography.label,
                        color = colors.secondaryText
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        if (state.isReadOnlyArchived) {
            BarnSectionCard(testTag = AnimalDetailTestTags.ARCHIVED_BANNER) {
                Text(
                    text = "ARCHIVED (Read-Only)",
                    style = BarnTypography.title,
                    color = colors.primaryText
                )
                Button(
                    onClick = { onAction(AnimalDetailAction.RestoreArchived) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.fabContainer, contentColor = colors.fabContent)
                ) {
                    Text("Restore to Active")
                }
            }
        }

        // Card 1: Identity & Hero
        BarnSectionCard(testTag = AnimalDetailTestTags.CARD_IDENTITY) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val bitmap = remember(animal.photoPath) {
                    animal.photoPath?.let { path ->
                        val f = File(path)
                        if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
                    }
                }
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = animal.name,
                        contentScale = ContentScale.Crop,
                        colorFilter = colors.mediaColorFilter,
                        modifier = Modifier.size(72.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = AnimalDomainRules.formatDisplayLabel(animal.name, animal.tagNumber),
                        style = BarnTypography.headline,
                        color = colors.primaryText
                    )
                    Text(
                        text = "${animal.species.name} · ${animal.breed} · ${animal.sex.name}",
                        style = BarnTypography.body,
                        color = colors.secondaryText
                    )
                }
            }
            if (animal.isQuarantined) {
                Text("QUARANTINED: Sale/Transfer Blocked", style = BarnTypography.label, color = colors.primaryText)
            }
            if (state.isUnderWithdrawal) {
                Text(
                    text = "દવા પ્રતિબંધ અવધિ · Withdrawal Lock (${state.withdrawalRemainingDays}d left)",
                    style = BarnTypography.label,
                    color = colors.primaryText
                )
            }
            if (!state.isReadOnlyArchived) {
                OutlinedButton(
                    onClick = { onEditAnimal(animal.animalId) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                ) {
                    Text("Edit Animal", color = colors.primaryText)
                }
            }
        }

        // Card 2: Age & Acquisition
        BarnSectionCard(testTag = AnimalDetailTestTags.CARD_AGE_ACQUISITION) {
            Text("Age & Acquisition", style = BarnTypography.title, color = colors.primaryText)
            val dobText = animal.dobEpochDay?.let { IndianLocaleFormatter.formatEpochDay(it) } ?: "Not recorded"
            Text("Mode: ${animal.ageEstimatorMode.name} · DOB: $dobText", style = BarnTypography.body, color = colors.secondaryText)
            val acqText = if (animal.acquisitionType.name == "PURCHASED") {
                val pDate = animal.purchaseDateEpochDay?.let { IndianLocaleFormatter.formatEpochDay(it) } ?: "-"
                val gf = if (state.isGrandfathered) "Grandfathered (>7d)" else "Within 7-day grace"
                "Purchased ($pDate) · $gf"
            } else {
                "Born on farm"
            }
            Text(acqText, style = BarnTypography.body, color = colors.secondaryText)
        }

        // Card 3: Lineage
        BarnSectionCard(testTag = AnimalDetailTestTags.CARD_LINEAGE) {
            Text("Lineage", style = BarnTypography.title, color = colors.primaryText)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    .testTag(AnimalDetailTestTags.PROFILE_DAM_LINK)
                    .clickable(enabled = state.mother != null) { state.mother?.let { onNavigateToAnimal(it.animalId) } },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mother: ${state.mother?.let { AnimalDomainRules.formatDisplayLabel(it.name, it.tagNumber) } ?: "Unknown"}",
                    style = BarnTypography.body,
                    color = colors.primaryText
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    .testTag(AnimalDetailTestTags.PROFILE_SIRE_LINK)
                    .clickable(enabled = state.father != null) { state.father?.let { onNavigateToAnimal(it.animalId) } },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Father: ${state.father?.let { AnimalDomainRules.formatDisplayLabel(it.name, it.tagNumber) } ?: "Unknown"}",
                    style = BarnTypography.body,
                    color = colors.primaryText
                )
            }
        }

        // Card 4: Shed & Group
        BarnSectionCard(testTag = AnimalDetailTestTags.CARD_SHED) {
            Text("Shed & Group", style = BarnTypography.title, color = colors.primaryText)
            Text("Current Shed: ${state.shedName ?: "Unassigned"}", style = BarnTypography.body, color = colors.secondaryText)
            OutlinedButton(
                onClick = { onAction(AnimalDetailAction.OpenShedPicker) },
                enabled = !state.isReadOnlyArchived,
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
            ) {
                Text("Change Shed", color = colors.primaryText)
            }
        }

        // Card 5: Reproductive Status (Hidden/Blocked for Sex.MALE)
        if (!state.isMaleExcluded) {
            BarnSectionCard(testTag = AnimalDetailTestTags.CARD_REPRO) {
                Text("Reproductive Status", style = BarnTypography.title, color = colors.primaryText)
                val statusLabel = reproDisplayLabel(animal.reproStatus, locale)
                Text("Current: $statusLabel", style = BarnTypography.body, color = colors.primaryText)
                state.expectedCalvingEpochDay?.let { calvingDay ->
                    val gestationDays = animal.species.standardGestationDays
                    Text(
                        text = "Expected Calving (+${gestationDays}d): ${IndianLocaleFormatter.formatEpochDay(calvingDay)}",
                        style = BarnTypography.label,
                        color = colors.secondaryText
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReproStatus.entries.forEach { st ->
                        OutlinedButton(
                            onClick = { onAction(AnimalDetailAction.UpdateReproStatus(st)) },
                            enabled = !state.isReadOnlyArchived,
                            modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                        ) {
                            Text(reproDisplayLabel(st, locale), color = colors.primaryText)
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("PROFILE_CARD5_TIMELINE"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Reproductive & Breeding Timeline",
                        style = BarnTypography.body.copy(fontWeight = FontWeight.Bold),
                        color = colors.primaryText
                    )
                    if (state.breedingTimeline.isEmpty()) {
                        Text(
                            text = "No breeding events recorded yet.",
                            style = BarnTypography.label,
                            color = colors.secondaryText
                        )
                    } else {
                        state.breedingTimeline.forEach { ev ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.canvas,
                                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                                shadowElevation = BarnDimens.ZeroElevation,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${ev.eventType} • ${IndianLocaleFormatter.formatEpochDay(ev.recordedAtEpochDay)}",
                                        style = BarnTypography.body.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.primaryText
                                    )
                                    val isAuto = ev.payloadJson.contains("\"isAutoGenerated\":true")
                                    val isConfirmed = ev.payloadJson.contains("\"userConfirmed\":true")
                                    val heatMissing = ev.payloadJson.contains("\"heatRecordMissing\":true")
                                    if (isAuto && !isConfirmed && ev.eventType == "HEAT") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("🤖 Auto", style = BarnTypography.label, color = colors.cautionText)
                                            OutlinedButton(
                                                onClick = { onAction(AnimalDetailAction.VerifyProxyHeat(HeatId(ev.eventId))) },
                                                enabled = !state.isReadOnlyArchived,
                                                modifier = Modifier
                                                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                                                    .testTag("TIMELINE_VERIFY_HEAT_${ev.eventId}"),
                                                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                                            ) {
                                                Text("✓ Verify", color = colors.primaryText)
                                            }
                                        }
                                    }
                                    if (heatMissing) {
                                        Text("⚠️ No heat recorded", style = BarnTypography.label, color = colors.cautionText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Card 1 Health Header (Score Pill, Quarantine Badge, Pinned Withdrawal Banner)
        com.vghost.dairysathiapp.ui.health.AnimalProfileCard1HealthHeader(
            healthScore = state.healthScore,
            isQuarantined = animal.isQuarantined,
            withdrawalEndEpochDay = animal.withdrawalEndEpochDay,
            todayEpochDay = java.time.LocalDate.now().toEpochDay(),
            locale = locale,
            modifier = Modifier.testTag(AnimalDetailTestTags.PROFILE_HEALTH_GAUGE)
        )

        // Card 5: Unified Health History Timeline
        com.vghost.dairysathiapp.ui.health.AnimalProfileCard5HealthTimeline(
            vaccinationCount = state.vaccinationCount,
            dewormingCount = state.dewormingCount,
            treatmentCount = state.treatmentCount,
            mastitisCount = state.mastitisCount,
            evpCount = state.evpCount,
            totalCostPaise = state.totalHealthCostPaise,
            items = state.healthTimelineItems,
            locale = locale,
            onQuickLogHealth = onQuickLogHealth
        )

        // Conditional Card 6: Offspring
        if (state.offspring.isNotEmpty()) {
            BarnSectionCard(testTag = "detail_card_offspring") {
                Text("Offspring (${state.offspring.size})", style = BarnTypography.title, color = colors.primaryText)
                state.offspring.forEach { child ->
                    OutlinedButton(
                        onClick = { onNavigateToAnimal(child.animalId) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                            .testTag(AnimalDetailTestTags.offspringCardTag(child.animalId.value)),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                    ) {
                        Text(
                            text = AnimalDomainRules.formatDisplayLabel(child.name, child.tagNumber),
                            color = colors.primaryText
                        )
                    }
                }
            }
        }

        // Card 6: Health & Safety Locks
        BarnSectionCard(testTag = AnimalDetailTestTags.CARD_HEALTH_SAFETY) {
            Text("Health & Safety Locks", style = BarnTypography.title, color = colors.primaryText)
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = colors.canvas,
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier.testTag(AnimalDetailTestTags.DEHORNING_BADGE)
            ) {
                val badgeText = when (state.dehorningEligibility) {
                    DehorningEligibility.ELIGIBLE -> "Dehorning (<30d Calf): ELIGIBLE"
                    DehorningEligibility.BLOCKED_BUFFALO -> "Dehorning: BLOCKED (Buffalo)"
                    DehorningEligibility.BLOCKED_AGE_OVER_30D -> "Dehorning: BLOCKED (>30d)"
                    DehorningEligibility.UNKNOWN_REQUIRES_DOB -> "Dehorning: UNKNOWN / REQUIRES DOB"
                }
                Text(badgeText, style = BarnTypography.label, color = colors.primaryText, modifier = Modifier.padding(10.dp))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onAction(AnimalDetailAction.ToggleQuarantine) },
                    enabled = !state.isReadOnlyArchived,
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                ) {
                    Text(if (animal.isQuarantined) "Clear Quarantine" else "Quarantine", color = colors.primaryText)
                }
                OutlinedButton(
                    onClick = {
                        if (state.isUnderWithdrawal) onAction(AnimalDetailAction.ClearWithdrawal)
                        else onAction(AnimalDetailAction.SetWithdrawalDays(5))
                    },
                    enabled = !state.isReadOnlyArchived,
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                ) {
                    Text(if (state.isUnderWithdrawal) "Clear Withdrawal" else "5d Withdrawal", color = colors.primaryText)
                }
            }
        }

        // Card 7: Tag History & Activity Timeline
        BarnSectionCard(testTag = AnimalDetailTestTags.CARD_TAG_TIMELINE) {
            Text("Tag History & Timeline", style = BarnTypography.title, color = colors.primaryText)
            Text(
                text = "Previous Tags: ${if (animal.previousTags.isEmpty()) "None" else animal.previousTags.joinToString(", ")}",
                style = BarnTypography.body,
                color = colors.secondaryText
            )
            OutlinedButton(
                onClick = { onAction(AnimalDetailAction.OpenReplaceTag) },
                enabled = !state.isReadOnlyArchived,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    .testTag(AnimalDetailTestTags.PROFILE_REPLACE_TAG_BUTTON),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
            ) {
                Text("Replace Tag", color = colors.primaryText)
            }
            state.activities.take(5).forEach { act ->
                val date = Instant.ofEpochMilli(act.occurredAt).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
                Text(
                    text = "${IndianLocaleFormatter.formatEpochDay(date)} · ${act.summaryKey}",
                    style = BarnTypography.body,
                    color = colors.secondaryText
                )
            }
        }

        OutlinedButton(
            onClick = { onAction(AnimalDetailAction.RequestSoftDelete) },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                .testTag(AnimalDetailTestTags.DELETE_BUTTON),
            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
        ) {
            Text("Move to 30-Day Trash", color = colors.primaryText)
        }
        Spacer(Modifier.height(72.dp))
        }
    }

    if (state.showReplaceTagDialog) {
        AlertDialog(
            onDismissRequest = { onAction(AnimalDetailAction.DismissReplaceTag) },
            containerColor = colors.cardSurface,
            titleContentColor = colors.primaryText,
            textContentColor = colors.primaryText,
            title = { Text("Replace Tag") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.replaceTagInput,
                        onValueChange = { onAction(AnimalDetailAction.UpdateReplaceTagInput(it)) },
                        label = { Text("New Tag Number") },
                        singleLine = true
                    )
                    state.replaceTagError?.let { Text(it, color = colors.primaryText) }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onAction(AnimalDetailAction.ConfirmReplaceTag) },
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                ) { Text("Save") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { onAction(AnimalDetailAction.DismissReplaceTag) },
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                ) { Text("Cancel") }
            }
        )
    }

    if (state.showShedPicker) {
        AlertDialog(
            onDismissRequest = { onAction(AnimalDetailAction.DismissShedPicker) },
            containerColor = colors.cardSurface,
            titleContentColor = colors.primaryText,
            textContentColor = colors.primaryText,
            title = { Text("Assign Shed") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.sheds.forEach { shed ->
                        OutlinedButton(
                            onClick = { onAction(AnimalDetailAction.AssignShed(ShedId(shed.shedId))) },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                        ) { Text(shed.name) }
                    }
                    OutlinedButton(
                        onClick = { onAction(AnimalDetailAction.AssignShed(null)) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    ) { Text("Unassigned") }
                }
            },
            confirmButton = {}
        )
    }

    if (state.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { onAction(AnimalDetailAction.DismissSoftDelete) },
            containerColor = colors.cardSurface,
            titleContentColor = colors.primaryText,
            textContentColor = colors.primaryText,
            title = { Text("Move to Trash?") },
            text = { Text("Recoverable for 30 days before permanent purge.") },
            confirmButton = {
                Button(
                    onClick = { onAction(AnimalDetailAction.ConfirmSoftDelete) },
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                ) { Text("Delete") }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { onAction(AnimalDetailAction.DismissSoftDelete) },
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                ) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun BarnSectionCard(
    testTag: String,
    content: @Composable () -> Unit
) {
    val colors = LocalBarnColors.current
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = colors.cardSurface,
        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
    }
}

private fun reproDisplayLabel(status: ReproStatus?, locale: BarnLocale): String = when (status) {
    ReproStatus.IN_HEAT -> when (locale) {
        BarnLocale.GU -> "વેતર (In Heat)"
        BarnLocale.HI -> "हीट (In Heat)"
        BarnLocale.EN -> "In Heat"
    }
    ReproStatus.BRED_AI -> "AI / Bred"
    ReproStatus.PREGNANT -> when (locale) {
        BarnLocale.GU -> "ગાભણ (Pregnant)"
        BarnLocale.HI -> "गाभिन (Pregnant)"
        BarnLocale.EN -> "Pregnant"
    }
    ReproStatus.DRY -> when (locale) {
        BarnLocale.GU -> "વસૂકેલ (Dry)"
        BarnLocale.HI -> "सूखी (Dry)"
        BarnLocale.EN -> "Dry"
    }
    ReproStatus.MILKING -> "Milking"
    ReproStatus.OPEN -> when (locale) {
        BarnLocale.GU -> "ખાલી (Open)"
        BarnLocale.HI -> "खुली (Open)"
        BarnLocale.EN -> "Open"
    }
    ReproStatus.BARREN -> when (locale) {
        BarnLocale.GU -> "બાંઝ (Barren)"
        BarnLocale.HI -> "बांझ (Barren)"
        BarnLocale.EN -> "Barren"
    }
    null -> "Not Set"
}
