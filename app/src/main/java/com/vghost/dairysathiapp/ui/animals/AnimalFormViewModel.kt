package com.vghost.dairysathiapp.ui.animals

import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vghost.dairysathiapp.data.local.entity.FormDraftEntity
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.media.PhotoCompressor
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomDraftRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.FormMode
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.RestoreResult
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.model.TagConflict
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.json.JSONObject

@Immutable
data class AnimalFormState(
    val mode: FormMode = FormMode.QUICK,
    val isEditMode: Boolean = false,
    val speciesLocked: Boolean = false,
    val animalId: AnimalId = AnimalId(UUID.randomUUID().toString()),
    val name: String = "",
    val tagNumber: String = "",
    val previousTags: List<String> = emptyList(),
    val species: Species = Species.COW,
    val breed: String = AnimalDomainRules.breedsFor(Species.COW).first(),
    val availableBreeds: List<String> = AnimalDomainRules.breedsFor(Species.COW),
    val sex: Sex = Sex.FEMALE,
    val ageEstimatorMode: AgeEstimatorMode = AgeEstimatorMode.AGE_GROUP,
    val dobEpochDay: Long? = null,
    val ageGroup: AgeGroup? = AgeGroup.ADULT,
    val lactationNumber: Int? = null,
    val motherId: AnimalId? = null,
    val fatherId: AnimalId? = null,
    val shedId: ShedId? = null,
    val availableSheds: List<ShedEntity> = emptyList(),
    val acquisitionType: AcquisitionType = AcquisitionType.BORN,
    val purchaseDateEpochDay: Long? = null,
    val reproStatus: ReproStatus? = null,
    val isQuarantined: Boolean = false,
    val withdrawalEndEpochDay: Long? = null,
    val notes: String = "",
    val photoPath: String? = null,
    val tagConflict: TagConflict = TagConflict.None,
    val nameError: String? = null,
    val tagError: String? = null,
    val draftRestorable: Boolean = false,
    val isDirty: Boolean = false,
    val isSaving: Boolean = false
)

sealed interface AnimalFormAction {
    data class SetMode(val mode: FormMode) : AnimalFormAction
    data class SetName(val name: String) : AnimalFormAction
    data class SetTagNumber(val tag: String) : AnimalFormAction
    data object BlurTagNumber : AnimalFormAction
    data class ReplaceTag(val newTag: String) : AnimalFormAction
    data class SetSpecies(val species: Species) : AnimalFormAction
    data class SetBreed(val breed: String) : AnimalFormAction
    data class SetSex(val sex: Sex) : AnimalFormAction
    data class SetAgeEstimatorMode(val mode: AgeEstimatorMode) : AnimalFormAction
    data class SetDobEpochDay(val epochDay: Long?) : AnimalFormAction
    data class SetAgeGroup(val ageGroup: AgeGroup?) : AnimalFormAction
    data class SetLactationNumber(val lactation: Int?) : AnimalFormAction
    data class SetMotherId(val motherId: AnimalId?) : AnimalFormAction
    data class SetFatherId(val fatherId: AnimalId?) : AnimalFormAction
    data class SetShedId(val shedId: ShedId?) : AnimalFormAction
    data class SetAcquisitionType(val type: AcquisitionType) : AnimalFormAction
    data class SetPurchaseDateEpochDay(val epochDay: Long?) : AnimalFormAction
    data class SetReproStatus(val status: ReproStatus?) : AnimalFormAction
    data class SetQuarantined(val quarantined: Boolean) : AnimalFormAction
    data class SetWithdrawalEndEpochDay(val epochDay: Long?) : AnimalFormAction
    data class SetNotes(val notes: String) : AnimalFormAction
    data class CompressAndAttachPhoto(val uri: Uri) : AnimalFormAction
    data object RestoreTrashedTagConflict : AnimalFormAction
    data object ResumeDraft : AnimalFormAction
    data object DiscardDraft : AnimalFormAction
    data object FlushDraftNow : AnimalFormAction
    data object Submit : AnimalFormAction
}

sealed interface AnimalFormEvent {
    data class Saved(val animalId: AnimalId) : AnimalFormEvent
    data class RestoredFromTrash(val animalId: AnimalId, val result: RestoreResult) : AnimalFormEvent
    data class Error(val message: String) : AnimalFormEvent
}

