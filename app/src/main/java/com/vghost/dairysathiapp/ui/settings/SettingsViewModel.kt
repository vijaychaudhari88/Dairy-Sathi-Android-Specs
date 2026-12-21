package com.vghost.dairysathiapp.ui.settings

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.vghost.dairysathiapp.data.backup.BackupExportFormat
import com.vghost.dairysathiapp.data.backup.LocalBackupManager
import com.vghost.dairysathiapp.data.backup.RestoreBackupResult
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.BackupRecordEntity
import com.vghost.dairysathiapp.data.local.entity.FarmerEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.local.entity.UserPreferencesEntity
import com.vghost.dairysathiapp.data.preferences.DisplayPreferenceStore
import com.vghost.dairysathiapp.data.repository.RoomAppLockRepository
import com.vghost.dairysathiapp.data.repository.RoomOnboardingRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.BarnLocale
import com.vghost.dairysathiapp.domain.model.BarnThemeMode
import com.vghost.dairysathiapp.domain.model.BarnThemePreference
import com.vghost.dairysathiapp.domain.model.DashboardLayoutCodec
import com.vghost.dairysathiapp.domain.model.DashboardSectionConfig
import com.vghost.dairysathiapp.domain.model.DashboardSectionId
import com.vghost.dairysathiapp.domain.model.DashboardViewMode
import com.vghost.dairysathiapp.domain.model.FabPosition
import com.vghost.dairysathiapp.domain.model.FabSize
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.domain.theme.ThemeScheduleResolver
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import com.vghost.dairysathiapp.ui.navigation.DefaultQuickActions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.File
import java.time.Clock
import java.util.UUID

data class SettingsState(
    val farmer: FarmerEntity? = null,
    val ownerNameInput: String = "",
    val farmNameInput: String = "",
    val villageInput: String = "",
    val coopNameInput: String = "",
    val profileError: String? = null,
    val prefs: UserPreferencesEntity? = null,
    val sheds: List<ShedEntity> = emptyList(),
    val newShedName: String = "",
    val shedError: String? = null,
    val backupRecords: List<BackupRecordEntity> = emptyList(),
    val pinnedQuickActions: List<String> = DefaultQuickActions.map { it.id },
    val pinInput: String = "",
    val pinError: String? = null,
    val statusMessage: String? = null,
    val statusKey: String? = null,
    val activeThemePreference: BarnThemePreference = BarnThemePreference.AUTO_SCHEDULE,
    val activeResolvedTheme: BarnThemeMode? = null,
    val dashboardViewMode: DashboardViewMode = DashboardViewMode.STANDARD,
    val dashboardLayout: List<DashboardSectionConfig> = DashboardLayoutCodec.defaultLayout(),
    val showFertilityPct: Boolean = true,
    val showSpeciesIcons: Boolean = true,
    val dashboardAlertCount: Int = 6,
    val fabPosition: FabPosition = FabPosition.RIGHT,
    val fabContextAwareness: Boolean = true,
    val dashboardLayoutError: String? = null
)

sealed interface SettingsAction {
    data class UpdateOwnerName(val value: String) : SettingsAction
    data class UpdateFarmName(val value: String) : SettingsAction
    data class UpdateVillage(val value: String) : SettingsAction
    data class UpdateCoopName(val value: String) : SettingsAction
    data object SaveFarmerProfile : SettingsAction
    data class UpdateNewShedName(val value: String) : SettingsAction
    data object AddShed : SettingsAction
    data class DeleteShed(val shedId: ShedId) : SettingsAction
    data class SetTheme(val preference: BarnThemePreference) : SettingsAction
    data class SetLocale(val locale: BarnLocale) : SettingsAction
    data class SetFabSize(val size: FabSize) : SettingsAction
    data class SetFormMode(val mode: FormMode) : SettingsAction
    data class TogglePinnedQuickAction(val actionId: String) : SettingsAction
    data class UpdatePinInput(val value: String) : SettingsAction
    data object SavePin : SettingsAction
    data class ToggleBiometric(val enabled: Boolean) : SettingsAction
    data class SetRetentionCount(val count: Int) : SettingsAction
    data class ToggleDriveBackup(val enabled: Boolean) : SettingsAction
    data object ExportBackupNow : SettingsAction
    data object RestoreLatestBackup : SettingsAction
    data class SetDashboardViewMode(val mode: DashboardViewMode) : SettingsAction
    data class ToggleDashboardSection(val id: DashboardSectionId) : SettingsAction
    data class MoveDashboardSectionUp(val id: DashboardSectionId) : SettingsAction
    data class MoveDashboardSectionDown(val id: DashboardSectionId) : SettingsAction
    data class SetShowFertilityPct(val show: Boolean) : SettingsAction
    data class SetShowSpeciesIcons(val show: Boolean) : SettingsAction
    data class SetDashboardAlertCount(val count: Int) : SettingsAction
    data class SetFabPosition(val position: FabPosition) : SettingsAction
    data class SetFabContextAwareness(val enabled: Boolean) : SettingsAction
    data object ResetDashboardLayout : SettingsAction
}

