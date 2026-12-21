package com.vghost.dairysathiapp.ui.breeding

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.repository.RoomDraftRepository
import com.vghost.dairysathiapp.domain.model.AiWindowZone
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.CycleRegularity
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.HeatId
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.HeatTimePeriod
import com.vghost.dairysathiapp.domain.model.RecordHeatRequest
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.repository.BreedingRepository
import com.vghost.dairysathiapp.domain.rules.DailyLifeClock
import com.vghost.dairysathiapp.domain.rules.DefaultEffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.EffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.EstrusAndAiCalculator
import com.vghost.dairysathiapp.domain.rules.HeatSnapshot
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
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
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class HeatFormState(
    val mode: FormMode = FormMode.QUICK,
    val eligibleFemales: List<EligibleFemaleUi> = emptyList(),
    val selectedAnimal: EligibleFemaleUi? = null,
    val todayEpochDay: Long = 0L,
    val heatDateEpochDay: Long = 0L,
    val intensity: HeatIntensity = HeatIntensity.NOT_SPECIFIED,
    val timePeriod: HeatTimePeriod = HeatTimePeriod.MORNING,
    val selectedSymptoms: Set<String> = emptySet(),
    val notes: String = "",
    val cycleRegularity: CycleRegularity = CycleRegularity.REGULAR,
    val predictedNextHeatEpochDay: Long? = null,
    val predictionConfidenceDays: Int = 3,
    val aiWindowZone: AiWindowZone = AiWindowZone.GREEN,
    val aiWindowNightShift: Boolean = false,
    val dateErrorKey: String? = null,
    val showCategoryCPrompt: Boolean = false,
    val draftRestorable: Boolean = false,
    val isDirty: Boolean = false,
    val isSaving: Boolean = false
)

sealed interface HeatFormAction {
    data class SetMode(val mode: FormMode) : HeatFormAction
    data class SelectAnimal(val animalId: AnimalId) : HeatFormAction
    data class SetHeatDate(val epochDay: Long) : HeatFormAction
    data class SetIntensity(val intensity: HeatIntensity) : HeatFormAction
    data class SetTimePeriod(val period: HeatTimePeriod) : HeatFormAction
    data class ToggleSymptom(val symptom: String) : HeatFormAction
    data class SetNotes(val notes: String) : HeatFormAction
    data object ConfirmCategoryC : HeatFormAction
    data object DismissCategoryCPrompt : HeatFormAction
    data object ResumeDraft : HeatFormAction
    data object DiscardDraft : HeatFormAction
    data object FlushDraftNow : HeatFormAction
    data object Submit : HeatFormAction
}

sealed interface HeatFormEvent {
    data class Saved(val heatId: HeatId) : HeatFormEvent
    data class Error(val message: String) : HeatFormEvent
}

