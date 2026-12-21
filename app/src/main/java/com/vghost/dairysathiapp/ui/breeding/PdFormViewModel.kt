package com.vghost.dairysathiapp.ui.breeding

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.repository.RoomDraftRepository
import com.vghost.dairysathiapp.domain.model.AiId
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.PdId
import com.vghost.dairysathiapp.domain.model.PdResult
import com.vghost.dairysathiapp.domain.model.PdTestOutcome
import com.vghost.dairysathiapp.domain.model.RecordPdRequest
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.repository.BreedingRepository
import com.vghost.dairysathiapp.domain.rules.BreedingValidationEngine
import com.vghost.dairysathiapp.domain.rules.DailyLifeClock
import com.vghost.dairysathiapp.domain.rules.DefaultEffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.EffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.PdAndBreedingKpiCalculator
import com.vghost.dairysathiapp.domain.rules.PdAndBreedingKpiCalculator.PdWindowStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject

@Immutable
data class PdFormState(
    val eligibleFemales: List<EligibleFemaleUi> = emptyList(),
    val selectedAnimal: EligibleFemaleUi? = null,
    val aiOptions: List<AiRecordEntity> = emptyList(),
    val selectedAi: AiRecordEntity? = null,
    val todayEpochDay: Long = 0L,
    val testDateEpochDay: Long = 0L,
    val daysPostAi: Int = 0,
    val windowStatus: PdWindowStatus = PdWindowStatus.OPTIMAL,
    val hardBlocked: Boolean = false,
    val overrideReason: String = "",
    val outcome: PdTestOutcome = PdTestOutcome.PREGNANT,
    val expectedCalvingEpochDay: Long? = null,
    val dryTargetEpochDay: Long? = null,
    val veterinarian: String = "",
    val costRupeesText: String = "",
    val notes: String = "",
    val isDirty: Boolean = false,
    val isSaving: Boolean = false
)

sealed interface PdFormAction {
    data class SelectAnimal(val animalId: AnimalId) : PdFormAction
    data class SelectAi(val aiId: String) : PdFormAction
    data class SetTestDate(val epochDay: Long) : PdFormAction
    data class SetOverrideReason(val reason: String) : PdFormAction
    data class SetOutcome(val outcome: PdTestOutcome) : PdFormAction
    data class SetExpectedCalvingDate(val epochDay: Long) : PdFormAction
    data class SetVeterinarian(val vet: String) : PdFormAction
    data class SetCostRupees(val text: String) : PdFormAction
    data class SetNotes(val notes: String) : PdFormAction
    data object FlushDraftNow : PdFormAction
    data object Submit : PdFormAction
}

sealed interface PdFormEvent {
    data class Saved(val pdId: PdId) : PdFormEvent
    data class Error(val message: String) : PdFormEvent
}

