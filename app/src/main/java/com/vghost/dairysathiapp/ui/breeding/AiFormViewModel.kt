package com.vghost.dairysathiapp.ui.breeding

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.local.entity.HeatRecordEntity
import com.vghost.dairysathiapp.data.repository.RoomDraftRepository
import com.vghost.dairysathiapp.domain.model.AiId
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.BullType
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.HeatId
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.PendingAiAction
import com.vghost.dairysathiapp.domain.model.RecordAiRequest
import com.vghost.dairysathiapp.domain.model.SemenType
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.repository.BreedingRepository
import com.vghost.dairysathiapp.domain.rules.DailyLifeClock
import com.vghost.dairysathiapp.domain.rules.DefaultEffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.EffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.EstrusAndAiCalculator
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
data class AiFormState(
    val mode: FormMode = FormMode.QUICK,
    val eligibleFemales: List<EligibleFemaleUi> = emptyList(),
    val selectedAnimal: EligibleFemaleUi? = null,
    val todayEpochDay: Long = 0L,
    val aiDateEpochDay: Long = 0L,
    val aiHourOfDay: Int = 9,
    val linkedHeat: HeatRecordEntity? = null,
    val bullType: BullType = BullType.REGISTERED_SEMEN,
    val semenCompany: String = "",
    val bullName: String = "",
    val bullTagNumber: String = "",
    val bullBreed: String = "",
    val selectedSireId: String = "",
    val semenType: SemenType = SemenType.CONVENTIONAL,
    val aiTechnician: String = "",
    val costRupeesText: String = "",
    val notes: String = "",
    val showVwpWarning: Boolean = false,
    val showOver48hWarning: Boolean = false,
    val showNightWarning: Boolean = false,
    val inbreedingBlocked: Boolean = false,
    val showProxyHeatModal: Boolean = false,
    val showAutoFailDialog: Boolean = false,
    val draftRestorable: Boolean = false,
    val isDirty: Boolean = false,
    val isSaving: Boolean = false
)

sealed interface AiFormAction {
    data class SetMode(val mode: FormMode) : AiFormAction
    data class SelectAnimal(val animalId: AnimalId) : AiFormAction
    data class SetAiDate(val epochDay: Long) : AiFormAction
    data class SetAiHour(val hour: Int) : AiFormAction
    data class SetBullType(val type: BullType) : AiFormAction
    data class SetSemenCompany(val value: String) : AiFormAction
    data class SetBullName(val value: String) : AiFormAction
    data class SetBullTag(val value: String) : AiFormAction
    data class SetBullBreed(val value: String) : AiFormAction
    data class SelectSire(val sireId: String) : AiFormAction
    data class SetSemenType(val type: SemenType) : AiFormAction
    data class SetTechnician(val value: String) : AiFormAction
    data class SetCostRupees(val value: String) : AiFormAction
    data class SetNotes(val value: String) : AiFormAction
    data object ChooseProxyAutoCreate : AiFormAction
    data object ChooseProxySkip : AiFormAction
    data object ChooseProxyManualHeat : AiFormAction
    data object DismissProxyModal : AiFormAction
    data object ConfirmAutoFail : AiFormAction
    data object DismissAutoFailDialog : AiFormAction
    data object ResumeDraft : AiFormAction
    data object DiscardDraft : AiFormAction
    data object FlushDraftNow : AiFormAction
    data object Submit : AiFormAction
}

sealed interface AiFormEvent {
    data class Saved(val aiId: AiId) : AiFormEvent
    data class NavigateToManualHeat(val animalId: AnimalId) : AiFormEvent
    data class Error(val message: String) : AiFormEvent
}