class SettingsViewModel(
    private val farmerId: FarmerId,
    private val onboardingRepo: RoomOnboardingRepository,
    private val shedRepo: RoomShedRepository,
    private val appLockRepo: RoomAppLockRepository,
    private val backupManager: LocalBackupManager,
    private val db: DairySathiDatabase,
    private val displayStore: DisplayPreferenceStore? = null,
    private val clock: Clock = Clock.systemDefaultZone()
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = mutableStateOf(SettingsState())
    val state: State<SettingsState> = _state

    init {
        scope.launch {
            val farmer = onboardingRepo.getFarmer(farmerId.value)
            if (farmer != null) {
                _state.value = _state.value.copy(
                    farmer = farmer,
                    ownerNameInput = farmer.ownerName,
                    farmNameInput = farmer.farmName.orEmpty(),
                    villageInput = farmer.village.orEmpty(),
                    coopNameInput = farmer.coopName.orEmpty()
                )
            }
            refreshBackups()
        }
        scope.launch {
            onboardingRepo.observePreferences().collectLatest { prefs ->
                if (prefs != null) {
                    val pinned = decodePinnedActions(prefs.pinnedQuickActionsJson)
                    val pref = if (displayStore != null) {
                        displayStore.snapshotFlow.value.themePreference
                    } else {
                        BarnThemePreference.fromPersisted(prefs.themeMode)
                    }
                    val resolved = displayStore?.activeThemeFlow?.value ?: ThemeScheduleResolver.resolve(pref, clock)
                    _state.value = _state.value.copy(
                        prefs = prefs,
                        pinnedQuickActions = pinned,
                        activeThemePreference = pref,
                        activeResolvedTheme = resolved,
                        dashboardViewMode = DashboardViewMode.fromPersisted(prefs.dashboardViewMode),
                        dashboardLayout = DashboardLayoutCodec.decode(prefs.dashboardLayoutJson),
                        showFertilityPct = prefs.showFertilityPct,
                        showSpeciesIcons = prefs.showSpeciesIcons,
                        dashboardAlertCount = prefs.dashboardAlertCount.coerceIn(3, 10),
                        fabPosition = FabPosition.fromPersisted(prefs.fabPosition),
                        fabContextAwareness = prefs.fabContextAwareness
                    )
                }
            }
        }
        if (displayStore != null) {
            scope.launch {
                displayStore.snapshotFlow.collectLatest { snap ->
                    _state.value = _state.value.copy(activeThemePreference = snap.themePreference)
                }
            }
            scope.launch {
                displayStore.activeThemeFlow.collectLatest { resolved ->
                    _state.value = _state.value.copy(activeResolvedTheme = resolved)
                }
            }
        }
        scope.launch {
            shedRepo.observeSheds(farmerId).collectLatest { sheds ->
                _state.value = _state.value.copy(sheds = sheds)
            }
        }
    }

    fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.UpdateOwnerName -> _state.value = _state.value.copy(ownerNameInput = action.value, profileError = null)
            is SettingsAction.UpdateFarmName -> _state.value = _state.value.copy(farmNameInput = action.value)
            is SettingsAction.UpdateVillage -> _state.value = _state.value.copy(villageInput = action.value)
            is SettingsAction.UpdateCoopName -> _state.value = _state.value.copy(coopNameInput = action.value)
            SettingsAction.SaveFarmerProfile -> saveProfile()
            is SettingsAction.UpdateNewShedName -> _state.value = _state.value.copy(newShedName = action.value, shedError = null)
            SettingsAction.AddShed -> addShed()
            is SettingsAction.DeleteShed -> deleteShed(action.shedId)
            is SettingsAction.SetTheme -> updateDisplayPreference {
                val pref = action.preference
                val resolved = displayStore?.resolveTheme(pref) ?: ThemeScheduleResolver.resolve(pref, clock)
                _state.value = _state.value.copy(
                    activeThemePreference = pref,
                    activeResolvedTheme = resolved,
                    statusKey = BarnStringKeys.SETTINGS_SAVED_DISPLAY,
                    statusMessage = null
                )
                if (displayStore != null) {
                    displayStore.updateThemePreference(pref).onFailure {
                        _state.value = _state.value.copy(
                            statusKey = null,
                            statusMessage = it.message ?: "Failed to save theme"
                        )
                    }
                } else {
                    db.preferencesDao().updateThemeMode(pref.name)
                }
            }
            is SettingsAction.SetLocale -> updateDisplayPreference {
                _state.value = _state.value.copy(
                    statusKey = BarnStringKeys.SETTINGS_SAVED_DISPLAY,
                    statusMessage = null
                )
                if (displayStore != null) {
                    displayStore.updateLocale(action.locale).onFailure {
                        _state.value = _state.value.copy(
                            statusKey = null,
                            statusMessage = it.message ?: "Failed to save language"
                        )
                    }
                } else {
                    db.preferencesDao().updateLocaleCode(action.locale.tag)
                }
            }
            is SettingsAction.SetFabSize -> updateDisplayPreference {
                _state.value = _state.value.copy(
                    statusKey = BarnStringKeys.SETTINGS_SAVED_DISPLAY,
                    statusMessage = null
                )
                if (displayStore != null) {
                    displayStore.updateFabSize(action.size).onFailure {
                        _state.value = _state.value.copy(
                            statusKey = null,
                            statusMessage = it.message ?: "Failed to save FAB size"
                        )
                    }
                } else {
                    db.preferencesDao().updateFabSize(action.size.name)
                }
            }
            is SettingsAction.SetFormMode -> updateDisplayPreference {
                _state.value = _state.value.copy(
                    statusKey = BarnStringKeys.SETTINGS_SAVED_DISPLAY,
                    statusMessage = null
                )
                if (displayStore != null) {
                    displayStore.updateFormMode(action.mode).onFailure {
                        _state.value = _state.value.copy(
                            statusKey = null,
                            statusMessage = it.message ?: "Failed to save form mode"
                        )
                    }
                } else {
                    db.preferencesDao().updateFormMode(action.mode.name)
                }
            }
            is SettingsAction.TogglePinnedQuickAction -> togglePinned(action.actionId)
            is SettingsAction.UpdatePinInput -> _state.value = _state.value.copy(pinInput = action.value.take(4), pinError = null)
            SettingsAction.SavePin -> savePin()
            is SettingsAction.ToggleBiometric -> toggleBiometric(action.enabled)
            is SettingsAction.SetRetentionCount -> updateDisplayPreference {
                db.preferencesDao().updateBackupRetentionCount(action.count.coerceIn(1, 10))
            }
            is SettingsAction.ToggleDriveBackup -> updateDisplayPreference {
                db.preferencesDao().updateDriveBackupEnabled(action.enabled)
            }
            SettingsAction.ExportBackupNow -> exportBackup()
            SettingsAction.RestoreLatestBackup -> restoreLatest()
            is SettingsAction.SetDashboardViewMode -> updateDisplayPreference {
                _state.value = _state.value.copy(dashboardViewMode = action.mode, dashboardLayoutError = null)
                if (displayStore != null) {
                    displayStore.updateDashboardViewMode(action.mode)
                } else {
                    db.preferencesDao().updateDashboardViewMode(action.mode.name)
                }
            }
            is SettingsAction.ToggleDashboardSection -> updateDisplayPreference {
                val updated = DashboardLayoutCodec.toggleVisibility(_state.value.dashboardLayout, action.id)
                if (updated == null) {
                    _state.value = _state.value.copy(dashboardLayoutError = "Minimum 2 sections must remain visible")
                } else {
                    _state.value = _state.value.copy(dashboardLayout = updated, dashboardLayoutError = null)
                    val encoded = DashboardLayoutCodec.encode(updated)
                    if (displayStore != null) displayStore.updateDashboardLayoutJson(encoded)
                    else db.preferencesDao().updateDashboardLayoutJson(encoded)
                }
            }
            is SettingsAction.MoveDashboardSectionUp -> updateDisplayPreference {
                val updated = DashboardLayoutCodec.moveUp(_state.value.dashboardLayout, action.id)
                _state.value = _state.value.copy(dashboardLayout = updated, dashboardLayoutError = null)
                val encoded = DashboardLayoutCodec.encode(updated)
                if (displayStore != null) displayStore.updateDashboardLayoutJson(encoded)
                else db.preferencesDao().updateDashboardLayoutJson(encoded)
            }
            is SettingsAction.MoveDashboardSectionDown -> updateDisplayPreference {
                val updated = DashboardLayoutCodec.moveDown(_state.value.dashboardLayout, action.id)
                _state.value = _state.value.copy(dashboardLayout = updated, dashboardLayoutError = null)
                val encoded = DashboardLayoutCodec.encode(updated)
                if (displayStore != null) displayStore.updateDashboardLayoutJson(encoded)
                else db.preferencesDao().updateDashboardLayoutJson(encoded)
            }
            is SettingsAction.SetShowFertilityPct -> updateDisplayPreference {
                _state.value = _state.value.copy(showFertilityPct = action.show)
                if (displayStore != null) displayStore.updateShowFertilityPct(action.show)
                else db.preferencesDao().updateShowFertilityPct(action.show)
            }
            is SettingsAction.SetShowSpeciesIcons -> updateDisplayPreference {
                _state.value = _state.value.copy(showSpeciesIcons = action.show)
                if (displayStore != null) displayStore.updateShowSpeciesIcons(action.show)
                else db.preferencesDao().updateShowSpeciesIcons(action.show)
            }
            is SettingsAction.SetDashboardAlertCount -> updateDisplayPreference {
                val clamped = action.count.coerceIn(3, 10)
                _state.value = _state.value.copy(dashboardAlertCount = clamped)
                if (displayStore != null) displayStore.updateDashboardAlertCount(clamped)
                else db.preferencesDao().updateDashboardAlertCount(clamped)
            }
            is SettingsAction.SetFabPosition -> updateDisplayPreference {
                _state.value = _state.value.copy(fabPosition = action.position)
                if (displayStore != null) displayStore.updateFabPosition(action.position)
                else db.preferencesDao().updateFabPosition(action.position.name)
            }
            is SettingsAction.SetFabContextAwareness -> updateDisplayPreference {
                _state.value = _state.value.copy(fabContextAwareness = action.enabled)
                if (displayStore != null) displayStore.updateFabContextAwareness(action.enabled)
                else db.preferencesDao().updateFabContextAwareness(action.enabled)
            }
            SettingsAction.ResetDashboardLayout -> updateDisplayPreference {
                val defaults = DashboardLayoutCodec.defaultLayout()
                _state.value = _state.value.copy(
                    dashboardLayout = defaults,
                    dashboardViewMode = DashboardViewMode.STANDARD,
                    showFertilityPct = true,
                    showSpeciesIcons = true,
                    dashboardAlertCount = 6,
                    dashboardLayoutError = null
                )
                val encoded = DashboardLayoutCodec.encode(defaults)
                if (displayStore != null) {
                    displayStore.updateDashboardLayoutJson(encoded)
                    displayStore.updateDashboardViewMode(DashboardViewMode.STANDARD)
                    displayStore.updateShowFertilityPct(true)
                    displayStore.updateShowSpeciesIcons(true)
                    displayStore.updateDashboardAlertCount(6)
                } else {
                    db.preferencesDao().updateDashboardLayoutJson(encoded)
                    db.preferencesDao().updateDashboardViewMode(DashboardViewMode.STANDARD.name)
                    db.preferencesDao().updateShowFertilityPct(true)
                    db.preferencesDao().updateShowSpeciesIcons(true)
                    db.preferencesDao().updateDashboardAlertCount(6)
                }
            }
        }
    }

    private fun saveProfile() {
        val owner = _state.value.ownerNameInput.trim()
        if (!AnimalDomainRules.validateOwnerName(owner)) {
            _state.value = _state.value.copy(profileError = "Owner name must be at least 2 characters")
            return
        }
        val current = _state.value.farmer ?: return
        val updated = current.copy(
            ownerName = owner,
            farmName = _state.value.farmNameInput.trim().ifBlank { null },
            village = _state.value.villageInput.trim().ifBlank { null },
            coopName = _state.value.coopNameInput.trim().ifBlank { null },
            updatedAt = System.currentTimeMillis()
        )
        scope.launch {
            db.farmerDao().upsert(updated)
            _state.value = _state.value.copy(farmer = updated, profileError = null, statusMessage = "Profile saved")
        }
    }

    private fun addShed() {
        val name = _state.value.newShedName.trim()
        if (name.isEmpty()) {
            _state.value = _state.value.copy(shedError = "Enter shed name")
            return
        }
        val nextOrder = (_state.value.sheds.maxOfOrNull { it.sortOrder } ?: -1) + 1
        val shed = ShedEntity(
            shedId = UUID.randomUUID().toString(),
            farmerId = farmerId.value,
            name = name,
            description = null,
            sortOrder = nextOrder
        )
        scope.launch {
            shedRepo.upsertShed(shed)
            _state.value = _state.value.copy(newShedName = "", shedError = null)
        }
    }

    private fun deleteShed(shedId: ShedId) {
        scope.launch {
            shedRepo.softDeleteShed(shedId, System.currentTimeMillis())
                .onSuccess { _state.value = _state.value.copy(shedError = null, statusMessage = "Shed deleted") }
                .onFailure { err -> _state.value = _state.value.copy(shedError = err.message ?: "Cannot delete shed") }
        }
    }

    private fun togglePinned(actionId: String) {
        val current = _state.value.pinnedQuickActions.toMutableList()
        if (current.contains(actionId)) {
            if (current.size <= 3) {
                _state.value = _state.value.copy(
                    statusKey = BarnStringKeys.SETTINGS_MIN_PINNED_ERROR,
                    statusMessage = "At least 3 quick actions must stay pinned"
                )
                return
            }
            current.remove(actionId)
        } else {
            current.add(actionId)
        }
        _state.value = _state.value.copy(pinnedQuickActions = current)
        val encoded = JSONArray(current).toString()
        updateDisplayPreference { db.preferencesDao().updatePinnedQuickActions(encoded) }
    }

    private fun savePin() {
        scope.launch {
            appLockRepo.configurePin(_state.value.pinInput)
                .onSuccess { _state.value = _state.value.copy(pinInput = "", pinError = null, statusMessage = "PIN saved") }
                .onFailure { err -> _state.value = _state.value.copy(pinError = err.message) }
        }
    }

    private fun toggleBiometric(enabled: Boolean) {
        scope.launch {
            appLockRepo.setBiometricEnabled(enabled)
                .onFailure { err -> _state.value = _state.value.copy(pinError = err.message) }
        }
    }

    private fun exportBackup() {
        scope.launch {
            backupManager.exportBackup(farmerId.value, LocalBackupManager.TYPE_MANUAL, BackupExportFormat.ZIP)
                .onSuccess {
                    refreshBackups()
                    _state.value = _state.value.copy(statusMessage = "Backup exported")
                }
                .onFailure { err ->
                    _state.value = _state.value.copy(statusMessage = err.message ?: "Backup failed")
                }
        }
    }

    private fun restoreLatest() {
        val latest = _state.value.backupRecords.firstOrNull() ?: return
        scope.launch {
            val res = backupManager.restoreFromBackup(farmerId.value, File(latest.filePath), latest.checksumSha256)
            if (res == RestoreBackupResult.Success) {
                displayStore?.reconcileFromDb()
            }
            val msg = when (res) {
                RestoreBackupResult.Success -> "Backup restored"
                is RestoreBackupResult.SchemaTooNew -> res.message
                RestoreBackupResult.ChecksumMismatch -> "Checksum mismatch"
                is RestoreBackupResult.RolledBack -> "Restore rolled back: ${res.cause.message}"
                is RestoreBackupResult.InvalidFormat -> res.message
            }
            _state.value = _state.value.copy(statusMessage = msg)
        }
    }

    private suspend fun refreshBackups() {
        val records = db.backupRecordDao().getForFarmer(farmerId.value)
        _state.value = _state.value.copy(backupRecords = records)
    }

    private fun updateDisplayPreference(block: suspend () -> Unit) {
        scope.launch {
            block()
        }
    }

    private fun decodePinnedActions(json: String): List<String> {
        val defaults = DefaultQuickActions.map { it.id }
        if (json.isBlank() || json == "[]") return defaults
        return runCatching {
            val arr = JSONArray(json)
            val parsed = List(arr.length()) { idx -> arr.getString(idx) }
            if (parsed.size >= 3) parsed else defaults
        }.getOrDefault(defaults)
    }

    fun close() {
        scope.cancel()
    }
}
