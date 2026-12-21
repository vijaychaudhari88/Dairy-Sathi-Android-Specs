package com.vghost.dairysathiapp.ui.trash

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vghost.dairysathiapp.data.backup.BackupExportFormat
import com.vghost.dairysathiapp.data.backup.LocalBackupManager
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AgeEstimatorMode
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalId
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.RestoreResult
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.model.Species
import kotlin.math.ceil
import kotlinx.coroutines.launch

@Immutable
data class TrashedAnimalItem(
    val animal: Animal,
    val deletionId: String?,
    val deletedAtEpochMs: Long,
    val purgeAfterEpochMs: Long,
    val remainingDays: Int
)

@Immutable
data class PendingRestoreCollision(
    val animalId: AnimalId,
    val conflictingName: String,
    val suggestedName: String
)

@Immutable
data class TrashState(
    val items: List<TrashedAnimalItem> = emptyList(),
    val pendingRestoreCollision: PendingRestoreCollision? = null,
    val pendingPermanentDelete: TrashedAnimalItem? = null,
    val deleteConfirmInput: String = "",
    val canConfirmPermanentDelete: Boolean = false,
    val isProcessing: Boolean = false
)

sealed interface TrashAction {
    data object Refresh : TrashAction
    data class RequestRestore(val animalId: AnimalId) : TrashAction
    data class ConfirmRestoreWithName(val animalId: AnimalId, val newName: String) : TrashAction
    data object DismissRestoreCollision : TrashAction
    data class RequestPermanentDelete(val item: TrashedAnimalItem) : TrashAction
    data class UpdateDeleteConfirmInput(val input: String) : TrashAction
    data object ConfirmPermanentDelete : TrashAction
    data object DismissPermanentDelete : TrashAction
}

class TrashViewModel(
    private val farmerId: FarmerId,
    private val db: DairySathiDatabase,
    private val animalRepository: RoomAnimalRepository,
    private val backupManager: LocalBackupManager,
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _state = mutableStateOf(TrashState())
    val state: State<TrashState> = _state

    init {
        refresh()
    }

    fun onAction(action: TrashAction) {
        when (action) {
            TrashAction.Refresh -> refresh()
            is TrashAction.RequestRestore -> requestRestore(action.animalId, overrideName = null)
            is TrashAction.ConfirmRestoreWithName -> requestRestore(action.animalId, overrideName = action.newName)
            TrashAction.DismissRestoreCollision -> {
                _state.value = _state.value.copy(pendingRestoreCollision = null)
            }
            is TrashAction.RequestPermanentDelete -> {
                _state.value = _state.value.copy(
                    pendingPermanentDelete = action.item,
                    deleteConfirmInput = "",
                    canConfirmPermanentDelete = false
                )
            }
            is TrashAction.UpdateDeleteConfirmInput -> {
                val target = _state.value.pendingPermanentDelete
                val matchesDelete = action.input == "DELETE"
                val matchesTag = target?.animal?.tagNumber != null && action.input == target.animal.tagNumber
                _state.value = _state.value.copy(
                    deleteConfirmInput = action.input,
                    canConfirmPermanentDelete = matchesDelete || matchesTag
                )
            }
            TrashAction.ConfirmPermanentDelete -> confirmPermanentDelete()
            TrashAction.DismissPermanentDelete -> {
                _state.value = _state.value.copy(
                    pendingPermanentDelete = null,
                    deleteConfirmInput = "",
                    canConfirmPermanentDelete = false
                )
            }
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            val now = clockMs()
            val trashed = db.animalDao().getTrashedForFarmer(farmerId.value)
            val metaByEntity = db.deletionMetadataDao()
                .getPendingForFarmer(farmerId.value)
                .filter { it.entityType == "ANIMAL" }
                .associateBy { it.entityId }

            val items = trashed.map { entity ->
                val meta = metaByEntity[entity.animalId]
                val deletedAt = meta?.deletedAt ?: entity.updatedAt
                val purgeAfter = meta?.purgeAfter ?: (deletedAt + THIRTY_DAYS_MS)
                val remaining = ceil((purgeAfter - now).coerceAtLeast(0L).toDouble() / DAY_MS.toDouble()).toInt()
                TrashedAnimalItem(
                    animal = Animal(
                        animalId = AnimalId(entity.animalId),
                        farmerId = FarmerId(entity.farmerId),
                        tagNumber = entity.tagNumber,
                        previousTags = emptyList(),
                        name = entity.name,
                        species = Species.valueOf(entity.species),
                        breed = entity.breed,
                        sex = Sex.valueOf(entity.sex),
                        ageEstimatorMode = AgeEstimatorMode.valueOf(entity.ageEstimatorMode),
                        dobEpochDay = entity.dobEpochDay,
                        ageGroup = entity.ageGroup?.let { AgeGroup.valueOf(it) },
                        lactationNumber = entity.lactationNumber,
                        motherId = entity.motherId?.let(::AnimalId),
                        fatherId = entity.fatherId?.let(::AnimalId),
                        shedId = entity.shedId?.let(::ShedId),
                        reproStatus = entity.reproStatus?.let { ReproStatus.valueOf(it) },
                        isQuarantined = entity.isQuarantined,
                        withdrawalEndEpochDay = entity.withdrawalEndEpochDay,
                        acquisitionType = AcquisitionType.valueOf(entity.acquisitionType),
                        purchaseDateEpochDay = entity.purchaseDateEpochDay,
                        isGrandfatheredStored = entity.isGrandfathered,
                        photoPath = entity.photoPath,
                        status = AnimalStatus.valueOf(entity.status),
                        createdAtEpochMs = entity.createdAt,
                        updatedAtEpochMs = entity.updatedAt
                    ),
                    deletionId = meta?.deletionId,
                    deletedAtEpochMs = deletedAt,
                    purgeAfterEpochMs = purgeAfter,
                    remainingDays = remaining
                )
            }
            _state.value = _state.value.copy(items = items)
        }
    }

    private fun requestRestore(animalId: AnimalId, overrideName: String?) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true)
            when (val res = animalRepository.restoreFromTrash(farmerId, animalId, overrideName)) {
                RestoreResult.Restored -> {
                    _state.value = _state.value.copy(
                        isProcessing = false,
                        pendingRestoreCollision = null
                    )
                    refresh()
                }
                is RestoreResult.NameCollision -> {
                    _state.value = _state.value.copy(
                        isProcessing = false,
                        pendingRestoreCollision = PendingRestoreCollision(
                            animalId = animalId,
                            conflictingName = res.conflictingName,
                            suggestedName = res.suggestedName
                        )
                    )
                }
            }
        }
    }

    private fun confirmPermanentDelete() {
        val target = _state.value.pendingPermanentDelete ?: return
        if (!_state.value.canConfirmPermanentDelete) return
        viewModelScope.launch {
            _state.value = _state.value.copy(isProcessing = true)
            val backupRes = backupManager.exportBackup(
                farmerId = farmerId.value,
                backupType = LocalBackupManager.TYPE_PRE_ACTION,
                format = BackupExportFormat.JSON
            )
            if (backupRes.isSuccess) {
                animalRepository.permanentlyDeleteAnimal(target.animal.animalId, target.deletionId)
            }
            _state.value = _state.value.copy(
                isProcessing = false,
                pendingPermanentDelete = null,
                deleteConfirmInput = "",
                canConfirmPermanentDelete = false
            )
            refresh()
        }
    }

    companion object {
        private const val DAY_MS = 86_400_000L
        private const val THIRTY_DAYS_MS = 30L * DAY_MS
    }
}
