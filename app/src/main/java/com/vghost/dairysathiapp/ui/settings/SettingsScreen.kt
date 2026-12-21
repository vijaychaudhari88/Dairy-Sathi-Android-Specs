package com.vghost.dairysathiapp.ui.settings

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.DashboardSectionId
import com.vghost.dairysathiapp.domain.model.DashboardViewMode
import com.vghost.dairysathiapp.domain.model.FabPosition
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.ui.chrome.BarnHapticPattern
import com.vghost.dairysathiapp.ui.chrome.BarnHaptics
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.i18n.BarnStrings
import com.vghost.dairysathiapp.ui.i18n.BarnText
import com.vghost.dairysathiapp.ui.i18n.LocalBarnLocale
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTheme
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors
import com.vghost.dairysathiapp.ui.theme.LocalBarnTypography

object SettingsTestTags {
    const val SECTION_PROFILE = "settings_section_profile"
    const val SECTION_SHEDS = "settings_section_sheds"
    const val SECTION_APPEARANCE = "settings_section_appearance"
    const val SECTION_DASHBOARD_PREFS = "SETTINGS_DASHBOARD_PREFS"
    const val DASHBOARD_RESET_DEFAULT = "DASHBOARD_RESET_DEFAULT"
    const val SECTION_SECURITY = "settings_section_security"
    const val SECTION_BACKUP = "settings_section_backup"

    fun dashboardReorderUpTag(id: DashboardSectionId) = "DASHBOARD_REORDER_UP_${id.name}"
    fun dashboardReorderDownTag(id: DashboardSectionId) = "DASHBOARD_REORDER_DOWN_${id.name}"
    const val PREVIEW_CARD = "settings_appearance_preview_card"
    const val PREVIEW_TAG = "settings_appearance_preview_tag"
    const val PREVIEW_CURRENCY = "settings_appearance_preview_currency"
    const val PREVIEW_KPI = "settings_appearance_preview_kpi"
    const val PREVIEW_BADGE = "settings_appearance_preview_badge"

    fun themeChip(pref: BarnThemePreference) = "settings_theme_chip_${pref.name}"
    fun localeChip(locale: BarnLocale) = "settings_locale_chip_${locale.name}"
    fun fabSizeChip(size: FabSize) = "settings_fab_chip_${size.name}"
    fun formModeChip(mode: FormMode) = "settings_form_chip_${mode.name}"
    fun pinnedActionChip(id: String) = "settings_pinned_chip_$id"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreenContent(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val typography = LocalBarnTypography.current
    val locale = LocalBarnLocale.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val prefs = state.prefs
    val activeLocalePref = prefs?.let { p ->
        BarnLocale.entries.firstOrNull { it.tag == p.localeCode } ?: locale
    } ?: locale
    val activeFabSizePref = prefs?.let { p ->
        FabSize.entries.firstOrNull { it.name == p.fabSize } ?: FabSize.NORMAL
    } ?: FabSize.NORMAL
    val activeFormModePref = prefs?.let { p ->
        FormMode.entries.firstOrNull { it.name == p.formMode } ?: FormMode.QUICK
    } ?: FormMode.QUICK

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(BarnDimens.Space16),
        verticalArrangement = Arrangement.spacedBy(BarnDimens.Space12)
    ) {
        val statusText = state.statusKey?.let { BarnStrings.resolve(it, locale).text } ?: state.statusMessage
        statusText?.let { msg ->
            Surface(
                shape = RoundedCornerShape(BarnDimens.ChipRadius),
                color = colors.cardSurface,
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = msg,
                    style = typography.body,
                    color = colors.primaryText,
                    modifier = Modifier.padding(BarnDimens.Space12)
                )
            }
        }