class AiFormViewModel(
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
        AiFormState(
            todayEpochDay = todayDay,
            aiDateEpochDay = todayDay
        )
    )
    val state: State<AiFormState> = _state

    private val _events = Channel<AiFormEvent>(Channel.BUFFERED)
    val events: Flow<AiFormEvent> = _events.receiveAsFlow()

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
                .filter { !it.isPregnant }
                .sortedByDescending { it.daysOpen }

            val selected = initialAnimalId?.let { id -> females.firstOrNull { it.animalId == id.value } }
                ?: females.firstOrNull()
            val draft = draftRepo.getDraft(farmerId, FORM_TYPE_AI, targetKey)
            _state.value = _state.value.copy(
                eligibleFemales = females,
                selectedAnimal = selected,
                draftRestorable = draft != null
            )
            selected?.let { refreshAnimalContext(it) }
        }
    }

    fun onAction(action: AiFormAction) {
        when (action) {
            is AiFormAction.SetMode -> {
                _state.value = _state.value.copy(mode = action.mode, isDirty = true)
                scheduleDebouncedDraftSave()
            }
            is AiFormAction.SelectAnimal -> {
                val found = _state.value.eligibleFemales.firstOrNull { it.animalId == action.animalId.value }
                _state.value = _state.value.copy(selectedAnimal = found, isDirty = true)
                if (found != null) scope.launch { refreshAnimalContext(found) }
                scheduleDebouncedDraftSave()
            }
            is AiFormAction.SetAiDate -> {
                val clampedDay = action.epochDay.coerceAtMost(todayDay)
                _state.value = _state.value.copy(aiDateEpochDay = clampedDay, isDirty = true)
                _state.value.selectedAnimal?.let { scope.launch { refreshAnimalContext(it) } }
                scheduleDebouncedDraftSave()
            }
            is AiFormAction.SetAiHour -> {
                val night = action.hour < 7 || action.hour >= 19
                _state.value = _state.value.copy(aiHourOfDay = action.hour, showNightWarning = night, isDirty = true)
                scheduleDebouncedDraftSave()
            }
            is AiFormAction.SetBullType -> {
                _state.value = _state.value.copy(bullType = action.type, isDirty = true)
                scheduleDebouncedDraftSave()
            }
            is AiFormAction.SetSemenCompany -> _state.value = _state.value.copy(semenCompany = action.value, isDirty = true)
            is AiFormAction.SetBullName -> _state.value = _state.value.copy(bullName = action.value, isDirty = true)
            is AiFormAction.SetBullTag -> _state.value = _state.value.copy(bullTagNumber = action.value, isDirty = true)
            is AiFormAction.SetBullBreed -> _state.value = _state.value.copy(bullBreed = action.value, isDirty = true)
            is AiFormAction.SelectSire -> {
                val animal = _state.value.selectedAnimal
                val inbred = animal?.fatherId != null && action.sireId.isNotBlank() && animal.fatherId == action.sireId
                _state.value = _state.value.copy(
                    selectedSireId = action.sireId,
                    inbreedingBlocked = inbred,
                    isDirty = true
                )
            }
            is AiFormAction.SetSemenType -> _state.value = _state.value.copy(semenType = action.type, isDirty = true)
            is AiFormAction.SetTechnician -> _state.value = _state.value.copy(aiTechnician = action.value, isDirty = true)
            is AiFormAction.SetCostRupees -> _state.value = _state.value.copy(costRupeesText = action.value.filter { it.isDigit() }, isDirty = true)
            is AiFormAction.SetNotes -> _state.value = _state.value.copy(notes = action.value.take(500), isDirty = true)
            AiFormAction.ChooseProxyAutoCreate -> {
                _state.value = _state.value.copy(showProxyHeatModal = false)
                submitInternal(autoFailConfirmed = false, skipProxyHeat = false, bypassProxyModal = true)
            }
            AiFormAction.ChooseProxySkip -> {
                _state.value = _state.value.copy(showProxyHeatModal = false)
                submitInternal(autoFailConfirmed = false, skipProxyHeat = true, bypassProxyModal = true)
            }
            AiFormAction.ChooseProxyManualHeat -> {
                _state.value = _state.value.copy(showProxyHeatModal = false)
                _state.value.selectedAnimal?.let {
                    _events.trySend(AiFormEvent.NavigateToManualHeat(AnimalId(it.animalId)))
                }
            }
            AiFormAction.DismissProxyModal -> _state.value = _state.value.copy(showProxyHeatModal = false)
            AiFormAction.ConfirmAutoFail -> {
                _state.value = _state.value.copy(showAutoFailDialog = false)
                submitInternal(autoFailConfirmed = true, skipProxyHeat = false, bypassProxyModal = false)
            }
            AiFormAction.DismissAutoFailDialog -> _state.value = _state.value.copy(showAutoFailDialog = false)
            AiFormAction.ResumeDraft -> resumeDraft()
            AiFormAction.DiscardDraft -> discardDraft()
            AiFormAction.FlushDraftNow -> flushDraftBlocking()
            AiFormAction.Submit -> submitInternal(autoFailConfirmed = false, skipProxyHeat = false, bypassProxyModal = false)
        }
    }

    private suspend fun refreshAnimalContext(animal: EligibleFemaleUi) {
        val heats = db.heatRecordDao().getForAnimal(animal.animalId)
        val aiDay = _state.value.aiDateEpochDay
        val recentHeat = heats.firstOrNull { it.heatDateEpochDay in (aiDay - 2L)..aiDay }
        val latestHeat = heats.firstOrNull()
        val over48h = latestHeat != null && (aiDay - latestHeat.heatDateEpochDay) > 2L
        val vwp = animal.daysPostCalving != null && animal.daysPostCalving < 45L
        val inbred = animal.fatherId != null && _state.value.selectedSireId.isNotBlank() &&
            animal.fatherId == _state.value.selectedSireId

        _state.value = _state.value.copy(
            linkedHeat = recentHeat,
            showVwpWarning = vwp,
            showOver48hWarning = over48h,
            inbreedingBlocked = inbred
        )
    }

    private fun submitInternal(
        autoFailConfirmed: Boolean,
        skipProxyHeat: Boolean,
        bypassProxyModal: Boolean
    ) {
        val s = _state.value
        val animal = s.selectedAnimal ?: return
        if (s.inbreedingBlocked || s.isSaving) return

        val aiMs = s.aiDateEpochDay * 86_400_000L + s.aiHourOfDay * 3_600_000L

        runBlocking {
            val existingAis = db.aiRecordDao().getForAnimal(animal.animalId)
            val pendingAi = existingAis.firstOrNull { ai ->
                db.pregnancyTestDao().getForAi(ai.aiId).none { it.result == "POSITIVE" || it.result == "NEGATIVE" }
            }
            if (!autoFailConfirmed && pendingAi != null) {
                val pendingMs = pendingAi.aiDateEpochDay * 86_400_000L + 10L * 3_600_000L
                val species = runCatching { Species.valueOf(animal.species) }.getOrDefault(Species.COW)
                val conflict = EstrusAndAiCalculator.evaluatePendingAiConflict(species, pendingMs, aiMs, isNewHeat = false)
                if (conflict.action == PendingAiAction.PROMPT_AUTO_FAIL ||
                    conflict.action == PendingAiAction.AUTO_FAIL_CASCADE
                ) {
                    _state.value = s.copy(showAutoFailDialog = true)
                    return@runBlocking
                }
            }

            if (!bypassProxyModal && s.linkedHeat == null) {
                _state.value = s.copy(showProxyHeatModal = true)
                return@runBlocking
            }

            _state.value = s.copy(isSaving = true)
            val costPaise = s.costRupeesText.toLongOrNull()?.let { Paise(it * 100L) }
            val result = breedingRepository.recordAi(
                RecordAiRequest(
                    animalId = AnimalId(animal.animalId),
                    heatId = s.linkedHeat?.let { HeatId(it.heatId) },
                    aiDateEpochDay = s.aiDateEpochDay,
                    semenType = s.semenType,
                    bullType = s.bullType,
                    sireId = s.selectedSireId.takeIf { it.isNotBlank() },
                    costPaise = costPaise,
                    notes = s.notes.takeIf { it.isNotBlank() },
                    aiTimestampMs = aiMs,
                    autoFailConfirmed = autoFailConfirmed,
                    skipProxyHeat = skipProxyHeat,
                    farmerId = farmerId
                )
            )
            result.onSuccess { aiId ->
                draftRepo.deleteDraft(farmerId, FORM_TYPE_AI, targetKey)
                _state.value = _state.value.copy(isSaving = false, isDirty = false)
                _events.trySend(AiFormEvent.Saved(aiId))
            }.onFailure { err ->
                _state.value = _state.value.copy(isSaving = false)
                _events.trySend(AiFormEvent.Error(err.message ?: "Save failed"))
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
            put("aiDateEpochDay", s.aiDateEpochDay)
            put("aiHourOfDay", s.aiHourOfDay)
            put("bullType", s.bullType.name)
            put("semenType", s.semenType.name)
            put("sireId", s.selectedSireId)
            put("costRupeesText", s.costRupeesText)
            put("notes", s.notes)
        }
        val nowMs = clock.nowUtcMs(null)
        draftRepo.upsertDraftNonCancellable(
            FormDraftEntity(
                draftId = "draft_${farmerId.value}_${FORM_TYPE_AI}_$targetKey",
                farmerId = farmerId.value,
                formType = FORM_TYPE_AI,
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
            val draft = draftRepo.getDraft(farmerId, FORM_TYPE_AI, targetKey) ?: return@launch
            val json = JSONObject(draft.payloadJson)
            val animal = _state.value.eligibleFemales.firstOrNull { it.animalId == json.optString("animalId") }
                ?: _state.value.selectedAnimal
            _state.value = _state.value.copy(
                selectedAnimal = animal,
                aiDateEpochDay = json.optLong("aiDateEpochDay", todayDay),
                aiHourOfDay = json.optInt("aiHourOfDay", 9),
                bullType = runCatching { BullType.valueOf(json.optString("bullType")) }.getOrDefault(BullType.REGISTERED_SEMEN),
                semenType = runCatching { SemenType.valueOf(json.optString("semenType")) }.getOrDefault(SemenType.CONVENTIONAL),
                selectedSireId = json.optString("sireId", ""),
                costRupeesText = json.optString("costRupeesText", ""),
                notes = json.optString("notes", ""),
                draftRestorable = false,
                isDirty = false
            )
        }
    }

    private fun discardDraft() {
        scope.launch {
            draftRepo.deleteDraft(farmerId, FORM_TYPE_AI, targetKey)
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
        const val FORM_TYPE_AI = "AI"
    }
}
