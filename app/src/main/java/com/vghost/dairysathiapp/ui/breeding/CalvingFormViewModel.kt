package com.vghost.dairysathiapp.ui.breeding

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.AiRecordEntity
import com.vghost.dairysathiapp.data.repository.RoomDraftRepository
import com.vghost.dairysathiapp.domain.model.AiId
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.CalfBirthStatus
import com.vghost.dairysathiapp.domain.model.CalfCountType
import com.vghost.dairysathiapp.domain.model.CalvingId
import com.vghost.dairysathiapp.domain.model.CalvingType
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.model.PostCalvingHealth
import com.vghost.dairysathiapp.domain.model.RecordCalvingRequest
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.repository.BreedingRepository
import com.vghost.dairysathiapp.domain.rules.CalvingDomainValidator
import com.vghost.dairysathiapp.domain.rules.DefaultEffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.EffectiveUtcClock
import com.vghost.dairysathiapp.ui.i18n.BarnStringKeys
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@Immutable
data class CalvingFormState(
    val eligibleMothers: List<EligibleFemaleUi> = emptyList(),
    val selectedMother: EligibleFemaleUi? = null,
    val linkedAi: AiRecordEntity? = null,
    val todayEpochDay: Long = 0L,
    val calvingDateEpochDay: Long = 0L,
    val calvingType: CalvingType = CalvingType.NORMAL,
    val deliveryEase: Int = 1,
    val complications: Set<String> = emptySet(),
    val calfCountType: CalfCountType = CalfCountType.SINGLE,
    val calf1Sex: Sex = Sex.FEMALE,
    val calf1BirthStatus: CalfBirthStatus = CalfBirthStatus.ALIVE_HEALTHY,
    val calf1Name: String = "",
    val calf1Tag: String = "",
    val calf2Sex: Sex = Sex.FEMALE,
    val calf2BirthStatus: CalfBirthStatus = CalfBirthStatus.ALIVE_HEALTHY,
    val calf2Name: String = "",
    val calf2Tag: String = "",
    val colostrumFed: String = "<2h",
    val placentaExpelled: String = "Yes",
    val postCalvingHealth: PostCalvingHealth = PostCalvingHealth.GOOD,
    val costRupeesText: String = "",
    val notes: String = "",
    val isAbortionRoute: Boolean = false,
    val twinTagErrorKey: String? = null,
    val dateBlocked: Boolean = false,
    val isSaving: Boolean = false,
    val lastError: String? = null
)

sealed interface CalvingFormAction {
    data class SelectMother(val animalId: AnimalId) : CalvingFormAction
    data class SetCalvingDate(val epochDay: Long) : CalvingFormAction
    data class SetCalvingType(val type: CalvingType) : CalvingFormAction
    data class SetDeliveryEase(val ease: Int) : CalvingFormAction
    data class ToggleComplication(val complication: String) : CalvingFormAction
    data class SetCalfCountType(val countType: CalfCountType) : CalvingFormAction
    data class SetCalf1Sex(val sex: Sex) : CalvingFormAction
    data class SetCalf1BirthStatus(val status: CalfBirthStatus) : CalvingFormAction
    data class SetCalf1Tag(val tag: String) : CalvingFormAction
    data class SetCalf2Sex(val sex: Sex) : CalvingFormAction
    data class SetCalf2BirthStatus(val status: CalfBirthStatus) : CalvingFormAction
    data class SetCalf2Tag(val tag: String) : CalvingFormAction
    data class SetColostrumFed(val value: String) : CalvingFormAction
    data class SetPlacentaExpelled(val value: String) : CalvingFormAction
    data class SetCostRupees(val text: String) : CalvingFormAction
    data class SetNotes(val notes: String) : CalvingFormAction
    data object Submit : CalvingFormAction
}

sealed interface CalvingFormEvent {
    data class Saved(val calvingId: CalvingId) : CalvingFormEvent
    data object AbortionRecorded : CalvingFormEvent
    data class Error(val message: String) : CalvingFormEvent
}

