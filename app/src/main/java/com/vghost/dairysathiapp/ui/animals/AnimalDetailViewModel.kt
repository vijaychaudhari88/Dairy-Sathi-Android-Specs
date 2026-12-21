package com.vghost.dairysathiapp.ui.animals

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.health.HealthScoreCalculator
import com.vghost.dairysathiapp.domain.health.HealthScoreInput
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BreedingTimelineEvent
import com.vghost.dairysathiapp.domain.model.DehorningEligibility
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.HeatId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.repository.BreedingRepository
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.ui.health.UnifiedHealthTimelineItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class AnimalDetailState(
    val animal: Animal? = null,
    val mother: Animal? = null,
    val father: Animal? = null,
    val shedName: String? = null,
    val sheds: List<ShedEntity> = emptyList(),
    val dehorningEligibility: DehorningEligibility = DehorningEligibility.UNKNOWN_REQUIRES_DOB,
    val isGrandfathered: Boolean = false,
    val isUnderWithdrawal: Boolean = false,
    val withdrawalRemainingDays: Int = 0,
    val expectedCalvingEpochDay: Long? = null,
    val isReadOnlyArchived: Boolean = false,
    val isMaleExcluded: Boolean = false,
    val activities: List<FarmActivityEntity> = emptyList(),
    val breedingTimeline: List<BreedingTimelineEvent> = emptyList(),
    val offspring: List<Animal> = emptyList(),
    val healthScore: Int = 100,
    val vaccinationCount: Int = 0,
    val dewormingCount: Int = 0,
    val treatmentCount: Int = 0,
    val mastitisCount: Int = 0,
    val evpCount: Int = 0,
    val totalHealthCostPaise: Long = 0L,
    val healthTimelineItems: List<UnifiedHealthTimelineItem> = emptyList(),
    val showFullscreenAvatar: Boolean = false,
    val showReplaceTagDialog: Boolean = false,
    val replaceTagInput: String = "",
    val replaceTagError: String? = null,
    val showDeleteConfirm: Boolean = false,
    val showShedPicker: Boolean = false,
    val errorMessage: String? = null
)

sealed interface AnimalDetailAction {
    data object ToggleQuarantine : AnimalDetailAction
    data class SetWithdrawalDays(val days: Int) : AnimalDetailAction
    data object ClearWithdrawal : AnimalDetailAction
    data class AssignShed(val shedId: ShedId?) : AnimalDetailAction
    data class UpdateReproStatus(val status: ReproStatus) : AnimalDetailAction
    data object OpenReplaceTag : AnimalDetailAction
    data class UpdateReplaceTagInput(val value: String) : AnimalDetailAction
    data object ConfirmReplaceTag : AnimalDetailAction
    data object DismissReplaceTag : AnimalDetailAction
    data object RequestSoftDelete : AnimalDetailAction
    data object ConfirmSoftDelete : AnimalDetailAction
    data object DismissSoftDelete : AnimalDetailAction
    data object OpenShedPicker : AnimalDetailAction
    data object DismissShedPicker : AnimalDetailAction
    data object RestoreArchived : AnimalDetailAction
    data class VerifyProxyHeat(val heatId: HeatId) : AnimalDetailAction
    data object OpenFullscreenAvatar : AnimalDetailAction
    data object DismissFullscreenAvatar : AnimalDetailAction
}

sealed interface AnimalDetailEvent {
    data object Deleted : AnimalDetailEvent
}