class HeatFormViewModel(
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
    private val _state = mutableStateOf(
        HeatFormState(
            todayEpochDay = todayDay,
            heatDateEpochDay = todayDay
        )
    )
    val state: State<HeatFormState> = _state

    private val _events = Channel<HeatFormEvent>(Channel.BUFFERED)
    val events: Flow<HeatFormEvent> = _events.receiveAsFlow()

    private var debounceJob: Job? = null
    private var periodicJob: Job? = null
    private val targetKey = initialAnimalId?.value ?: "NEW"

    init {
        loadInitialData()
        startPeriodicDraftSave()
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
                    val repro = db.productionStatusDao().getByAnimalDimension(animal.animalId, "REPRODUCTION")?.stage
                    val baselineDay = animal.lastCalvingDateEpochDay ?: animal.dateOfEntryEpochDay ?: todayDay
                    EligibleFemaleUi(
                        animalId = animal.animalId,
                        name = animal.name,
                        tagNumber = animal.tagNumber,
                        species = animal.species,
                        daysOpen = (todayDay - baselineDay).coerceAtLeast(0L),
                        fatherId = animal.fatherId,
                        isPregnant = repro == "PREGNANT" || animal.conceptionDateEpochDay != null,
                        isBarren = repro == "BARREN",
                        daysPostCalving = animal.lastCalvingDateEpochDay?.let { todayDay - it }
                    )
                }
                .sortedByDescending { it.daysOpen }

            val selected = initialAnimalId?.let { id -> females.firstOrNull { it.animalId == id.value } }
                ?: females.firstOrNull { !it.isPregnant }
                ?: females.firstOrNull()

            val existingDraft = draftRepo.getDraft(farmerId, FORM_TYPE_HEAT, targetKey)
            _state.value = _state.value.copy(
                eligibleFemales = females,
                selectedAnimal = selected,
                draftRestorable = existingDraft != null
            )
            selected?.let { refreshPredictions(it) }
        }
    }

    fun onAction(action: HeatFormAction) {
        when (action) {
            is HeatFormAction.SetMode -> {
                _state.value = _state.value.copy(mode = action.mode, isDirty = true)
                scheduleDebouncedDraftSave()
            }
            is HeatFormAction.SelectAnimal -> {
                val found = _state.value.eligibleFemales.firstOrNull { it.animalId == action.animalId.value }
                _state.value = _state.value.copy(selectedAnimal = found, isDirty = true)
                if (found != null) {
                    scope.launch { refreshPredictions(found) }
                }
                scheduleDebouncedDraftSave()
            }
            is HeatFormAction.SetHeatDate -> {
                val err = if (action.epochDay > todayDay) BarnStringKeys.BREEDING_FUTURE_DATE_ERROR else null
                _state.value = _state.value.copy(
                    heatDateEpochDay = action.epochDay,
                    dateErrorKey = err,
                    isDirty = true
                )
                _state.value.selectedAnimal?.let { animal ->
                    scope.launch { refreshPredictions(animal) }
                }
                scheduleDebouncedDraftSave()
            }
            is HeatFormAction.SetIntensity -> {
                val (normalized, escalated) = EstrusAndAiCalculator.normalizeSymptomsAndIntensity(
                    _state.value.selectedSymptoms,
                    action.intensity
                )
                _state.value = _state.value.copy(
                    selectedSymptoms = normalized,
                    intensity = escalated,
                    isDirty = true
                )
                scheduleDebouncedDraftSave()
            }
            is HeatFormAction.SetTimePeriod -> {
                _state.value = _state.value.copy(timePeriod = action.period, isDirty = true)
                _state.value.selectedAnimal?.let { animal ->
                    scope.launch { refreshPredictions(animal) }
                }
                scheduleDebouncedDraftSave()
            }
            is HeatFormAction.ToggleSymptom -> {
                val updated = _state.value.selectedSymptoms.toMutableSet().apply {
                    if (!add(action.symptom)) remove(action.symptom)
                }
                val (normalized, escalated) = EstrusAndAiCalculator.normalizeSymptomsAndIntensity(
                    updated,
                    _state.value.intensity
                )
                _state.value = _state.value.copy(
                    selectedSymptoms = normalized,
                    intensity = escalated,
                    isDirty = true
                )
                scheduleDebouncedDraftSave()
            }
            is HeatFormAction.SetNotes -> {
                _state.value = _state.value.copy(notes = action.notes.take(500), isDirty = true)
                scheduleDebouncedDraftSave()
            }
            HeatFormAction.ConfirmCategoryC -> {
                _state.value = _state.value.copy(showCategoryCPrompt = false)
                submitInternal(categoryCConfirmed = true)
            }
            HeatFormAction.DismissCategoryCPrompt -> {
                _state.value = _state.value.copy(showCategoryCPrompt = false)
            }
            HeatFormAction.ResumeDraft -> resumeDraft()
            HeatFormAction.DiscardDraft -> discardDraft()
            HeatFormAction.FlushDraftNow -> flushDraftBlocking()
            HeatFormAction.Submit -> {
                val animal = _state.value.selectedAnimal ?: return
                if ((animal.isPregnant || animal.isBarren)) {
                    _state.value = _state.value.copy(showCategoryCPrompt = true)
                } else {
                    submitInternal(categoryCConfirmed = false)
                }
            }
        }
    }

    private suspend fun refreshPredictions(animal: EligibleFemaleUi) {
        val heatsDesc = db.heatRecordDao().getForAnimal(animal.animalId).map {
            HeatSnapshot(
                epochDay = it.heatDateEpochDay,
                intensity = runCatching { HeatIntensity.valueOf(it.intensity) }.getOrDefault(HeatIntensity.NOT_SPECIFIED),
                autoGenerated = it.entryMethod == "AUTO_FROM_AI"
            )
        }
        val species = runCatching { Species.valueOf(animal.species) }.getOrDefault(Species.COW)
        val prediction = EstrusAndAiCalculator.predictNextHeatEpochDay(species, heatsDesc)
        val regularity = if (heatsDesc.size >= 2) {
            val delta = kotlin.math.abs(heatsDesc[0].epochDay - heatsDesc[1].epochDay).toInt()
            EstrusAndAiCalculator.classifyCycleInterval(delta)
        } else {
            CycleRegularity.REGULAR
        }

        val onsetHour = when (_state.value.timePeriod) {
            HeatTimePeriod.MORNING -> 7
            HeatTimePeriod.AFTERNOON -> 13
            HeatTimePeriod.EVENING -> 17
            HeatTimePeriod.NIGHT -> 21
        }
        val targetServiceHour = (onsetHour + 14) % 24
        val windowResult = EstrusAndAiCalculator.evaluateNightAwareAiWindowByHours(14)
        val nightShift = targetServiceHour < 7 || targetServiceHour >= 19

        _state.value = _state.value.copy(
            cycleRegularity = regularity,
            predictedNextHeatEpochDay = _state.value.heatDateEpochDay + prediction.predictedCycleDays,
            predictionConfidenceDays = prediction.confidenceWindowDays,
            aiWindowZone = windowResult.zone,
            aiWindowNightShift = nightShift
        )
    }

    private fun submitInternal(categoryCConfirmed: Boolean) {
        val s = _state.value
        val animal = s.selectedAnimal ?: return
        if (s.heatDateEpochDay > todayDay) {
            _state.value = s.copy(dateErrorKey = BarnStringKeys.BREEDING_FUTURE_DATE_ERROR)
            return
        }
        if (s.isSaving) return
        _state.value = s.copy(isSaving = true)

        scope.launch {
            val onsetHour = when (s.timePeriod) {
                HeatTimePeriod.MORNING -> 7L
                HeatTimePeriod.AFTERNOON -> 13L
                HeatTimePeriod.EVENING -> 17L
                HeatTimePeriod.NIGHT -> 21L
            }
            val result = breedingRepository.recordHeat(
                RecordHeatRequest(
                    animalId = AnimalId(animal.animalId),
                    heatDateEpochDay = s.heatDateEpochDay,
                    intensity = s.intensity,
                    symptoms = s.selectedSymptoms,
                    notes = s.notes.takeIf { it.isNotBlank() },
                    heatTimestampMs = s.heatDateEpochDay * 86_400_000L + onsetHour * 3_600_000L,
                    categoryCConfirmed = categoryCConfirmed,
                    farmerId = farmerId
                )
            )
            result.onSuccess { heatId ->
                draftRepo.deleteDraft(farmerId, FORM_TYPE_HEAT, targetKey)
                _state.value = _state.value.copy(isSaving = false, isDirty = false)
                _events.trySend(HeatFormEvent.Saved(heatId))
            }.onFailure { err ->
                _state.value = _state.value.copy(isSaving = false)
                _events.trySend(HeatFormEvent.Error(err.message ?: "Save failed"))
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

    private fun startPeriodicDraftSave() {
        periodicJob = scope.launch {
            while (isActive) {
                delay(30_000L)
                if (_state.value.isDirty) persistDraft()
            }
        }
    }

    private suspend fun persistDraft() {
        val s = _state.value
        if (!s.isDirty) return
        val json = JSONObject().apply {
            put("animalId", s.selectedAnimal?.animalId ?: "")
            put("heatDateEpochDay", s.heatDateEpochDay)
            put("intensity", s.intensity.name)
            put("timePeriod", s.timePeriod.name)
            put("symptoms", JSONArray(s.selectedSymptoms.toList()))
            put("notes", s.notes)
        }
        val nowMs = clock.nowUtcMs(null)
        draftRepo.upsertDraftNonCancellable(
            FormDraftEntity(
                draftId = "draft_${farmerId.value}_${FORM_TYPE_HEAT}_$targetKey",
                farmerId = farmerId.value,
                formType = FORM_TYPE_HEAT,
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

    private fun resumeDraft() {
        scope.launch {
            val draft = draftRepo.getDraft(farmerId, FORM_TYPE_HEAT, targetKey) ?: return@launch
            val json = JSONObject(draft.payloadJson)
            val animal = _state.value.eligibleFemales.firstOrNull { it.animalId == json.optString("animalId") }
                ?: _state.value.selectedAnimal
            val arr = json.optJSONArray("symptoms") ?: JSONArray()
            val syms = buildSet {
                for (i in 0 until arr.length()) add(arr.getString(i))
            }
            _state.value = _state.value.copy(
                selectedAnimal = animal,
                heatDateEpochDay = json.optLong("heatDateEpochDay", todayDay),
                intensity = runCatching { HeatIntensity.valueOf(json.optString("intensity")) }.getOrDefault(HeatIntensity.NOT_SPECIFIED),
                timePeriod = runCatching { HeatTimePeriod.valueOf(json.optString("timePeriod")) }.getOrDefault(HeatTimePeriod.MORNING),
                selectedSymptoms = syms,
                notes = json.optString("notes", ""),
                draftRestorable = false,
                isDirty = false
            )
        }
    }

    private fun discardDraft() {
        scope.launch {
            draftRepo.deleteDraft(farmerId, FORM_TYPE_HEAT, targetKey)
            _state.value = _state.value.copy(draftRestorable = false)
        }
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
        const val FORM_TYPE_HEAT = "HEAT"
    }
}