        // 1. Farmer Profile
        SettingsCard(testTag = SettingsTestTags.SECTION_PROFILE) {
            Text("Farmer Profile", style = BarnTypography.title, color = colors.primaryText)
            OutlinedTextField(
                value = state.ownerNameInput,
                onValueChange = { onAction(SettingsAction.UpdateOwnerName(it)) },
                label = { Text("Owner Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.farmNameInput,
                onValueChange = { onAction(SettingsAction.UpdateFarmName(it)) },
                label = { Text("Farm Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.villageInput,
                onValueChange = { onAction(SettingsAction.UpdateVillage(it)) },
                label = { Text("Village") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            state.profileError?.let { Text(it, style = BarnTypography.label, color = colors.primaryText) }
            Button(
                onClick = { onAction(SettingsAction.SaveFarmerProfile) },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                colors = ButtonDefaults.buttonColors(containerColor = colors.fabContainer, contentColor = colors.fabContent)
            ) {
                Text("Save Profile")
            }
        }

        // 2. Sheds & Groups CRUD
        SettingsCard(testTag = SettingsTestTags.SECTION_SHEDS) {
            Text("Sheds & Groups", style = BarnTypography.title, color = colors.primaryText)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.newShedName,
                    onValueChange = { onAction(SettingsAction.UpdateNewShedName(it)) },
                    label = { Text("New Shed Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onAction(SettingsAction.AddShed) },
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.fabContainer, contentColor = colors.fabContent)
                ) {
                    Text("Add")
                }
            }
            state.shedError?.let { Text(it, style = BarnTypography.label, color = colors.primaryText) }
            state.sheds.forEach { shed ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(shed.name, style = BarnTypography.body, color = colors.primaryText)
                    OutlinedButton(
                        onClick = { onAction(SettingsAction.DeleteShed(ShedId(shed.shedId))) },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                    ) {
                        Text("Delete", color = colors.primaryText)
                    }
                }
            }
        }

        // 3. Unified Language & Display (100% localized + Live Preview Card)
        SettingsCard(testTag = SettingsTestTags.SECTION_APPEARANCE) {
            BarnText(
                textKey = BarnStringKeys.SETTINGS_LANGUAGE_DISPLAY_TITLE,
                style = typography.title,
                color = colors.primaryText
            )
            BarnText(
                textKey = BarnStringKeys.SETTINGS_THEME_LABEL,
                style = typography.label.copy(fontWeight = FontWeight.Bold),
                color = colors.secondaryText
            )
            BarnText(
                textKey = BarnStringKeys.SETTINGS_THEME_SCHEDULE_HINT,
                style = typography.badgeLabel,
                color = colors.secondaryText,
                maxLines = 3
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8)
            ) {
                BarnThemePreference.entries.forEach { pref ->
                    val selected = pref == state.activeThemePreference
                    val label = BarnStrings.resolve(BarnStrings.themePreferenceKey(pref), locale).text
                    SelectableDisplayChip(
                        label = label,
                        selected = selected,
                        testTag = SettingsTestTags.themeChip(pref),
                        onClick = {
                            BarnHaptics.perform(context, haptic, BarnHapticPattern.TAP)
                            onAction(SettingsAction.SetTheme(pref))
                        }
                    )
                }
            }

            // Embedded <100ms Live Preview Card
            if (state.activeResolvedTheme != null) {
                BarnTheme(themeMode = state.activeResolvedTheme, locale = locale) {
                    DisplayLivePreviewCard()
                }
            } else {
                DisplayLivePreviewCard()
            }

            BarnText(
                textKey = BarnStringKeys.SETTINGS_LANGUAGE_LABEL,
                style = typography.label.copy(fontWeight = FontWeight.Bold),
                color = colors.secondaryText
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8)
            ) {
                BarnLocale.entries.forEach { loc ->
                    val selected = loc == activeLocalePref
                    val label = BarnStrings.resolve(BarnStrings.localeKey(loc), locale).text
                    SelectableDisplayChip(
                        label = label,
                        selected = selected,
                        testTag = SettingsTestTags.localeChip(loc),
                        onClick = {
                            BarnHaptics.perform(context, haptic, BarnHapticPattern.TAP)
                            onAction(SettingsAction.SetLocale(loc))
                        }
                    )
                }
            }

            BarnText(
                textKey = BarnStringKeys.SETTINGS_FAB_SIZE_LABEL,
                style = typography.label.copy(fontWeight = FontWeight.Bold),
                color = colors.secondaryText
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8)
            ) {
                FabSize.entries.forEach { sz ->
                    val selected = sz == activeFabSizePref
                    val label = BarnStrings.resolve(BarnStrings.fabSizeKey(sz), locale).text
                    SelectableDisplayChip(
                        label = label,
                        selected = selected,
                        testTag = SettingsTestTags.fabSizeChip(sz),
                        onClick = {
                            BarnHaptics.perform(context, haptic, BarnHapticPattern.TAP)
                            onAction(SettingsAction.SetFabSize(sz))
                        }
                    )
                }
            }

            BarnText(
                textKey = BarnStringKeys.SETTINGS_FORM_MODE_LABEL,
                style = typography.label.copy(fontWeight = FontWeight.Bold),
                color = colors.secondaryText
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8)
            ) {
                FormMode.entries.forEach { fm ->
                    val selected = fm == activeFormModePref
                    val label = BarnStrings.resolve(BarnStrings.formModeKey(fm), locale).text
                    SelectableDisplayChip(
                        label = label,
                        selected = selected,
                        testTag = SettingsTestTags.formModeChip(fm),
                        onClick = {
                            BarnHaptics.perform(context, haptic, BarnHapticPattern.TAP)
                            onAction(SettingsAction.SetFormMode(fm))
                        }
                    )
                }
            }

            BarnText(
                textKey = BarnStringKeys.SETTINGS_PINNED_QUICK_ACTIONS_LABEL,
                style = typography.label.copy(fontWeight = FontWeight.Bold),
                color = colors.secondaryText
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8)
            ) {
                DefaultQuickActions.forEach { qa ->
                    val pinned = state.pinnedQuickActions.contains(qa.id)
                    val label = BarnStrings.resolve(BarnStrings.quickActionLabelKey(qa.id), locale).text
                    SelectableDisplayChip(
                        label = label,
                        selected = pinned,
                        testTag = SettingsTestTags.pinnedActionChip(qa.id),
                        onClick = {
                            if (pinned && state.pinnedQuickActions.size <= 3) {
                                BarnHaptics.perform(context, haptic, BarnHapticPattern.ERROR_LOCK)
                            } else {
                                BarnHaptics.perform(context, haptic, BarnHapticPattern.SAVE_CONFIRM)
                            }
                            onAction(SettingsAction.TogglePinnedQuickAction(qa.id))
                        }
                    )
                }
            }
        }

        // 3b. Dashboard Preferences (Distinct from Language & Display)
        SettingsCard(testTag = SettingsTestTags.SECTION_DASHBOARD_PREFS) {
            Text("Dashboard Preferences", style = BarnTypography.title, color = colors.primaryText)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8)
            ) {
                DashboardViewMode.entries.forEach { mode ->
                    val modeLabel = when (mode) {
                        DashboardViewMode.STANDARD -> "Std"
                        DashboardViewMode.COMPACT -> "Tight"
                        DashboardViewMode.ANALYTICS_FOCUS -> "Focus"
                    }
                    SelectableDisplayChip(
                        label = modeLabel,
                        selected = state.dashboardViewMode == mode,
                        testTag = "dashboard_view_mode_${mode.name}",
                        onClick = { onAction(SettingsAction.SetDashboardViewMode(mode)) }
                    )
                }
            }
            state.dashboardLayoutError?.let { err ->
                Text(err, style = BarnTypography.label, color = colors.dangerText)
            }
            state.dashboardLayout.forEachIndexed { index, section ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = section.id.name.replace('_', ' '),
                        style = typography.label,
                        color = if (section.visible) colors.primaryText else colors.secondaryText,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { onAction(SettingsAction.MoveDashboardSectionUp(section.id)) },
                            enabled = index > 0,
                            modifier = Modifier
                                .defaultMinSize(minWidth = BarnDimens.MinTouchTarget, minHeight = BarnDimens.MinTouchTarget)
                                .testTag(SettingsTestTags.dashboardReorderUpTag(section.id)),
                            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                        ) { Text("↑", color = colors.primaryText) }
                        OutlinedButton(
                            onClick = { onAction(SettingsAction.MoveDashboardSectionDown(section.id)) },
                            enabled = index < state.dashboardLayout.lastIndex,
                            modifier = Modifier
                                .defaultMinSize(minWidth = BarnDimens.MinTouchTarget, minHeight = BarnDimens.MinTouchTarget)
                                .testTag(SettingsTestTags.dashboardReorderDownTag(section.id)),
                            border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                        ) { Text("↓", color = colors.primaryText) }
                        Switch(
                            checked = section.visible,
                            onCheckedChange = { onAction(SettingsAction.ToggleDashboardSection(section.id)) }
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Show Fertility %", style = BarnTypography.body, color = colors.primaryText)
                Switch(
                    checked = state.showFertilityPct,
                    onCheckedChange = { onAction(SettingsAction.SetShowFertilityPct(it)) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Show Species Icons", style = BarnTypography.body, color = colors.primaryText)
                Switch(
                    checked = state.showSpeciesIcons,
                    onCheckedChange = { onAction(SettingsAction.SetShowSpeciesIcons(it)) }
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8)
            ) {
                FabPosition.entries.forEach { pos ->
                    SelectableDisplayChip(
                        label = "FAB ${pos.name}",
                        selected = state.fabPosition == pos,
                        testTag = "settings_fab_pos_${pos.name}",
                        onClick = { onAction(SettingsAction.SetFabPosition(pos)) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("FAB Context-Awareness", style = BarnTypography.body, color = colors.primaryText)
                Switch(
                    checked = state.fabContextAwareness,
                    onCheckedChange = { onAction(SettingsAction.SetFabContextAwareness(it)) }
                )
            }
            OutlinedButton(
                onClick = { onAction(SettingsAction.ResetDashboardLayout) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = BarnDimens.MinTouchTarget)
                    .testTag(SettingsTestTags.DASHBOARD_RESET_DEFAULT),
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
            ) {
                Text("Reset to Default Layout", color = colors.primaryText)
            }
        }

        // 4. App Lock & Biometric
        SettingsCard(testTag = SettingsTestTags.SECTION_SECURITY) {
            Text("App Lock & Biometric", style = BarnTypography.title, color = colors.primaryText)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.pinInput,
                    onValueChange = { onAction(SettingsAction.UpdatePinInput(it)) },
                    label = { Text("4-Digit PIN") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { onAction(SettingsAction.SavePin) },
                    modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.fabContainer, contentColor = colors.fabContent)
                ) { Text("Set PIN") }
            }
            state.pinError?.let { Text(it, style = BarnTypography.label, color = colors.primaryText) }
            Row(
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Biometric Unlock", style = BarnTypography.body, color = colors.primaryText)
                Switch(
                    checked = prefs?.biometricEnabled == true,
                    onCheckedChange = { onAction(SettingsAction.ToggleBiometric(it)) }
                )
            }
        }

        // 5. Backup & Restore
        SettingsCard(testTag = SettingsTestTags.SECTION_BACKUP) {
            Text("Backup & Restore", style = BarnTypography.title, color = colors.primaryText)
            Text(
                text = "Retention: ${prefs?.backupRetentionCount ?: 5} backups · Records: ${state.backupRecords.size}",
                style = BarnTypography.body,
                color = colors.secondaryText
            )
            Row(
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Google Drive Sync (drive.file)", style = BarnTypography.body, color = colors.primaryText)
                Switch(
                    checked = prefs?.driveBackupEnabled == true,
                    onCheckedChange = { onAction(SettingsAction.ToggleDriveBackup(it)) }
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onAction(SettingsAction.ExportBackupNow) },
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.fabContainer, contentColor = colors.fabContent)
                ) { Text("Export Now") }
                OutlinedButton(
                    onClick = { onAction(SettingsAction.RestoreLatestBackup) },
                    enabled = state.backupRecords.isNotEmpty(),
                    modifier = Modifier.weight(1f).defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                    border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                ) { Text("Restore Latest", color = colors.primaryText) }
            }
        }
        Spacer(Modifier.height(BarnDimens.Space16))
    }
}