class AnimalDetailViewModel(
    private val farmerId: FarmerId,
    private val animalId: AnimalId,
    private val animalRepository: RoomAnimalRepository,
    private val shedRepository: RoomShedRepository,
    private val db: DairySathiDatabase,
    private val breedingRepository: BreedingRepository? = null,
    private val todayEpochDay: () -> Long = { LocalDate.now().toEpochDay() }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = mutableStateOf(AnimalDetailState())
    val state: State<AnimalDetailState> = _state

    private val _events = Channel<AnimalDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var cachedSheds: List<ShedEntity> = emptyList()
    private var cachedAnimals: List<Animal> = emptyList()

    init {
        scope.launch {
            shedRepository.observeSheds(farmerId).collectLatest { sheds ->
                cachedSheds = sheds
                recomputeFromCurrent()
            }
        }
        scope.launch {
            animalRepository.observeAnimals(farmerId).collectLatest { animals ->
                cachedAnimals = animals
                recomputeFromCurrent()
            }
        }
        scope.launch {
            db.farmActivityDao().observeRecent(farmerId.value, 50).collectLatest { allActivities ->
                val filtered = allActivities.filter { it.animalId == animalId.value }
                _state.value = _state.value.copy(activities = filtered)
            }
        }
        if (breedingRepository != null) {
            scope.launch {
                breedingRepository.observeAnimalTimeline(animalId).collectLatest { timeline ->
                    _state.value = _state.value.copy(breedingTimeline = timeline)
                }
            }
        }
        scope.launch {
            loadLiveHealthSummary()
        }
    }

    private suspend fun loadLiveHealthSummary() {
        val fId = farmerId.value
        val aId = animalId.value
        val today = todayEpochDay()
        val vaxes = db.vaccinationDao().getByAnimal(fId, aId)
        val deworms = db.dewormingDao().getByAnimal(fId, aId)
        val treatments = db.treatmentDao().getByAnimal(fId, aId)
        val mastitis = db.mastitisDao().getByAnimal(fId, aId)
        val evps = db.evpProtocolLogDao().getByAnimal(fId, aId)

        val overdueVax = vaxes.count { it.nextDueEpochDay != null && it.nextDueEpochDay < today }
        val overdueDeworm = deworms.count { it.nextDueEpochDay != null && it.nextDueEpochDay < today }
        val activeTx = treatments.count { it.outcome == "UNDER_TREATMENT" || it.outcome == "RECOVERING" }
        val chronicTx = treatments.count { it.outcome == "CHRONIC" }
        val resolvedTx = treatments.count { it.outcome == "RESOLVED" }
        val totalTx = treatments.size
        val score = HealthScoreCalculator.compute(
            HealthScoreInput(
                totalDueVaccinations = vaxes.size,
                onTimeVaccinationsWithin7Days = (vaxes.size - overdueVax).coerceAtLeast(0),
                totalDueDewormings = deworms.size,
                onTimeDewormingsWithin7Days = (deworms.size - overdueDeworm).coerceAtLeast(0),
                diseaseEpisodesLast12Months = treatments.size + mastitis.size,
                completedCases = resolvedTx + chronicTx,
                recoveredCases = resolvedTx,
                fastRecoveredUnder3Days = resolvedTx,
                chronicOrDiedCases = chronicTx,
                hasActiveTreatmentOrSevereIssue = activeTx > 0 || mastitis.any { it.resolvedEpochDay == null },
                activeIllnessCount = activeTx,
                chronicConditionCount = chronicTx,
                overdueMandatoryVaccineCount = overdueVax,
                overdueDewormingCount = overdueDeworm
            )
        )

        val items = buildList {
            vaxes.forEach {
                add(
                    UnifiedHealthTimelineItem(
                        id = it.id,
                        category = "VACCINATION",
                        title = it.vaccineName,
                        dateLabel = IndianLocaleFormatter.formatEpochDay(it.administeredEpochDay),
                        costPaise = it.costPaise,
                        isAutoGeneratedLedger = it.costPaise > 0L
                    )
                )
            }
            deworms.forEach {
                add(
                    UnifiedHealthTimelineItem(
                        id = it.id,
                        category = "DEWORMING",
                        title = it.anthelminticName,
                        dateLabel = IndianLocaleFormatter.formatEpochDay(it.administeredEpochDay),
                        costPaise = it.costPaise,
                        isAutoGeneratedLedger = it.costPaise > 0L
                    )
                )
            }
            treatments.forEach {
                add(
                    UnifiedHealthTimelineItem(
                        id = it.id,
                        category = "TREATMENT",
                        title = it.diagnosis,
                        dateLabel = IndianLocaleFormatter.formatEpochDay(it.treatmentEpochDay),
                        costPaise = it.costPaise,
                        isAutoGeneratedLedger = it.costPaise > 0L
                    )
                )
            }
            mastitis.forEach {
                add(
                    UnifiedHealthTimelineItem(
                        id = it.id,
                        category = "MASTITIS",
                        title = it.mastitisSeverity,
                        dateLabel = IndianLocaleFormatter.formatEpochDay(it.detectedEpochDay),
                        costPaise = 0L
                    )
                )
            }
            evps.forEach {
                add(
                    UnifiedHealthTimelineItem(
                        id = it.id,
                        category = "EVP",
                        title = it.conditionKey,
                        dateLabel = IndianLocaleFormatter.formatEpochDay(it.appliedEpochDay),
                        costPaise = 0L
                    )
                )
            }
        }
        val totalCost = items.sumOf { it.costPaise }

        _state.value = _state.value.copy(
            healthScore = score,
            vaccinationCount = vaxes.size,
            dewormingCount = deworms.size,
            treatmentCount = treatments.size,
            mastitisCount = mastitis.size,
            evpCount = evps.size,
            totalHealthCostPaise = totalCost,
            healthTimelineItems = items
        )
    }

    private fun recomputeFromCurrent() {
        val current = cachedAnimals.firstOrNull { it.animalId == animalId } ?: return
        val today = todayEpochDay()
        val mother = current.motherId?.let { id -> cachedAnimals.firstOrNull { it.animalId == id } }
        val father = current.fatherId?.let { id -> cachedAnimals.firstOrNull { it.animalId == id } }
        val shedName = current.shedId?.let { sid -> cachedSheds.firstOrNull { it.shedId == sid.value }?.name }
        val dehorning = AnimalDomainRules.evaluateDehorningEligibility(current.species, current.dobEpochDay, today)
        val grandfathered = AnimalDomainRules.isGrandfathered(
            acquisitionType = current.acquisitionType,
            purchaseDateEpochDay = current.purchaseDateEpochDay,
            storedFlag = current.isGrandfatheredStored,
            currentEpochDay = today
        )
        val underWithdrawal = AnimalDomainRules.isUnderActiveWithdrawal(current.withdrawalEndEpochDay, today)
        val remainingDays = if (underWithdrawal && current.withdrawalEndEpochDay != null) {
            (current.withdrawalEndEpochDay - today + 1L).toInt().coerceAtLeast(1)
        } else 0
        val expectedCalving = if (
            current.sex == Sex.FEMALE &&
            (current.reproStatus == ReproStatus.BRED_AI || current.reproStatus == ReproStatus.PREGNANT)
        ) {
            AnimalDomainRules.expectedCalvingEpochDay(current.species, today)
        } else null

        val offspring = cachedAnimals.filter { it.motherId == animalId || it.fatherId == animalId }
        _state.value = _state.value.copy(
            animal = current,
            mother = mother,
            father = father,
            offspring = offspring,
            shedName = shedName,
            sheds = cachedSheds,
            dehorningEligibility = dehorning,
            isGrandfathered = grandfathered,
            isUnderWithdrawal = underWithdrawal,
            withdrawalRemainingDays = remainingDays,
            expectedCalvingEpochDay = expectedCalving,
            isReadOnlyArchived = current.status == AnimalStatus.ARCHIVED,
            isMaleExcluded = current.sex == Sex.MALE
        )
    }

    fun onAction(action: AnimalDetailAction) {
        val current = _state.value.animal ?: return
        when (action) {
            AnimalDetailAction.ToggleQuarantine -> {
                if (_state.value.isReadOnlyArchived) return
                val next = !current.isQuarantined
                updateAnimal(
                    current.copy(isQuarantined = next, updatedAtEpochMs = System.currentTimeMillis()),
                    activityType = "QUARANTINE_CHANGED",
                    summary = "${AnimalDomainRules.formatDisplayLabel(current.name, current.tagNumber)}: " +
                        if (next) "Quarantine ON" else "Quarantine OFF"
                )
            }
            is AnimalDetailAction.SetWithdrawalDays -> {
                if (_state.value.isReadOnlyArchived) return
                val endDay = todayEpochDay() + (action.days - 1).coerceAtLeast(0)
                updateAnimal(
                    current.copy(withdrawalEndEpochDay = endDay, updatedAtEpochMs = System.currentTimeMillis()),
                    activityType = "WITHDRAWAL_SET",
                    summary = "${AnimalDomainRules.formatDisplayLabel(current.name, current.tagNumber)}: Withdrawal ${action.days}d"
                )
            }
            AnimalDetailAction.ClearWithdrawal -> {
                if (_state.value.isReadOnlyArchived) return
                updateAnimal(
                    current.copy(withdrawalEndEpochDay = null, updatedAtEpochMs = System.currentTimeMillis()),
                    activityType = "WITHDRAWAL_CLEARED",
                    summary = "${AnimalDomainRules.formatDisplayLabel(current.name, current.tagNumber)}: Withdrawal cleared"
                )
            }
            is AnimalDetailAction.AssignShed -> {
                if (_state.value.isReadOnlyArchived) return
                _state.value = _state.value.copy(showShedPicker = false)
                updateAnimal(
                    current.copy(shedId = action.shedId, updatedAtEpochMs = System.currentTimeMillis()),
                    activityType = "SHED_CHANGED",
                    summary = "${AnimalDomainRules.formatDisplayLabel(current.name, current.tagNumber)}: Shed updated"
                )
            }
            is AnimalDetailAction.UpdateReproStatus -> {
                if (_state.value.isReadOnlyArchived || _state.value.isMaleExcluded) return
                val normalized = AnimalDomainRules.normalizeReproStatus(current.sex, action.status) ?: return
                updateAnimal(
                    current.copy(reproStatus = normalized, updatedAtEpochMs = System.currentTimeMillis()),
                    activityType = "REPRO_UPDATED",
                    summary = "${AnimalDomainRules.formatDisplayLabel(current.name, current.tagNumber)}: ${normalized.name}"
                )
            }
            AnimalDetailAction.OpenReplaceTag -> {
                if (_state.value.isReadOnlyArchived) return
                _state.value = _state.value.copy(showReplaceTagDialog = true, replaceTagInput = "", replaceTagError = null)
            }
            is AnimalDetailAction.UpdateReplaceTagInput -> {
                _state.value = _state.value.copy(replaceTagInput = action.value, replaceTagError = null)
            }
            AnimalDetailAction.DismissReplaceTag -> {
                _state.value = _state.value.copy(showReplaceTagDialog = false, replaceTagError = null)
            }
            AnimalDetailAction.ConfirmReplaceTag -> {
                if (_state.value.isReadOnlyArchived) return
                val normalized = AnimalDomainRules.normalizeTag(_state.value.replaceTagInput)
                if (normalized == null || !AnimalDomainRules.validateTagFormat(normalized)) {
                    _state.value = _state.value.copy(replaceTagError = "Invalid tag (A-Z, 0-9, -, 1-20 chars)")
                    return
                }
                scope.launch {
                    val result = animalRepository.replaceTag(current.farmerId, current.animalId, normalized, System.currentTimeMillis())
                    result.onSuccess {
                        logActivity(
                            "TAG_REPLACED",
                            "${AnimalDomainRules.formatDisplayLabel(current.name, normalized)}: Tag replaced"
                        )
                        _state.value = _state.value.copy(showReplaceTagDialog = false, replaceTagError = null)
                    }.onFailure { err ->
                        _state.value = _state.value.copy(replaceTagError = err.message)
                    }
                }
            }
            AnimalDetailAction.RequestSoftDelete -> {
                _state.value = _state.value.copy(showDeleteConfirm = true)
            }
            AnimalDetailAction.DismissSoftDelete -> {
                _state.value = _state.value.copy(showDeleteConfirm = false)
            }
            AnimalDetailAction.ConfirmSoftDelete -> {
                scope.launch {
                    val now = System.currentTimeMillis()
                    animalRepository.softDeleteAnimal(current.farmerId, current.animalId, now).onSuccess {
                        logActivity(
                            "ANIMAL_TRASHED",
                            "${AnimalDomainRules.formatDisplayLabel(current.name, current.tagNumber)} moved to Trash"
                        )
                        _state.value = _state.value.copy(showDeleteConfirm = false)
                        _events.trySend(AnimalDetailEvent.Deleted)
                    }
                }
            }
            AnimalDetailAction.OpenShedPicker -> {
                if (!_state.value.isReadOnlyArchived) {
                    _state.value = _state.value.copy(showShedPicker = true)
                }
            }
            AnimalDetailAction.DismissShedPicker -> {
                _state.value = _state.value.copy(showShedPicker = false)
            }
            AnimalDetailAction.RestoreArchived -> {
                if (!_state.value.isReadOnlyArchived) return
                updateAnimal(
                    current.copy(status = AnimalStatus.ACTIVE, updatedAtEpochMs = System.currentTimeMillis()),
                    activityType = "ANIMAL_RESTORED",
                    summary = "${AnimalDomainRules.formatDisplayLabel(current.name, current.tagNumber)} restored to Active"
                )
            }
            is AnimalDetailAction.VerifyProxyHeat -> {
                scope.launch {
                    breedingRepository?.verifyProxyHeat(action.heatId, farmerId)?.onFailure { err ->
                        _state.value = _state.value.copy(errorMessage = err.message)
                    }
                }
            }
            AnimalDetailAction.OpenFullscreenAvatar -> {
                _state.value = _state.value.copy(showFullscreenAvatar = true)
            }
            AnimalDetailAction.DismissFullscreenAvatar -> {
                _state.value = _state.value.copy(showFullscreenAvatar = false)
            }
        }
    }

    private fun updateAnimal(updated: Animal, activityType: String, summary: String) {
        scope.launch {
            animalRepository.upsertAnimal(updated).onSuccess {
                logActivity(activityType, summary)
            }.onFailure { err ->
                _state.value = _state.value.copy(errorMessage = err.message)
            }
        }
    }

    private suspend fun logActivity(activityType: String, summary: String) {
        db.farmActivityDao().insert(
            FarmActivityEntity(
                activityId = UUID.randomUUID().toString(),
                farmerId = farmerId.value,
                animalId = animalId.value,
                activityType = activityType,
                summaryKey = summary,
                summaryArgsJson = null,
                occurredAt = System.currentTimeMillis()
            )
        )
    }

    fun close() {
        scope.cancel()
    }
}
