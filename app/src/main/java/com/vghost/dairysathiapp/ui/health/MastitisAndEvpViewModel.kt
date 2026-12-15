package com.vghost.dairysathiapp.ui.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vghost.dairysathiapp.domain.health.CMTScore
import com.vghost.dairysathiapp.domain.health.ClinicalSeverity
import com.vghost.dairysathiapp.domain.health.EvpRedFlagInput
import com.vghost.dairysathiapp.domain.health.EvpSafetyGate
import com.vghost.dairysathiapp.domain.health.MastitisSeverity
import com.vghost.dairysathiapp.domain.health.QuarterClinicalState
import com.vghost.dairysathiapp.domain.health.QuarterCode
import com.vghost.dairysathiapp.domain.health.ValidationResult
import com.vghost.dairysathiapp.domain.repository.EvpLogRequest
import com.vghost.dairysathiapp.domain.repository.HealthRepository
import com.vghost.dairysathiapp.domain.repository.MastitisRequest
import com.vghost.dairysathiapp.services.EvpProtocolItem
import java.util.UUID
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class MastitisAndEvpState(
    val selectedAnimalId: String = "a1",
    val selectedAnimalName: String = "",
    val todayEpochDay: Long = 0L,
    val priorMastitisEpisodes: Int = 0,
    val activeQuarter: QuarterCode = QuarterCode.LF,
    val quarterCmts: Map<QuarterCode, CMTScore> = QuarterCode.entries.associateWith { CMTScore.NEGATIVE },
    val quarterStates: Map<QuarterCode, QuarterClinicalState> = QuarterCode.entries.associateWith { QuarterClinicalState.NORMAL },
    val mastitisSeverity: MastitisSeverity = MastitisSeverity.SUBCLINICAL,
    val disclaimerAcknowledged: Boolean = false,
    val conditionKey: String = "MASTITIS",
    val clinicalSeverity: ClinicalSeverity = ClinicalSeverity.MILD,
    val redFlagInput: EvpRedFlagInput = EvpRedFlagInput(
        bodyTemperatureF = null,
        isDownerCow = false,
        severeBleeding = false,
        collapseOrConvulsions = false,
        respiratoryDistress = false,
        acuteBloat = false,
        prolapse = false,
        swellingWorseningOver48h = false,
        milkDropOver50Percent = false,
        anorexiaOver24h = false
    ),
    val protocols: List<EvpProtocolItem> = emptyList(),
    val selectedProtocolCode: String = "NDDB_EVP_MASTITIS",
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) {
    val isChronicMastitisRisk: Boolean
        get() = priorMastitisEpisodes + 1 >= 3

    val hasRedFlag: Boolean
        get() = EvpSafetyGate.hasRedFlag(redFlagInput)

    val evpValidation: ValidationResult
        get() = EvpSafetyGate.isEvpAllowed(conditionKey, clinicalSeverity, disclaimerAcknowledged)

    val isEvpBlocked: Boolean
        get() = evpValidation is ValidationResult.HardBlocked
}

sealed interface MastitisEvpAction {
    data class SelectAnimal(val id: String, val name: String, val todayEpochDay: Long, val priorMastitisEpisodes: Int = 0) : MastitisEvpAction
    data class SelectQuarter(val quarter: QuarterCode) : MastitisEvpAction
    data class SetQuarterCmt(val quarter: QuarterCode, val cmt: CMTScore) : MastitisEvpAction
    data class SetQuarterState(val quarter: QuarterCode, val state: QuarterClinicalState) : MastitisEvpAction
    data class SetMastitisSeverity(val severity: MastitisSeverity) : MastitisEvpAction
    data object AcknowledgeDisclaimer : MastitisEvpAction
    data class SetConditionKey(val key: String, val severity: ClinicalSeverity) : MastitisEvpAction
    data class ToggleRedFlagDownerCow(val downer: Boolean) : MastitisEvpAction
    data class SaveMastitis(val nowEpochMs: Long = System.currentTimeMillis()) : MastitisEvpAction
    data class SaveEvpLog(val protocol: EvpProtocolItem, val nowEpochMs: Long = System.currentTimeMillis()) : MastitisEvpAction
}

sealed interface MastitisEvpEvent {
    data object Saved : MastitisEvpEvent
    data class Error(val message: String) : MastitisEvpEvent
}

