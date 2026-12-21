package com.vghost.dairysathiapp.ui.breeding

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.DismissedAlertArchiveEntity
import com.vghost.dairysathiapp.domain.health.AlertDismissalGuard
import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnAlert
import com.vghost.dairysathiapp.domain.model.BarrenReason
import com.vghost.dairysathiapp.domain.model.BreedingHubSummary
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.repository.BreedingRepository
import com.vghost.dairysathiapp.domain.rules.AlertPrioritySorter
import com.vghost.dairysathiapp.domain.rules.AnimalBreedingSnapshot
import com.vghost.dairysathiapp.domain.rules.BreedingAlertEvaluator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class BarrenWatchlistItemUi(
    val animalId: AnimalId,
    val displayLabel: String,
    val consecutiveAiFailures: Int,
    val daysSinceLastCalving: Long?
)

data class BreedingHubState(
    val summary: BreedingHubSummary = BreedingHubSummary(FarmerId(""), 0L),
    val conceptionRatePercent: Double? = null,
    val servicesPerConception: Double? = null,
    val interCalvingPeriodDays: Int? = null,
    val heatDetectionRatePercent: Double? = null,
    val watchlist: List<BarrenWatchlistItemUi> = emptyList(),
    val alerts: List<BarnAlert> = emptyList(),
    val barrenModalAnimalId: AnimalId? = null,
    val selectedBarrenReason: BarrenReason? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = true
)

sealed interface BreedingHubAction {
    data class OpenBarrenModal(val animalId: AnimalId) : BreedingHubAction
    data class SelectBarrenReason(val reason: BarrenReason) : BreedingHubAction
    data object ConfirmMarkAsBarren : BreedingHubAction
    data object DismissBarrenModal : BreedingHubAction
    data class DismissAlert(val alert: BarnAlert, val reason: String) : BreedingHubAction
}

class BreedingHubViewModel(
    private val farmerId: FarmerId,
    private val breedingRepository: BreedingRepository,
    private val db: DairySathiDatabase,
    private val todayEpochDay: () -> Long = { LocalDate.now().toEpochDay() }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = mutableStateOf(BreedingHubState())
    val state: State<BreedingHubState> = _state

    init {
        scope.launch {
            breedingRepository.observeTab3Hub(farmerId, todayEpochDay()).collectLatest { summary ->
                _state.value = _state.value.copy(summary = summary, isLoading = false)
            }
        }
        scope.launch {
            val today = todayEpochDay()
            val allAi = db.aiRecordDao().getAllForFarmer(farmerId.value)
            val allHeats = db.heatRecordDao().getAllForFarmer(farmerId.value)
            val allTests = db.pregnancyTestDao().getAllForFarmer(farmerId.value)
            val confirmedHeats = allHeats.count { it.entryMethod != "AUTO_FROM_AI" }
            val positiveAi = allTests.count { it.result == "PREGNANT" }
            val cr = if (allAi.isNotEmpty()) (positiveAi * 100.0) / allAi.size else null
            val spc = if (positiveAi > 0) allAi.size.toDouble() / positiveAi else null
            val hdr = if (allHeats.isNotEmpty()) (confirmedHeats * 100.0) / allHeats.size else null

            db.animalDao().observeByFarmer(farmerId.value).collectLatest { allAnimals ->
                val animals = allAnimals.filter { it.status == AnimalStatus.ACTIVE.name }
                val watchlist = mutableListOf<BarrenWatchlistItemUi>()
                val alerts = mutableListOf<BarnAlert>()
                for (a in animals) {
                    if (a.sex != Sex.FEMALE.name) continue
                    val daysSinceCalving = a.lastCalvingDateEpochDay?.let { today - it }
                    if (a.consecutiveAiFailures >= 3 || (daysSinceCalving != null && daysSinceCalving >= 365L)) {
                        val label = listOfNotNull(a.name, a.tagNumber?.let { "[$it]" }).joinToString(" ")
                        watchlist.add(
                            BarrenWatchlistItemUi(
                                animalId = AnimalId(a.animalId),
                                displayLabel = label.ifBlank { a.animalId },
                                consecutiveAiFailures = a.consecutiveAiFailures,
                                daysSinceLastCalving = daysSinceCalving
                            )
                        )
                    }
                    val aiList = db.aiRecordDao().getForAnimal(a.animalId)
                    val latestAi = aiList.firstOrNull()
                    val snapshot = AnimalBreedingSnapshot(
                        animalId = AnimalId(a.animalId),
                        animalName = a.name ?: a.tagNumber ?: a.animalId,
                        species = Species.valueOf(a.species),
                        sex = Sex.valueOf(a.sex),
                        lastCalvingEpochDay = a.lastCalvingDateEpochDay,
                        lastHeatEpochDay = a.lastHeatDateEpochDay,
                        lastAiEpochDay = latestAi?.aiDateEpochDay,
                        consecutiveAiFailures = a.consecutiveAiFailures,
                        lactationNumber = a.lactationNumber ?: 0,
                        status = AnimalStatus.valueOf(a.status),
                        expectedCalvingEpochDay = null,
                        dryTargetEpochDay = null
                    )
                    alerts.addAll(BreedingAlertEvaluator.evaluateAnimalAlerts(snapshot, today))
                }

                _state.value = _state.value.copy(
                    conceptionRatePercent = cr,
                    servicesPerConception = spc,
                    interCalvingPeriodDays = null,
                    heatDetectionRatePercent = hdr,
                    watchlist = watchlist,
                    alerts = alerts.sortedWith(AlertPrioritySorter)
                )
            }
        }
    }

    fun onAction(action: BreedingHubAction) {
        when (action) {
            is BreedingHubAction.OpenBarrenModal -> {
                _state.value = _state.value.copy(barrenModalAnimalId = action.animalId, selectedBarrenReason = null)
            }
            is BreedingHubAction.SelectBarrenReason -> {
                _state.value = _state.value.copy(selectedBarrenReason = action.reason)
            }
            BreedingHubAction.DismissBarrenModal -> {
                _state.value = _state.value.copy(barrenModalAnimalId = null, selectedBarrenReason = null)
            }
            BreedingHubAction.ConfirmMarkAsBarren -> {
                val id = _state.value.barrenModalAnimalId ?: return
                val reason = _state.value.selectedBarrenReason ?: return
                scope.launch {
                    val res = breedingRepository.markAsBarren(farmerId, id, reason.name, todayEpochDay())
                    if (res.isSuccess) {
                        _state.value = _state.value.copy(barrenModalAnimalId = null, selectedBarrenReason = null)
                    } else {
                        _state.value = _state.value.copy(errorMessage = res.exceptionOrNull()?.message)
                    }
                }
            }
            is BreedingHubAction.DismissAlert -> {
                if (action.alert.severity == AlertSeverity.RED) return
                if (!AlertDismissalGuard.canDismissPermanently(action.alert.alertId)) return
                scope.launch {
                    val now = System.currentTimeMillis()
                    db.dismissedAlertArchiveDao().insert(
                        DismissedAlertArchiveEntity(
                            archiveId = UUID.randomUUID().toString(),
                            farmerId = farmerId.value,
                            alertId = action.alert.alertId,
                            animalId = action.alert.animalId.value,
                            dismissedAtEpochDay = todayEpochDay(),
                            createdAt = now,
                            updatedAt = now,
                            userRecordedAt = now,
                            deviceLastModified = now
                        )
                    )
                }
            }
        }
    }

    fun close() {
        scope.cancel()
    }
}
