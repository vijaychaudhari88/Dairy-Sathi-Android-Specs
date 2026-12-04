package com.vghost.dairysathiapp.ui.animals

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vghost.dairysathiapp.data.local.entity.ShedEntity
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.data.repository.RoomShedRepository
import com.vghost.dairysathiapp.domain.model.AgeGroup
import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.ShedId
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import java.time.LocalDate
import kotlinx.coroutines.launch

enum class AnimalTab {
    ALL_ACTIVE,
    MILKING,
    DRY_PREGNANT,
    CALVES_YOUNG,
    ARCHIVED
}

@Immutable
data class AnimalListFilter(
    val species: Species? = null,
    val shedId: ShedId? = null,
    val quarantinedOnly: Boolean = false,
    val withdrawalOnly: Boolean = false
)

@Immutable
data class AnimalListItem(
    val animal: Animal,
    val alertSeverity: AlertSeverity?,
    val isUnderWithdrawal: Boolean
)

@Immutable
data class AnimalListState(
    val selectedTab: AnimalTab = AnimalTab.ALL_ACTIVE,
    val filter: AnimalListFilter = AnimalListFilter(),
    val availableSheds: List<ShedEntity> = emptyList(),
    val items: List<AnimalListItem> = emptyList()
)

sealed interface AnimalListAction {
    data class SelectTab(val tab: AnimalTab) : AnimalListAction
    data class ToggleSpecies(val species: Species) : AnimalListAction
    data class SelectShed(val shedId: ShedId?) : AnimalListAction
    data object ToggleQuarantined : AnimalListAction
    data object ToggleWithdrawal : AnimalListAction
}

class AnimalListViewModel(
    private val farmerId: FarmerId,
    private val animalRepository: RoomAnimalRepository,
    private val shedRepository: RoomShedRepository? = null,
    private val currentEpochDay: () -> Long = { LocalDate.now().toEpochDay() }
) : ViewModel() {

    private val _state = mutableStateOf(AnimalListState())
    val state: State<AnimalListState> = _state

    private var allAnimals: List<Animal> = emptyList()

    init {
        viewModelScope.launch {
            animalRepository.observeAnimals(farmerId).collect { animals ->
                allAnimals = animals
                recompute()
            }
        }
        shedRepository?.let { repo ->
            viewModelScope.launch {
                repo.observeSheds(farmerId).collect { sheds ->
                    _state.value = _state.value.copy(availableSheds = sheds)
                }
            }
        }
    }

    fun onAction(action: AnimalListAction) {
        val cur = _state.value
        val next = when (action) {
            is AnimalListAction.SelectTab -> cur.copy(selectedTab = action.tab)
            is AnimalListAction.ToggleSpecies -> cur.copy(
                filter = cur.filter.copy(
                    species = if (cur.filter.species == action.species) null else action.species
                )
            )
            is AnimalListAction.SelectShed -> cur.copy(
                filter = cur.filter.copy(
                    shedId = if (cur.filter.shedId == action.shedId) null else action.shedId
                )
            )
            AnimalListAction.ToggleQuarantined -> cur.copy(
                filter = cur.filter.copy(quarantinedOnly = !cur.filter.quarantinedOnly)
            )
            AnimalListAction.ToggleWithdrawal -> cur.copy(
                filter = cur.filter.copy(withdrawalOnly = !cur.filter.withdrawalOnly)
            )
        }
        _state.value = next
        recompute()
    }

    private fun recompute() {
        val cur = _state.value
        val today = currentEpochDay()
        val filtered = allAnimals
            .filter { animal -> matchesTab(animal, cur.selectedTab, today) }
            .filter { animal -> matchesFilter(animal, cur.filter, today) }
            .map { animal ->
                val underWithdrawal = AnimalDomainRules.isUnderActiveWithdrawal(animal.withdrawalEndEpochDay, today)
                val severity = deriveAlertSeverity(animal, underWithdrawal)
                AnimalListItem(
                    animal = animal,
                    alertSeverity = severity,
                    isUnderWithdrawal = underWithdrawal
                )
            }
            .sortedWith(
                compareBy<AnimalListItem> { it.alertSeverity?.rank ?: Int.MAX_VALUE }
                    .thenBy { it.animal.name.lowercase() }
                    .thenBy { it.animal.animalId.value }
            )
        _state.value = cur.copy(items = filtered)
    }

    private fun matchesTab(animal: Animal, tab: AnimalTab, today: Long): Boolean = when (tab) {
        AnimalTab.ALL_ACTIVE -> animal.status == AnimalStatus.ACTIVE
        AnimalTab.MILKING -> animal.status == AnimalStatus.ACTIVE && animal.reproStatus == ReproStatus.MILKING
        AnimalTab.DRY_PREGNANT -> animal.status == AnimalStatus.ACTIVE &&
            (animal.reproStatus == ReproStatus.DRY || animal.reproStatus == ReproStatus.PREGNANT)
        AnimalTab.CALVES_YOUNG -> animal.status == AnimalStatus.ACTIVE && (
            animal.ageGroup == AgeGroup.CALF ||
                animal.ageGroup == AgeGroup.HEIFER ||
                (animal.dobEpochDay != null && (today - animal.dobEpochDay) in 0L until 365L)
            )
        AnimalTab.ARCHIVED -> animal.status == AnimalStatus.ARCHIVED
    }

    private fun matchesFilter(animal: Animal, filter: AnimalListFilter, today: Long): Boolean {
        if (filter.species != null && animal.species != filter.species) return false
        if (filter.shedId != null && animal.shedId != filter.shedId) return false
        if (filter.quarantinedOnly && !animal.isQuarantined) return false
        if (filter.withdrawalOnly && !AnimalDomainRules.isUnderActiveWithdrawal(animal.withdrawalEndEpochDay, today)) {
            return false
        }
        return true
    }

    private fun deriveAlertSeverity(animal: Animal, underWithdrawal: Boolean): AlertSeverity? = when {
        animal.isQuarantined || underWithdrawal -> AlertSeverity.RED
        animal.reproStatus == ReproStatus.IN_HEAT || animal.reproStatus == ReproStatus.PREGNANT -> AlertSeverity.ORANGE
        animal.tagNumber == null -> AlertSeverity.YELLOW
        else -> null
    }
}