class PdFormViewModel(
    private val farmerId: FarmerId,
    private val db: DairySathiDatabase,
    private val breedingRepository: BreedingRepository,
    private val initialAnimalId: AnimalId? = null,
    private val clock: EffectiveUtcClock = DefaultEffectiveUtcClock(System.currentTimeMillis(), 0L)
) {
    private val draftRepo = RoomDraftRepository(db)
    private val job = SupervisorJob()
    private val scope = CoroutineScope(job + Dispatchers.Main.immediate)

    private val todayDay = clock.todayEpochDay(null)
    private val _state = mutableStateOf(PdFormState(todayEpochDay = todayDay, testDateEpochDay = todayDay))
    val state: State<PdFormState> = _state

    private val _events = Channel<PdFormEvent>(Channel.BUFFERED)
    val events: Flow<PdFormEvent> = _events.receiveAsFlow()

    private var debounceJob: Job? = null
    private var periodicJob: Job? = null
    private val targetKey = initialAnimalId?.value ?: "NEW"

    init {
        loadInitialData()
        periodicJob = scope.launch {
            while (isActive) {
                delay(30_000L)
                if (_state.value.isDirty) persistDraft()
            }
        }
    }

    private fun loadInitialData() {
        scope.launch {
            val females = db.animalDao().getAllForFarmer(farmerId.value)
                .filter { animal ->
                    animal.status == "ACTIVE" &&
                        animal.sex == "FEMALE" &&
                        (animal.dobEpochDay == null || (todayDay - animal.dobEpochDay) >= DailyLifeClock.BREEDING_MIN_DAYS)
                }
                .map { animal ->
                    val baselineDay = animal.lastCalvingDateEpochDay ?: animal.dateOfEntryEpochDay ?: todayDay
                    EligibleFemaleUi(
                        animalId = animal.animalId,
                        name = animal.name,
                        tagNumber = animal.tagNumber,
                        species = animal.species,
                        daysOpen = (todayDay - baselineDay).coerceAtLeast(0L),
                        fatherId = animal.fatherId,
                        isPregnant = false,
                        isBarren = false,
                        daysPostCalving = animal.lastCalvingDateEpochDay?.let { todayDay - it }
                    )
                }

            val selected = initialAnimalId?.let { id -> females.firstOrNull { it.animalId == id.value } }
                ?: females.firstOrNull()
            _state.value = _state.value.copy(eligibleFemales = females, selectedAnimal = selected)
            selected?.let { loadAiForAnimal(it) }
        }
    }

    private suspend fun loadAiForAnimal(animal: EligibleFemaleUi) {
        val ais = db.aiRecordDao().getForAnimal(animal.animalId)
        val firstAi = ais.firstOrNull()
        _state.value = _state.value.copy(aiOptions = ais, selectedAi = firstAi)
        recomputeDerived(animal, firstAi, _state.value.testDateEpochDay)
    }

    fun onAction(action: PdFormAction) {
        when (action) {
            is PdFormAction.SelectAnimal -> {
                val found = _state.value.eligibleFemales.firstOrNull { it.animalId == action.animalId.value }
                _state.value = _state.value.copy(selectedAnimal = found, isDirty = true)
                if (found != null) scope.launch { loadAiForAnimal(found) }
                scheduleDebouncedDraftSave()
            }
            is PdFormAction.SelectAi -> {
                val ai = _state.value.aiOptions.firstOrNull { it.aiId == action.aiId }
                _state.value = _state.value.copy(selectedAi = ai, isDirty = true)
                _state.value.selectedAnimal?.let { recomputeDerived(it, ai, _state.value.testDateEpochDay) }
                scheduleDebouncedDraftSave()
            }
            is PdFormAction.SetTestDate -> {
                val clamped = action.epochDay.coerceAtMost(todayDay)
                _state.value = _state.value.copy(testDateEpochDay = clamped, isDirty = true)
                _state.value.selectedAnimal?.let {
                    recomputeDerived(it, _state.value.selectedAi, clamped)
                }
                scheduleDebouncedDraftSave()
            }
            is PdFormAction.SetOverrideReason -> {
                _state.value = _state.value.copy(overrideReason = action.reason.take(200), isDirty = true)
            }
            is PdFormAction.SetOutcome -> {
                _state.value = _state.value.copy(outcome = action.outcome, isDirty = true)
                _state.value.selectedAnimal?.let {
                    recomputeDerived(it, _state.value.selectedAi, _state.value.testDateEpochDay)
                }
            }
            is PdFormAction.SetExpectedCalvingDate -> {
                val species = _state.value.selectedAnimal?.let {
                    runCatching { Species.valueOf(it.species) }.getOrDefault(Species.COW)
                } ?: Species.COW
                val dry = PdAndBreedingKpiCalculator.computeDryTargetEpochDay(species, action.epochDay)
                _state.value = _state.value.copy(expectedCalvingEpochDay = action.epochDay, dryTargetEpochDay = dry, isDirty = true)
            }
            is PdFormAction.SetVeterinarian -> _state.value = _state.value.copy(veterinarian = action.vet, isDirty = true)
            is PdFormAction.SetCostRupees -> _state.value = _state.value.copy(costRupeesText = action.text.filter { it.isDigit() }, isDirty = true)
            is PdFormAction.SetNotes -> _state.value = _state.value.copy(notes = action.notes.take(500), isDirty = true)
            PdFormAction.FlushDraftNow -> flushDraftBlocking()
            PdFormAction.Submit -> submitInternal()
        }
    }

    private fun recomputeDerived(animal: EligibleFemaleUi, ai: AiRecordEntity?, testDate: Long) {
        val daysPostAi = ai?.let { (testDate - it.aiDateEpochDay).toInt() } ?: 0
        val validation = if (ai != null) {
            PdAndBreedingKpiCalculator.evaluatePdWindow(daysPostAi)
        } else {
            PdAndBreedingKpiCalculator.PdWindowValidation(PdWindowStatus.OPTIMAL, false)
        }
        val species = runCatching { Species.valueOf(animal.species) }.getOrDefault(Species.COW)
        val ecd = ai?.let { PdAndBreedingKpiCalculator.computeExpectedCalvingEpochDay(species, it.aiDateEpochDay) }
        val dry = ecd?.let { PdAndBreedingKpiCalculator.computeDryTargetEpochDay(species, it) }
        val dateBeforeAi = ai != null && testDate < ai.aiDateEpochDay

        _state.value = _state.value.copy(
            daysPostAi = daysPostAi,
            windowStatus = validation.status,
            hardBlocked = validation.requiresHardBlock || dateBeforeAi,
            expectedCalvingEpochDay = ecd,
            dryTargetEpochDay = dry
        )
    }

    private fun submitInternal() {
        val s = _state.value
        val animal = s.selectedAnimal ?: return
        if (s.hardBlocked || s.isSaving) return
        if (s.windowStatus == PdWindowStatus.CATEGORY_B_EARLY_WARNING &&
            !BreedingValidationEngine.categoryBOverrideReason(s.overrideReason).isValid
        ) {
            return
        }

        _state.value = s.copy(isSaving = true)
        scope.launch {
            val resultEnum = when (s.outcome) {
                PdTestOutcome.PREGNANT -> PdResult.POSITIVE
                PdTestOutcome.NOT_PREGNANT -> PdResult.NEGATIVE
                PdTestOutcome.INCONCLUSIVE -> PdResult.INCONCLUSIVE
            }
            val costPaise = s.costRupeesText.toLongOrNull()?.let { Paise(it * 100L) }
            val result = breedingRepository.recordPd(
                RecordPdRequest(
                    animalId = AnimalId(animal.animalId),
                    linkedAiId = s.selectedAi?.let { AiId(it.aiId) },
                    pdDateEpochDay = s.testDateEpochDay,
                    daysPostAi = s.daysPostAi,
                    outcome = s.outcome,
                    result = resultEnum,
                    costPaise = costPaise,
                    notes = s.notes.takeIf { it.isNotBlank() },
                    farmerId = farmerId
                )
            )
            result.onSuccess { pdId ->
                draftRepo.deleteDraft(farmerId, FORM_TYPE_PD, targetKey)
                _state.value = _state.value.copy(isSaving = false, isDirty = false)
                _events.trySend(PdFormEvent.Saved(pdId))
            }.onFailure { err ->
                _state.value = _state.value.copy(isSaving = false)
                _events.trySend(PdFormEvent.Error(err.message ?: "Save failed"))
            }
        }
    }

    private fun scheduleDebouncedDraftSave() {
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(1_000L)
            persistDraft()
        }
    }

    private suspend fun persistDraft() {
        val s = _state.value
        if (!s.isDirty) return
        val json = JSONObject().apply {
            put("animalId", s.selectedAnimal?.animalId ?: "")
            put("testDateEpochDay", s.testDateEpochDay)
            put("outcome", s.outcome.name)
            put("costRupeesText", s.costRupeesText)
            put("notes", s.notes)
        }
        val nowMs = clock.nowUtcMs(null)
        draftRepo.upsertDraftNonCancellable(
            FormDraftEntity(
                draftId = "draft_${farmerId.value}_${FORM_TYPE_PD}_$targetKey",
                farmerId = farmerId.value,
                formType = FORM_TYPE_PD,
                targetEntityId = targetKey,
                payloadJson = json.toString(),
                updatedAt = nowMs,
                expiresAt = nowMs + 7L * 86_400_000L
            )
        )
    }

    private fun flushDraftBlocking() {
        if (!_state.value.isDirty) return
        runBlocking(NonCancellable) { persistDraft() }
    }

    fun close() {
        if (_state.value.isDirty) {
            runBlocking(NonCancellable) { persistDraft() }
        }
        debounceJob?.cancel()
        periodicJob?.cancel()
        job.cancel()
    }

    companion object {
        const val FORM_TYPE_PD = "PD"
    }
}