class AnimalFormViewModel(
    private val farmerId: FarmerId,
    private val animalRepository: RoomAnimalRepository,
    private val draftRepository: RoomDraftRepository,
    private val shedRepository: RoomShedRepository? = null,
    private val photoCompressor: PhotoCompressor? = null,
    private val editingAnimalId: AnimalId? = null,
    initialMode: FormMode = FormMode.QUICK,
    private val clockMs: () -> Long = { System.currentTimeMillis() },
    private val currentEpochDay: () -> Long = { LocalDate.now().toEpochDay() }
) : ViewModel() {

    private val targetEntityId: String = editingAnimalId?.value ?: "NEW"
    private val flushScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = mutableStateOf(
        AnimalFormState(
            mode = initialMode,
            isEditMode = editingAnimalId != null,
            speciesLocked = editingAnimalId != null,
            animalId = editingAnimalId ?: AnimalId(UUID.randomUUID().toString())
        )
    )
    val state: State<AnimalFormState> = _state

    private val _events = Channel<AnimalFormEvent>(Channel.BUFFERED)
    val events: Flow<AnimalFormEvent> = _events.receiveAsFlow()

    private var debounceJob: Job? = null
    private var periodicJob: Job? = null
    private var loadedExistingAnimal: Animal? = null
    private var pendingDraftEntity: FormDraftEntity? = null

    init {
        viewModelScope.launch {
            if (editingAnimalId != null) {
                val existing = animalRepository.observeAnimalById(farmerId, editingAnimalId).first()
                if (existing != null) {
                    loadedExistingAnimal = existing
                    val breeds = AnimalDomainRules.breedsFor(existing.species)
                    _state.value = _state.value.copy(
                        isEditMode = true,
                        speciesLocked = true,
                        animalId = existing.animalId,
                        name = existing.name,
                        tagNumber = existing.tagNumber.orEmpty(),
                        previousTags = existing.previousTags,
                        species = existing.species,
                        breed = existing.breed,
                        availableBreeds = breeds,
                        sex = existing.sex,
                        ageEstimatorMode = existing.ageEstimatorMode,
                        dobEpochDay = existing.dobEpochDay,
                        ageGroup = existing.ageGroup,
                        lactationNumber = existing.lactationNumber,
                        motherId = existing.motherId,
                        fatherId = existing.fatherId,
                        shedId = existing.shedId,
                        acquisitionType = existing.acquisitionType,
                        purchaseDateEpochDay = existing.purchaseDateEpochDay,
                        reproStatus = existing.reproStatus,
                        isQuarantined = existing.isQuarantined,
                        withdrawalEndEpochDay = existing.withdrawalEndEpochDay,
                        photoPath = existing.photoPath,
                        isDirty = false
                    )
                }
            }

            val draft = draftRepository.getDraft(farmerId, FORM_TYPE, targetEntityId)
            if (draft != null && draft.expiresAt > clockMs()) {
                pendingDraftEntity = draft
                _state.value = _state.value.copy(draftRestorable = true)
            }
        }

        shedRepository?.let { repo ->
            viewModelScope.launch {
                repo.observeSheds(farmerId).collect { sheds ->
                    _state.value = _state.value.copy(availableSheds = sheds)
                }
            }
        }

        periodicJob = viewModelScope.launch {
            while (isActive) {
                delay(PERIODIC_SAVE_MS)
                if (_state.value.isDirty) {
                    persistDraftNonCancellable(_state.value)
                }
            }
        }
    }

    fun onAction(action: AnimalFormAction) {
        when (action) {
            is AnimalFormAction.SetMode -> updateDirty { copy(mode = action.mode) }
            is AnimalFormAction.SetName -> updateDirty {
                copy(name = action.name, nameError = null)
            }
            is AnimalFormAction.SetTagNumber -> {
                val upper = action.tag.uppercase()
                updateDirty {
                    copy(tagNumber = upper, tagError = null, tagConflict = TagConflict.None)
                }
            }
            AnimalFormAction.BlurTagNumber -> verifyTagOnBlur()
            is AnimalFormAction.ReplaceTag -> replaceTagInEdit(action.newTag)
            is AnimalFormAction.SetSpecies -> {
                if (_state.value.speciesLocked) return
                val breeds = AnimalDomainRules.breedsFor(action.species)
                updateDirty {
                    copy(
                        species = action.species,
                        availableBreeds = breeds,
                        breed = if (breed in breeds) breed else breeds.first()
                    )
                }
            }
            is AnimalFormAction.SetBreed -> updateDirty { copy(breed = action.breed) }
            is AnimalFormAction.SetSex -> updateDirty {
                copy(
                    sex = action.sex,
                    reproStatus = AnimalDomainRules.normalizeReproStatus(action.sex, reproStatus)
                )
            }
            is AnimalFormAction.SetAgeEstimatorMode -> updateDirty { copy(ageEstimatorMode = action.mode) }
            is AnimalFormAction.SetDobEpochDay -> updateDirty { copy(dobEpochDay = action.epochDay) }
            is AnimalFormAction.SetAgeGroup -> updateDirty { copy(ageGroup = action.ageGroup) }
            is AnimalFormAction.SetLactationNumber -> updateDirty { copy(lactationNumber = action.lactation) }
            is AnimalFormAction.SetMotherId -> updateDirty { copy(motherId = action.motherId) }
            is AnimalFormAction.SetFatherId -> updateDirty { copy(fatherId = action.fatherId) }
            is AnimalFormAction.SetShedId -> updateDirty { copy(shedId = action.shedId) }
            is AnimalFormAction.SetAcquisitionType -> updateDirty { copy(acquisitionType = action.type) }
            is AnimalFormAction.SetPurchaseDateEpochDay -> updateDirty { copy(purchaseDateEpochDay = action.epochDay) }
            is AnimalFormAction.SetReproStatus -> updateDirty {
                copy(reproStatus = AnimalDomainRules.normalizeReproStatus(sex, action.status))
            }
            is AnimalFormAction.SetQuarantined -> updateDirty { copy(isQuarantined = action.quarantined) }
            is AnimalFormAction.SetWithdrawalEndEpochDay -> updateDirty { copy(withdrawalEndEpochDay = action.epochDay) }
            is AnimalFormAction.SetNotes -> updateDirty { copy(notes = action.notes) }
            is AnimalFormAction.CompressAndAttachPhoto -> compressPhoto(action.uri)
            AnimalFormAction.RestoreTrashedTagConflict -> restoreTrashedConflict()
            AnimalFormAction.ResumeDraft -> resumePendingDraft()
            AnimalFormAction.DiscardDraft -> discardPendingDraft()
            AnimalFormAction.FlushDraftNow -> flushDraftNonCancellableBlockingOrAsync(blocking = true)
            AnimalFormAction.Submit -> submitForm()
        }
    }

    override fun onCleared() {
        periodicJob?.cancel()
        debounceJob?.cancel()
        if (_state.value.isDirty) {
            flushScope.launch {
                persistDraftNonCancellable(_state.value)
            }
        }
        super.onCleared()
    }

    private fun updateDirty(transform: AnimalFormState.() -> AnimalFormState) {
        _state.value = _state.value.transform().copy(isDirty = true)
        scheduleDebounceSave()
    }

    private fun scheduleDebounceSave() {
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(DEBOUNCE_SAVE_MS)
            if (_state.value.isDirty) {
                persistDraftNonCancellable(_state.value)
            }
        }
    }

    private fun flushDraftNonCancellableBlockingOrAsync(blocking: Boolean) {
        val snapshot = _state.value
        if (!snapshot.isDirty) return
        if (blocking) {
            runBlocking {
                persistDraftNonCancellable(snapshot)
            }
        } else {
            flushScope.launch {
                persistDraftNonCancellable(snapshot)
            }
        }
    }

    private suspend fun persistDraftNonCancellable(snapshot: AnimalFormState) {
        val now = clockMs()
        val payload = encodeDraftJson(snapshot)
        withContext(NonCancellable) {
            draftRepository.upsertDraftNonCancellable(
                FormDraftEntity(
                    draftId = "${farmerId.value}:$FORM_TYPE:$targetEntityId",
                    farmerId = farmerId.value,
                    formType = FORM_TYPE,
                    targetEntityId = targetEntityId,
                    payloadJson = payload,
                    updatedAt = now,
                    expiresAt = now + SEVEN_DAYS_MS
                )
            )
        }
    }

    private fun verifyTagOnBlur() {
        val cur = _state.value
        val normalized = AnimalDomainRules.normalizeTag(cur.tagNumber)
        if (!AnimalDomainRules.validateTagFormat(normalized)) {
            _state.value = cur.copy(tagError = "Invalid tag format (A-Z, 0-9, -, max 20)")
            return
        }
        if (normalized == null) {
            _state.value = cur.copy(tagError = null, tagConflict = TagConflict.None)
            return
        }
        viewModelScope.launch {
            val exclude = if (cur.isEditMode) cur.animalId else null
            val conflict = animalRepository.checkTagConflict(farmerId, normalized, excludeId = exclude)
            _state.value = _state.value.copy(
                tagNumber = normalized,
                tagError = null,
                tagConflict = conflict
            )
        }
    }

    private fun replaceTagInEdit(newTag: String) {
        val cur = _state.value
        if (!cur.isEditMode) return
        viewModelScope.launch {
            val res = animalRepository.replaceTag(farmerId, cur.animalId, newTag, clockMs())
            res.onSuccess {
                val updated = animalRepository.observeAnimalById(farmerId, cur.animalId).first()
                if (updated != null) {
                    _state.value = _state.value.copy(
                        tagNumber = updated.tagNumber.orEmpty(),
                        previousTags = updated.previousTags,
                        tagError = null,
                        tagConflict = TagConflict.None
                    )
                }
            }.onFailure { err ->
                _state.value = _state.value.copy(tagError = err.message ?: "Tag replace failed")
            }
        }
    }

    private fun restoreTrashedConflict() {
        val conflict = _state.value.tagConflict as? TagConflict.ExistsInTrash ?: return
        viewModelScope.launch {
            val res = animalRepository.restoreFromTrash(farmerId, conflict.existingAnimalId)
            _state.value = _state.value.copy(tagConflict = TagConflict.None)
            _events.send(AnimalFormEvent.RestoredFromTrash(conflict.existingAnimalId, res))
        }
    }

    private fun compressPhoto(uri: Uri) {
        val compressor = photoCompressor ?: return
        val id = _state.value.animalId
        viewModelScope.launch {
            val result = compressor.compressAndSave(uri, id)
            result.onSuccess { path ->
                updateDirty { copy(photoPath = path) }
            }.onFailure { err ->
                _events.send(AnimalFormEvent.Error(err.message ?: "Photo compression failed"))
            }
        }
    }

    private fun resumePendingDraft() {
        val draft = pendingDraftEntity ?: return
        val restored = decodeDraftJson(_state.value, draft.payloadJson)
        _state.value = restored.copy(draftRestorable = false, isDirty = false)
        pendingDraftEntity = null
    }

    private fun discardPendingDraft() {
        pendingDraftEntity = null
        _state.value = _state.value.copy(draftRestorable = false)
        viewModelScope.launch {
            draftRepository.deleteDraft(farmerId, FORM_TYPE, targetEntityId)
        }
    }

    private fun submitForm() {
        val cur = _state.value
        if (!AnimalDomainRules.validateAnimalName(cur.name)) {
            _state.value = cur.copy(nameError = "Name must be 2–50 characters")
            return
        }
        val normalizedTag = AnimalDomainRules.normalizeTag(cur.tagNumber)
        if (!AnimalDomainRules.validateTagFormat(normalizedTag)) {
            _state.value = cur.copy(tagError = "Invalid tag format")
            return
        }

        viewModelScope.launch {
            _state.value = cur.copy(isSaving = true)
            val exclude = if (cur.isEditMode) cur.animalId else null
            if (normalizedTag != null) {
                val conflict = animalRepository.checkTagConflict(farmerId, normalizedTag, exclude)
                if (conflict !is TagConflict.None) {
                    _state.value = _state.value.copy(
                        isSaving = false,
                        tagConflict = conflict,
                        tagError = "Tag already exists"
                    )
                    return@launch
                }
            }

            if (animalRepository.isActiveNameTaken(farmerId, cur.name, exclude)) {
                _state.value = _state.value.copy(
                    isSaving = false,
                    nameError = "Active animal with this name already exists"
                )
                return@launch
            }

            val now = clockMs()
            val today = currentEpochDay()
            val cleanRepro = AnimalDomainRules.normalizeReproStatus(cur.sex, cur.reproStatus)
            val grandfathered = AnimalDomainRules.isGrandfathered(
                acquisitionType = cur.acquisitionType,
                purchaseDateEpochDay = cur.purchaseDateEpochDay,
                storedFlag = loadedExistingAnimal?.isGrandfatheredStored ?: false,
                currentEpochDay = today
            )

            val animal = Animal(
                animalId = cur.animalId,
                farmerId = farmerId,
                tagNumber = normalizedTag,
                previousTags = cur.previousTags,
                name = cur.name.trim(),
                species = cur.species,
                breed = cur.breed,
                sex = cur.sex,
                ageEstimatorMode = cur.ageEstimatorMode,
                dobEpochDay = cur.dobEpochDay,
                ageGroup = cur.ageGroup,
                lactationNumber = cur.lactationNumber,
                motherId = cur.motherId,
                fatherId = cur.fatherId,
                shedId = cur.shedId,
                reproStatus = cleanRepro,
                isQuarantined = cur.isQuarantined,
                withdrawalEndEpochDay = cur.withdrawalEndEpochDay,
                acquisitionType = cur.acquisitionType,
                purchaseDateEpochDay = cur.purchaseDateEpochDay,
                isGrandfatheredStored = grandfathered,
                photoPath = cur.photoPath,
                status = loadedExistingAnimal?.status ?: AnimalStatus.ACTIVE,
                createdAtEpochMs = loadedExistingAnimal?.createdAtEpochMs ?: now,
                updatedAtEpochMs = now
            )

            val saveRes = animalRepository.upsertAnimal(animal)
            if (saveRes.isSuccess) {
                debounceJob?.cancel()
                draftRepository.deleteDraft(farmerId, FORM_TYPE, targetEntityId)
                _state.value = _state.value.copy(
                    isSaving = false,
                    isDirty = false,
                    draftRestorable = false
                )
                _events.send(AnimalFormEvent.Saved(animal.animalId))
            } else {
                _state.value = _state.value.copy(isSaving = false)
                _events.send(AnimalFormEvent.Error(saveRes.exceptionOrNull()?.message ?: "Save failed"))
            }
        }
    }

    private fun encodeDraftJson(s: AnimalFormState): String = JSONObject().apply {
        put("mode", s.mode.name)
        put("name", s.name)
        put("tagNumber", s.tagNumber)
        put("species", s.species.name)
        put("breed", s.breed)
        put("sex", s.sex.name)
        put("ageEstimatorMode", s.ageEstimatorMode.name)
        put("ageGroup", s.ageGroup?.name ?: JSONObject.NULL)
        put("acquisitionType", s.acquisitionType.name)
        put("reproStatus", s.reproStatus?.name ?: JSONObject.NULL)
        put("isQuarantined", s.isQuarantined)
        put("notes", s.notes)
    }.toString()

    private fun decodeDraftJson(base: AnimalFormState, json: String): AnimalFormState {
        return runCatching {
            val obj = JSONObject(json)
            val species = if (base.speciesLocked) base.species else {
                Species.valueOf(obj.optString("species", base.species.name))
            }
            val breeds = AnimalDomainRules.breedsFor(species)
            val sex = Sex.valueOf(obj.optString("sex", base.sex.name))
            val rawRepro = obj.optString("reproStatus", "").takeIf { it.isNotBlank() && it != "null" }
                ?.let { ReproStatus.valueOf(it) }
            base.copy(
                mode = FormMode.valueOf(obj.optString("mode", base.mode.name)),
                name = obj.optString("name", base.name),
                tagNumber = obj.optString("tagNumber", base.tagNumber),
                species = species,
                availableBreeds = breeds,
                breed = obj.optString("breed", breeds.first()).let { if (it in breeds) it else breeds.first() },
                sex = sex,
                ageEstimatorMode = AgeEstimatorMode.valueOf(
                    obj.optString("ageEstimatorMode", base.ageEstimatorMode.name)
                ),
                ageGroup = obj.optString("ageGroup", "").takeIf { it.isNotBlank() && it != "null" }
                    ?.let { AgeGroup.valueOf(it) },
                acquisitionType = AcquisitionType.valueOf(
                    obj.optString("acquisitionType", base.acquisitionType.name)
                ),
                reproStatus = AnimalDomainRules.normalizeReproStatus(sex, rawRepro),
                isQuarantined = obj.optBoolean("isQuarantined", base.isQuarantined),
                notes = obj.optString("notes", base.notes)
            )
        }.getOrDefault(base)
    }

    companion object {
        const val FORM_TYPE = "ANIMAL_FORM"
        private const val DEBOUNCE_SAVE_MS = 1_000L
        private const val PERIODIC_SAVE_MS = 30_000L
        private const val SEVEN_DAYS_MS = 7L * 86_400_000L
    }
}