class MastitisAndEvpViewModel(
    private val repository: HealthRepository,
    private val farmerId: String,
    protocols: List<EvpProtocolItem>
) : ViewModel() {

    private val _state = MutableStateFlow(MastitisAndEvpState(protocols = protocols))
    val state: StateFlow<MastitisAndEvpState> = _state.asStateFlow()

    private val _events = Channel<MastitisEvpEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: MastitisEvpAction) {
        when (action) {
            is MastitisEvpAction.SelectAnimal -> _state.value = _state.value.copy(
                selectedAnimalId = action.id,
                selectedAnimalName = action.name,
                todayEpochDay = action.todayEpochDay,
                priorMastitisEpisodes = action.priorMastitisEpisodes
            )
            is MastitisEvpAction.SelectQuarter -> _state.value = _state.value.copy(activeQuarter = action.quarter)
            is MastitisEvpAction.SetQuarterCmt -> _state.value = _state.value.copy(
                quarterCmts = _state.value.quarterCmts + (action.quarter to action.cmt)
            )
            is MastitisEvpAction.SetQuarterState -> _state.value = _state.value.copy(
                quarterStates = _state.value.quarterStates + (action.quarter to action.state)
            )
            is MastitisEvpAction.SetMastitisSeverity -> _state.value = _state.value.copy(mastitisSeverity = action.severity)
            MastitisEvpAction.AcknowledgeDisclaimer -> _state.value = _state.value.copy(disclaimerAcknowledged = true)
            is MastitisEvpAction.SetConditionKey -> _state.value = _state.value.copy(
                conditionKey = action.key,
                clinicalSeverity = action.severity
            )
            is MastitisEvpAction.ToggleRedFlagDownerCow -> _state.value = _state.value.copy(
                redFlagInput = _state.value.redFlagInput.copy(isDownerCow = action.downer)
            )
            is MastitisEvpAction.SaveMastitis -> saveMastitis(action.nowEpochMs)
            is MastitisEvpAction.SaveEvpLog -> saveEvpLog(action.protocol, action.nowEpochMs)
        }
    }

    private fun saveMastitis(nowEpochMs: Long) {
        val s = _state.value
        viewModelScope.launch {
            _state.value = s.copy(isSaving = true, errorMessage = null)
            repository.saveMastitisEpisode(
                farmerId = farmerId,
                request = MastitisRequest(
                    id = UUID.randomUUID().toString(),
                    animalId = s.selectedAnimalId,
                    detectedEpochDay = s.todayEpochDay,
                    quarterLf = s.quarterCmts[QuarterCode.LF] ?: CMTScore.NEGATIVE,
                    quarterRf = s.quarterCmts[QuarterCode.RF] ?: CMTScore.NEGATIVE,
                    quarterLh = s.quarterCmts[QuarterCode.LH] ?: CMTScore.NEGATIVE,
                    quarterRh = s.quarterCmts[QuarterCode.RH] ?: CMTScore.NEGATIVE,
                    quarterLfState = s.quarterStates[QuarterCode.LF] ?: QuarterClinicalState.NORMAL,
                    quarterRfState = s.quarterStates[QuarterCode.RF] ?: QuarterClinicalState.NORMAL,
                    quarterLhState = s.quarterStates[QuarterCode.LH] ?: QuarterClinicalState.NORMAL,
                    quarterRhState = s.quarterStates[QuarterCode.RH] ?: QuarterClinicalState.NORMAL,
                    mastitisSeverity = s.mastitisSeverity
                ),
                nowEpochMs = nowEpochMs
            ).onSuccess {
                _state.value = _state.value.copy(isSaving = false)
                _events.send(MastitisEvpEvent.Saved)
            }.onFailure { err ->
                _state.value = _state.value.copy(isSaving = false, errorMessage = err.message)
                _events.send(MastitisEvpEvent.Error(err.message ?: "SAVE_FAILED"))
            }
        }
    }

    private fun saveEvpLog(protocol: EvpProtocolItem, nowEpochMs: Long) {
        val s = _state.value
        viewModelScope.launch {
            _state.value = s.copy(isSaving = true, errorMessage = null)
            repository.saveEvpLog(
                farmerId = farmerId,
                request = EvpLogRequest(
                    id = UUID.randomUUID().toString(),
                    animalId = s.selectedAnimalId,
                    protocolCode = protocol.code,
                    conditionKey = protocol.conditionKey,
                    severity = s.clinicalSeverity,
                    ingredientsSummary = protocol.ingredientsSummary,
                    appliedEpochDay = s.todayEpochDay,
                    disclaimerAcknowledged = s.disclaimerAcknowledged,
                    redFlagInput = s.redFlagInput
                ),
                nowEpochMs = nowEpochMs
            ).onSuccess {
                _state.value = _state.value.copy(isSaving = false)
                _events.send(MastitisEvpEvent.Saved)
            }.onFailure { err ->
                _state.value = _state.value.copy(isSaving = false, errorMessage = err.message)
                _events.send(MastitisEvpEvent.Error(err.message ?: "SAVE_FAILED"))
            }
        }
    }
}
