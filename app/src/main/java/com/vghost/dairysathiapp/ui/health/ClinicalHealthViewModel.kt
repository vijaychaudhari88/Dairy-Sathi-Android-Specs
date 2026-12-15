package com.vghost.dairysathiapp.ui.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vghost.dairysathiapp.domain.health.ClinicalSeverity
import com.vghost.dairysathiapp.domain.health.IssueType
import com.vghost.dairysathiapp.domain.health.TreatmentOutcome
import com.vghost.dairysathiapp.domain.health.WithdrawalCalculator
import com.vghost.dairysathiapp.domain.repository.HealthRepository
import com.vghost.dairysathiapp.domain.repository.TreatmentRequest
import java.util.UUID
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class ClinicalHealthState(
    val selectedAnimalId: String = "",
    val selectedAnimalName: String = "",
    val treatmentEpochDay: Long = 0L,
    val onsetEpochDay: Long = 0L,
    val isDetailedMode: Boolean = false,
    val issueType: IssueType = IssueType.ILLNESS_DISEASE,
    val diagnosis: String = "",
    val selectedSeverity: ClinicalSeverity = ClinicalSeverity.MILD,
    val bodyTemperatureF: String = "",
    val selectedSymptoms: Set<String> = emptySet(),
    val treatmentType: String = "VETERINARY",
    val drugName: String = "",
    val dosage: String = "",
    val route: String = "IM",
    val vetName: String = "",
    val vetContactType: String = "FARM_VISIT",
    val vetPhone: String = "",
    val milkWithdrawalDays: String = "0",
    val meatWithdrawalDays: String = "0",
    val outcome: TreatmentOutcome = TreatmentOutcome.UNDER_TREATMENT,
    val followUpRequired: Boolean = false,
    val followUpEpochDay: Long? = null,
    val costRupees: String = "0",
    val isQuarantineInfectious: Boolean = false,
    val governmentReportingDone: Boolean = false,
    val showMortalityConfirmDialog: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) {
    val parsedTempF: Float?
        get() = bodyTemperatureF.toFloatOrNull()

    val effectiveSeverity: ClinicalSeverity
        get() {
            val temp = parsedTempF
            return if (temp != null && temp > 103.0f && selectedSeverity == ClinicalSeverity.MILD) {
                ClinicalSeverity.MODERATE
            } else {
                selectedSeverity
            }
        }

    val previewMilkWithdrawalEndEpochDay: Long?
        get() {
            val days = milkWithdrawalDays.toIntOrNull() ?: 0
            return if (days > 0) treatmentEpochDay + days else null
        }

    val previewMeatWithdrawalEndEpochDay: Long?
        get() {
            val days = meatWithdrawalDays.toIntOrNull() ?: 0
            return if (days > 0) treatmentEpochDay + days else null
        }
}

sealed interface ClinicalHealthAction {
    data class SelectAnimal(val id: String, val name: String, val todayEpochDay: Long) : ClinicalHealthAction
    data class ToggleDetailedMode(val detailed: Boolean) : ClinicalHealthAction
    data class SetIssueType(val issueType: IssueType) : ClinicalHealthAction
    data class SetDiagnosis(val diagnosis: String) : ClinicalHealthAction
    data class SetSeverity(val severity: ClinicalSeverity) : ClinicalHealthAction
    data class SetBodyTemperature(val tempF: String) : ClinicalHealthAction
    data class ToggleSymptom(val symptom: String) : ClinicalHealthAction
    data class SetTreatmentType(val type: String) : ClinicalHealthAction
    data class SetDrugName(val name: String) : ClinicalHealthAction
    data class SetDosage(val dosage: String) : ClinicalHealthAction
    data class SetRoute(val route: String) : ClinicalHealthAction
    data class SetMilkWithdrawalDays(val days: String) : ClinicalHealthAction
    data class SetMeatWithdrawalDays(val days: String) : ClinicalHealthAction
    data class SetOutcome(val outcome: TreatmentOutcome) : ClinicalHealthAction
    data object DismissMortalityDialog : ClinicalHealthAction
    data class SetCostRupees(val rupees: String) : ClinicalHealthAction
    data class SetQuarantineInfectious(val infectious: Boolean) : ClinicalHealthAction
    data class SaveTreatment(val nowEpochMs: Long = System.currentTimeMillis()) : ClinicalHealthAction
    data class DeleteTreatment(val id: String, val todayEpochDay: Long, val nowEpochMs: Long = System.currentTimeMillis()) : ClinicalHealthAction
    data class SetQuarantine(val animalId: String, val reason: String, val todayEpochDay: Long, val nowEpochMs: Long = System.currentTimeMillis()) : ClinicalHealthAction
    data class ClearQuarantine(val animalId: String, val todayEpochDay: Long, val clearanceNote: String, val nowEpochMs: Long = System.currentTimeMillis()) : ClinicalHealthAction
    data object ClearError : ClinicalHealthAction
}

