package com.vghost.dairysathiapp.ui.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.domain.health.ChemicalClass
import com.vghost.dairysathiapp.domain.health.DehorningEligibility
import com.vghost.dairysathiapp.domain.health.DehorningMethod
import com.vghost.dairysathiapp.domain.health.DiseaseTarget
import com.vghost.dairysathiapp.domain.health.WithdrawalCalculator
import com.vghost.dairysathiapp.domain.repository.BatchDewormingItem
import com.vghost.dairysathiapp.domain.repository.BatchVaccinationItem
import com.vghost.dairysathiapp.domain.repository.DehorningRequest
import com.vghost.dairysathiapp.domain.repository.HealthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class HealthHubSummary(
    val avgHealthScore: Int = 100,
    val activeWithdrawalCount: Int = 0,
    val quarantinedCount: Int = 0,
    val duePreventiveCareCount: Int = 0
)

sealed interface PreventiveHealthEvent {
    data object Saved : PreventiveHealthEvent
    data class Error(val message: String) : PreventiveHealthEvent
}

class PreventiveHealthViewModel(
    private val farmerId: String,
    private val db: DairySathiDatabase,
    private val healthRepository: HealthRepository,
    private val todayEpochDayProvider: () -> Long = { LocalDate.now().toEpochDay() },
    private val nowMsProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _summary = MutableStateFlow(HealthHubSummary())
    val summary: StateFlow<HealthHubSummary> = _summary.asStateFlow()

    private val _events = Channel<PreventiveHealthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun refreshSummary() {
        viewModelScope.launch {
            val today = todayEpochDayProvider()
            val animals = db.animalDao().getAllForFarmer(farmerId).filter { it.status != "TRASHED" }
            val avg = if (animals.isEmpty()) 100 else animals.map { it.healthScore }.average().toInt()
            val wdCount = animals.count { WithdrawalCalculator.isWithdrawalActive(it.withdrawalEndEpochDay, today) }
            val qCount = animals.count { it.isQuarantined }
            val dueVac = animals.sumOf { a -> db.vaccinationDao().getByAnimal(farmerId, a.animalId).count { it.nextDueEpochDay != null && it.nextDueEpochDay <= today + 7L && !it.isDismissed } }
            val dueDew = animals.sumOf { a -> db.dewormingDao().getByAnimal(farmerId, a.animalId).count { it.nextDueEpochDay <= today + 5L } }
            _summary.value = HealthHubSummary(
                avgHealthScore = avg,
                activeWithdrawalCount = wdCount,
                quarantinedCount = qCount,
                duePreventiveCareCount = dueVac + dueDew
            )
        }
    }

    fun submitVaccination(
        animalIds: List<String>,
        target: DiseaseTarget,
        vaccineName: String,
        doseNumber: Int,
        totalCostPaise: Long
    ) {
        viewModelScope.launch {
            val today = todayEpochDayProvider()
            val items = animalIds.map { id ->
                BatchVaccinationItem(
                    id = "vac-${UUID.randomUUID()}",
                    animalId = id,
                    vaccineType = target.name,
                    vaccineName = vaccineName,
                    doseNumber = doseNumber,
                    administeredEpochDay = today
                )
            }
            val res = healthRepository.logVaccinationBatch(farmerId, "bvac-${UUID.randomUUID()}", items, totalCostPaise, nowMsProvider())
            if (res.isSuccess) {
                refreshSummary()
                _events.send(PreventiveHealthEvent.Saved)
            } else {
                _events.send(PreventiveHealthEvent.Error(res.exceptionOrNull()?.message ?: "Error"))
            }
        }
    }

    fun submitDeworming(
        animalIds: List<String>,
        anthelminticName: String,
        chemicalClass: ChemicalClass,
        totalCostPaise: Long
    ) {
        viewModelScope.launch {
            val today = todayEpochDayProvider()
            val items = animalIds.map { id ->
                BatchDewormingItem(
                    id = "dew-${UUID.randomUUID()}",
                    animalId = id,
                    anthelminticName = anthelminticName,
                    chemicalClass = chemicalClass,
                    administeredEpochDay = today
                )
            }
            val res = healthRepository.logDewormingBatch(farmerId, "bdew-${UUID.randomUUID()}", items, totalCostPaise, nowMsProvider())
            if (res.isSuccess) {
                refreshSummary()
                _events.send(PreventiveHealthEvent.Saved)
            } else {
                _events.send(PreventiveHealthEvent.Error(res.exceptionOrNull()?.message ?: "Error"))
            }
        }
    }

    fun submitDehorning(
        animalId: String,
        method: DehorningMethod,
        anesthesiaUsed: Boolean,
        costPaise: Long
    ) {
        viewModelScope.launch {
            val res = healthRepository.logDehorning(
                farmerId = farmerId,
                request = DehorningRequest(
                    id = "deh-${UUID.randomUUID()}",
                    animalId = animalId,
                    method = method,
                    performedEpochDay = todayEpochDayProvider(),
                    anesthesiaUsed = anesthesiaUsed,
                    costPaise = costPaise
                ),
                nowEpochMs = nowMsProvider()
            )
            if (res.isSuccess) {
                refreshSummary()
                _events.send(PreventiveHealthEvent.Saved)
            } else {
                _events.send(PreventiveHealthEvent.Error(res.exceptionOrNull()?.message ?: "Error"))
            }
        }
    }
}
