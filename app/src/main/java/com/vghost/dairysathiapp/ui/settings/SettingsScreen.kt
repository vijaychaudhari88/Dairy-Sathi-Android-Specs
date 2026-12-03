package com.vghost.dairysathiapp.ui.settings

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import com.vghost.dairysathiapp.ui.theme.BarnDimens
import com.vghost.dairysathiapp.ui.theme.BarnTypography
import com.vghost.dairysathiapp.ui.theme.LocalBarnColors

object SettingsTestTags {
    const val SECTION_PROFILE = "settings_section_profile"
    const val SECTION_SHEDS = "settings_section_sheds"
    const val SECTION_APPEARANCE = "settings_section_appearance"
    const val SECTION_SECURITY = "settings_section_security"
    const val SECTION_BACKUP = "settings_section_backup"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreenContent(
    state: SettingsState,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalBarnColors.current
    val prefs = state.prefs

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        state.statusMessage?.let { msg ->
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = colors.cardSurface,
                border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder),
                shadowElevation = BarnDimens.ZeroElevation,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(msg, style = BarnTypography.body, color = colors.primaryText, modifier = Modifier.padding(12.dp))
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

        // 3. Appearance, Locale, FAB, Form Mode & Quick Actions
        SettingsCard(testTag = SettingsTestTags.SECTION_APPEARANCE) {
            Text("Theme, Language & Controls", style = BarnTypography.title, color = colors.primaryText)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BarnThemeMode.entries.forEach { mode ->
                    OutlinedButton(
                        onClick = { onAction(SettingsAction.SetTheme(mode)) },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                    ) { Text(mode.name, color = colors.primaryText) }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BarnLocale.entries.forEach { loc ->
                    OutlinedButton(
                        onClick = { onAction(SettingsAction.SetLocale(loc)) },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                    ) { Text(loc.tag, color = colors.primaryText) }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FabSize.entries.forEach { sz ->
                    OutlinedButton(
                        onClick = { onAction(SettingsAction.SetFabSize(sz)) },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                    ) { Text("FAB: ${sz.name}", color = colors.primaryText) }
                }
                FormMode.entries.forEach { fm ->
                    OutlinedButton(
                        onClick = { onAction(SettingsAction.SetFormMode(fm)) },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                    ) { Text("Form: ${fm.name}", color = colors.primaryText) }
                }
            }
            Text("Pinned Quick Actions (min 3):", style = BarnTypography.label, color = colors.secondaryText)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DefaultQuickActions.forEach { qa ->
                    val pinned = state.pinnedQuickActions.contains(qa.id)
                    OutlinedButton(
                        onClick = { onAction(SettingsAction.TogglePinnedQuickAction(qa.id)) },
                        modifier = Modifier.defaultMinSize(minHeight = BarnDimens.MinTouchTarget),
                        border = BorderStroke(BarnDimens.StructuralBorder, colors.structuralBorder)
                    ) {
                        Text(if (pinned) "★ ${qa.id}" else qa.id, color = colors.primaryText)
                    }
                }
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
        Spacer(Modifier.height(72.dp))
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