class CalvingFormViewModel(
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
    private val _state = mutableStateOf(CalvingFormState(todayEpochDay = todayDay, calvingDateEpochDay = todayDay))
    val state: State<CalvingFormState> = _state

    private val _events = Channel<CalvingFormEvent>(Channel.BUFFERED)
    val events: Flow<CalvingFormEvent> = _events.receiveAsFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        scope.launch {
            val mothers = db.animalDao().getAllForFarmer(farmerId.value)
                .filter { it.status == "ACTIVE" && it.sex == "FEMALE" }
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
                .sortedByDescending { it.isPregnant }

            val selected = initialAnimalId?.let { id -> mothers.firstOrNull { it.animalId == id.value } }
                ?: mothers.firstOrNull()
            _state.value = _state.value.copy(eligibleMothers = mothers, selectedMother = selected)
            selected?.let { refreshMotherContext(it, _state.value.calvingDateEpochDay) }
        }
    }

    private suspend fun refreshMotherContext(mother: EligibleFemaleUi, calvingDate: Long) {
        val animalEntity = db.animalDao().getById(farmerId.value, mother.animalId)
        val ais = db.aiRecordDao().getForAnimal(mother.animalId)
        val ai = ais.firstOrNull()
        val species = runCatching { Species.valueOf(mother.species) }.getOrDefault(Species.COW)
        val decision = CalvingDomainValidator.validateCalvingDates(
            species = species,
            calvingEpochDay = calvingDate,
            aiEpochDay = ai?.aiDateEpochDay,
            lastCalvingEpochDay = animalEntity?.lastCalvingDateEpochDay,
            todayEpochDay = todayDay
        )
        val nextLact = (animalEntity?.lactationNumber ?: 0) + 1
        val defaultCalf1Name = CalvingDomainValidator.buildNewbornCalfName(mother.name, nextLact)
        val defaultCalf2Name = "${defaultCalf1Name}-B"

        _state.value = _state.value.copy(
            linkedAi = ai,
            isAbortionRoute = decision.route == CalvingDomainValidator.CalvingDateRoute.ABORTION_ONLY &&
                calvingDate <= todayDay && ai != null && (calvingDate - ai.aiDateEpochDay) < species.minViableGestationDays,
            dateBlocked = !decision.allowed && decision.route != CalvingDomainValidator.CalvingDateRoute.ABORTION_ONLY,
            calf1Name = _state.value.calf1Name.ifBlank { defaultCalf1Name },
            calf2Name = _state.value.calf2Name.ifBlank { defaultCalf2Name }
        )
    }

    fun onAction(action: CalvingFormAction) {
        when (action) {
            is CalvingFormAction.SelectMother -> {
                val found = _state.value.eligibleMothers.firstOrNull { it.animalId == action.animalId.value }
                _state.value = _state.value.copy(selectedMother = found)
                if (found != null) scope.launch { refreshMotherContext(found, _state.value.calvingDateEpochDay) }
            }
            is CalvingFormAction.SetCalvingDate -> {
                val clamped = action.epochDay.coerceAtMost(todayDay)
                _state.value = _state.value.copy(calvingDateEpochDay = clamped)
                _state.value.selectedMother?.let { scope.launch { refreshMotherContext(it, clamped) } }
            }
            is CalvingFormAction.SetCalvingType -> _state.value = _state.value.copy(calvingType = action.type)
            is CalvingFormAction.SetDeliveryEase -> _state.value = _state.value.copy(deliveryEase = action.ease.coerceIn(1, 5))
            is CalvingFormAction.ToggleComplication -> {
                val updated = _state.value.complications.toMutableSet().apply {
                    if (!add(action.complication)) remove(action.complication)
                }
                _state.value = _state.value.copy(complications = updated)
            }
            is CalvingFormAction.SetCalfCountType -> {
                _state.value = _state.value.copy(calfCountType = action.countType)
                validateTwinTags()
            }
            is CalvingFormAction.SetCalf1Sex -> _state.value = _state.value.copy(calf1Sex = action.sex)
            is CalvingFormAction.SetCalf1BirthStatus -> _state.value = _state.value.copy(calf1BirthStatus = action.status)
            is CalvingFormAction.SetCalf1Tag -> {
                _state.value = _state.value.copy(calf1Tag = action.tag)
                validateTwinTags()
            }
            is CalvingFormAction.SetCalf2Sex -> _state.value = _state.value.copy(calf2Sex = action.sex)
            is CalvingFormAction.SetCalf2BirthStatus -> _state.value = _state.value.copy(calf2BirthStatus = action.status)
            is CalvingFormAction.SetCalf2Tag -> {
                _state.value = _state.value.copy(calf2Tag = action.tag)
                validateTwinTags()
            }
            is CalvingFormAction.SetColostrumFed -> _state.value = _state.value.copy(colostrumFed = action.value)
            is CalvingFormAction.SetPlacentaExpelled -> _state.value = _state.value.copy(placentaExpelled = action.value)
            is CalvingFormAction.SetCostRupees -> _state.value = _state.value.copy(costRupeesText = action.text.filter { it.isDigit() })
            is CalvingFormAction.SetNotes -> _state.value = _state.value.copy(notes = action.notes.take(500))
            CalvingFormAction.Submit -> submitInternal()
        }
    }

    private fun validateTwinTags() {
        val s = _state.value
        val err = if (s.calfCountType == CalfCountType.TWIN &&
            s.calf1Tag.isNotBlank() && s.calf2Tag.isNotBlank() &&
            !CalvingDomainValidator.validateTwinTags(s.calf1Tag, s.calf2Tag)
        ) {
            BarnStringKeys.CALVING_TWIN_TAG_ERROR
        } else null
        _state.value = s.copy(twinTagErrorKey = err)
    }

    private fun submitInternal() {
        val s = _state.value
        val mother = s.selectedMother ?: return
        if (s.dateBlocked || s.twinTagErrorKey != null || s.isSaving) return

        _state.value = s.copy(isSaving = true)
        scope.launch {
            if (s.isAbortionRoute) {
                breedingRepository.recordPregnancyLoss(
                    farmerId = farmerId,
                    animalId = AnimalId(mother.animalId),
                    lossDateEpochDay = s.calvingDateEpochDay,
                    phase = "EARLY_ABORTION",
                    todayEpochDay = todayDay
                ).onSuccess {
                    _state.value = _state.value.copy(isSaving = false)
                    _events.trySend(CalvingFormEvent.AbortionRecorded)
                }.onFailure { err ->
                    _state.value = _state.value.copy(isSaving = false)
                    _events.trySend(CalvingFormEvent.Error(err.message ?: "Save failed"))
                }
                return@launch
            }

            val costPaise = s.costRupeesText.toLongOrNull()?.let { Paise(it * 100L) }
            val result = breedingRepository.recordCalving(
                RecordCalvingRequest(
                    animalId = AnimalId(mother.animalId),
                    linkedAiId = s.linkedAi?.let { AiId(it.aiId) },
                    calvingDateEpochDay = s.calvingDateEpochDay,
                    calvingType = s.calvingType,
                    calfCountType = s.calfCountType,
                    calfBirthStatus = s.calf1BirthStatus,
                    postCalvingHealth = s.postCalvingHealth,
                    calf1Name = s.calf1Name.takeIf { it.isNotBlank() },
                    calf2Name = if (s.calfCountType == CalfCountType.TWIN) s.calf2Name.takeIf { it.isNotBlank() } else null,
                    calf1Sex = s.calf1Sex,
                    calf1Tag = s.calf1Tag.takeIf { it.isNotBlank() },
                    calf1BirthStatus = s.calf1BirthStatus,
                    calf2Sex = if (s.calfCountType == CalfCountType.TWIN) s.calf2Sex else null,
                    calf2Tag = if (s.calfCountType == CalfCountType.TWIN) s.calf2Tag.takeIf { it.isNotBlank() } else null,
                    calf2BirthStatus = if (s.calfCountType == CalfCountType.TWIN) s.calf2BirthStatus else null,
                    hasUterineProlapse = "Uterine prolapse" in s.complications,
                    costPaise = costPaise,
                    placeholderBackfillIfMissingAi = s.linkedAi == null,
                    todayEpochDay = todayDay,
                    notes = s.notes.takeIf { it.isNotBlank() },
                    farmerId = farmerId
                )
            )
            result.onSuccess { calvingId ->
                _state.value = _state.value.copy(isSaving = false)
                _events.trySend(CalvingFormEvent.Saved(calvingId))
            }.onFailure { err ->
                _state.value = _state.value.copy(isSaving = false, lastError = err.message)
                _events.trySend(CalvingFormEvent.Error(err.message ?: "Save failed"))
            }
        }
    }

    fun close() {
        job.cancel()
    }
}