@Composable
private fun SelectableDisplayChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalBarnColors.current
    val typography = LocalBarnTypography.current
    Surface(
        shape = RoundedCornerShape(BarnDimens.ChipRadius),
        color = if (selected) colors.primaryCtaContainer else colors.cardSurface,
        contentColor = if (selected) colors.primaryCtaContent else colors.primaryText,
        border = BorderStroke(
            width = if (selected || colors.isNightVision) BarnDimens.StructuralBorder else BarnDimens.CardBorder,
            color = if (selected || colors.isNightVision) colors.structuralBorder else colors.cardBorder
        ),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = Modifier
            .heightIn(min = BarnDimens.MinTouchTarget)
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = BarnDimens.Space12, vertical = BarnDimens.Space8),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (selected) "✓ $label" else label,
                style = typography.chipLabel.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = if (selected) colors.primaryCtaContent else colors.primaryText,
                maxLines = 2
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DisplayLivePreviewCard() {
    val colors = LocalBarnColors.current
    val typography = LocalBarnTypography.current
    Surface(
        shape = RoundedCornerShape(BarnDimens.CardRadius),
        color = colors.tileSurface,
        border = BorderStroke(
            width = if (colors.isNightVision) BarnDimens.StructuralBorder else BarnDimens.CardBorder,
            color = if (colors.isNightVision) colors.structuralBorder else colors.cardBorder
        ),
        shadowElevation = BarnDimens.ZeroElevation,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(SettingsTestTags.PREVIEW_CARD)
    ) {
        Column(
            modifier = Modifier.padding(BarnDimens.Space12),
            verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                BarnText(
                    textKey = BarnStringKeys.SETTINGS_PREVIEW_TITLE,
                    style = typography.label.copy(fontWeight = FontWeight.Bold),
                    color = colors.secondaryText
                )
                Surface(
                    shape = RoundedCornerShape(BarnDimens.ChipRadius),
                    color = colors.healthyContainer,
                    border = BorderStroke(BarnDimens.CardBorder, colors.healthyBorder),
                    shadowElevation = BarnDimens.ZeroElevation,
                    modifier = Modifier.testTag(SettingsTestTags.PREVIEW_BADGE)
                ) {
                    BarnText(
                        textKey = BarnStringKeys.SETTINGS_PREVIEW_BADGE_ACTIVE,
                        style = typography.label.copy(fontWeight = FontWeight.Bold),
                        color = colors.healthyText,
                        modifier = Modifier.padding(horizontal = BarnDimens.Space8, vertical = BarnDimens.Space4)
                    )
                }
            }
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(BarnDimens.Space12),
                verticalArrangement = Arrangement.spacedBy(BarnDimens.Space8),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(BarnDimens.ChipRadius),
                    color = colors.cardSurface,
                    border = BorderStroke(BarnDimens.CardBorder, colors.infoBorder),
                    shadowElevation = BarnDimens.ZeroElevation
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(BarnDimens.Space4)
                                .height(BarnDimens.Space48)
                                .background(colors.infoAccent)
                        )
                        Text(
                            text = "12",
                            style = typography.kpiTileDigit,
                            color = colors.primaryText,
                            modifier = Modifier
                                .padding(horizontal = BarnDimens.Space12, vertical = BarnDimens.Space4)
                                .testTag(SettingsTestTags.PREVIEW_KPI)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(BarnDimens.Space4)) {
                    Text(
                        text = "GJ-18-042",
                        style = typography.tagMono,
                        color = colors.primaryText,
                        modifier = Modifier.testTag(SettingsTestTags.PREVIEW_TAG)
                    )
                    Text(
                        text = IndianLocaleFormatter.formatPaise(Paise(15_000_000L)),
                        style = typography.currencyMono,
                        color = colors.primaryText,
                        modifier = Modifier.testTag(SettingsTestTags.PREVIEW_CURRENCY)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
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
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}