sealed interface ClinicalHealthEvent {
    data object Saved : ClinicalHealthEvent
    data class Error(val message: String) : ClinicalHealthEvent
}

class ClinicalHealthViewModel(
    private val repository: HealthRepository,
    private val farmerId: String
) : ViewModel() {

    private val _state = MutableStateFlow(ClinicalHealthState())
    val state: StateFlow<ClinicalHealthState> = _state.asStateFlow()

    private val _events = Channel<ClinicalHealthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: ClinicalHealthAction) {
        when (action) {
            is ClinicalHealthAction.SelectAnimal -> {
                _state.value = _state.value.copy(
                    selectedAnimalId = action.id,
                    selectedAnimalName = action.name,
                    treatmentEpochDay = action.todayEpochDay,
                    onsetEpochDay = action.todayEpochDay
                )
            }
            is ClinicalHealthAction.ToggleDetailedMode -> _state.value = _state.value.copy(isDetailedMode = action.detailed)
            is ClinicalHealthAction.SetIssueType -> _state.value = _state.value.copy(issueType = action.issueType)
            is ClinicalHealthAction.SetDiagnosis -> _state.value = _state.value.copy(diagnosis = action.diagnosis)
            is ClinicalHealthAction.SetSeverity -> _state.value = _state.value.copy(selectedSeverity = action.severity)
            is ClinicalHealthAction.SetBodyTemperature -> _state.value = _state.value.copy(bodyTemperatureF = action.tempF)
            is ClinicalHealthAction.ToggleSymptom -> {
                val next = _state.value.selectedSymptoms.toMutableSet()
                if (!next.add(action.symptom)) next.remove(action.symptom)
                _state.value = _state.value.copy(selectedSymptoms = next)
            }
            is ClinicalHealthAction.SetTreatmentType -> _state.value = _state.value.copy(treatmentType = action.type)
            is ClinicalHealthAction.SetDrugName -> _state.value = _state.value.copy(drugName = action.name)
            is ClinicalHealthAction.SetDosage -> _state.value = _state.value.copy(dosage = action.dosage)
            is ClinicalHealthAction.SetRoute -> _state.value = _state.value.copy(route = action.route)
            is ClinicalHealthAction.SetMilkWithdrawalDays -> _state.value = _state.value.copy(milkWithdrawalDays = action.days)
            is ClinicalHealthAction.SetMeatWithdrawalDays -> _state.value = _state.value.copy(meatWithdrawalDays = action.days)
            is ClinicalHealthAction.SetOutcome -> {
                val needsConfirm = action.outcome == TreatmentOutcome.DIED || action.outcome == TreatmentOutcome.EUTHANIZED
                _state.value = _state.value.copy(
                    outcome = action.outcome,
                    showMortalityConfirmDialog = needsConfirm
                )
            }
            ClinicalHealthAction.DismissMortalityDialog -> _state.value = _state.value.copy(showMortalityConfirmDialog = false)
            is ClinicalHealthAction.SetCostRupees -> _state.value = _state.value.copy(costRupees = action.rupees)
            is ClinicalHealthAction.SetQuarantineInfectious -> _state.value = _state.value.copy(isQuarantineInfectious = action.infectious)
            ClinicalHealthAction.ClearError -> _state.value = _state.value.copy(errorMessage = null)
            is ClinicalHealthAction.SaveTreatment -> saveTreatment(action.nowEpochMs)
            is ClinicalHealthAction.DeleteTreatment -> deleteTreatment(action.id, action.todayEpochDay, action.nowEpochMs)
            is ClinicalHealthAction.SetQuarantine -> viewModelScope.launch {
                repository.setQuarantine(farmerId, action.animalId, action.reason, action.todayEpochDay, action.nowEpochMs)
            }
            is ClinicalHealthAction.ClearQuarantine -> viewModelScope.launch {
                repository.clearQuarantine(farmerId, action.animalId, action.todayEpochDay, action.clearanceNote, action.nowEpochMs)
            }
        }
    }

    private fun saveTreatment(nowEpochMs: Long) {
        val s = _state.value
        if (s.selectedAnimalId.isBlank() || s.diagnosis.isBlank()) {
            _state.value = s.copy(errorMessage = "MISSING_ANIMAL_OR_DIAGNOSIS")
            return
        }
        val costPaise = ((s.costRupees.toDoubleOrNull() ?: 0.0) * 100.0).toLong().coerceAtLeast(0L)
        val milkDays = s.milkWithdrawalDays.toIntOrNull()?.coerceAtLeast(0) ?: 0
        val meatDays = s.meatWithdrawalDays.toIntOrNull()?.coerceAtLeast(0) ?: 0

        viewModelScope.launch {
            _state.value = s.copy(isSaving = true, errorMessage = null)
            runCatching {
                repository.saveTreatment(
                    farmerId = farmerId,
                    request = TreatmentRequest(
                        id = UUID.randomUUID().toString(),
                        animalId = s.selectedAnimalId,
                        issueType = s.issueType,
                        diagnosis = s.diagnosis.trim(),
                        onsetEpochDay = s.onsetEpochDay,
                        treatmentEpochDay = s.treatmentEpochDay,
                        severity = s.effectiveSeverity,
                        symptomsJson = s.selectedSymptoms.joinToString(prefix = "[", postfix = "]") { "\"$it\"" },
                        bodyTemperatureF = s.parsedTempF,
                        treatmentType = s.treatmentType,
                        drugName = s.drugName.ifBlank { null },
                        dosage = s.dosage.ifBlank { null },
                        route = s.route.ifBlank { null },
                        vetName = s.vetName.ifBlank { null },
                        vetContactType = s.vetContactType.ifBlank { null },
                        vetPhone = s.vetPhone.ifBlank { null },
                        milkWithdrawalDays = milkDays,
                        meatWithdrawalDays = meatDays,
                        outcome = s.outcome,
                        followUpRequired = s.followUpRequired,
                        followUpEpochDay = s.followUpEpochDay,
                        costPaise = costPaise,
                        isQuarantineInfectious = s.isQuarantineInfectious,
                        governmentReportingDone = s.governmentReportingDone
                    ),
                    nowEpochMs = nowEpochMs
                ).getOrThrow()
            }.onSuccess {
                _state.value = _state.value.copy(isSaving = false, showMortalityConfirmDialog = false)
                _events.send(ClinicalHealthEvent.Saved)
            }.onFailure { err ->
                _state.value = _state.value.copy(isSaving = false, errorMessage = err.message ?: "SAVE_FAILED")
                _events.send(ClinicalHealthEvent.Error(err.message ?: "SAVE_FAILED"))
            }
        }
    }

    private fun deleteTreatment(id: String, todayEpochDay: Long, nowEpochMs: Long) {
        viewModelScope.launch {
            runCatching {
                repository.deleteTreatment(farmerId, id, todayEpochDay, nowEpochMs).getOrThrow()
            }.onFailure { err ->
                _state.value = _state.value.copy(errorMessage = err.message ?: "DELETE_BLOCKED")
            }
        }
    }
}
