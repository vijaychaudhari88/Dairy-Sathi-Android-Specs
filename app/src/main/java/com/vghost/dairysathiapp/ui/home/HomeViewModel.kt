package com.vghost.dairysathiapp.ui.home

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.vghost.dairysathiapp.data.local.DairySathiDatabase
import com.vghost.dairysathiapp.data.local.entity.FarmActivityEntity
import com.vghost.dairysathiapp.data.repository.RoomAnimalRepository
import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnAlert
import com.vghost.dairysathiapp.domain.model.DashboardLayoutCodec
import com.vghost.dairysathiapp.domain.model.DashboardSectionConfig
import com.vghost.dairysathiapp.domain.model.DashboardViewMode
import com.vghost.dairysathiapp.domain.model.DehorningEligibility
import com.vghost.dairysathiapp.domain.model.FarmerId
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.AlertPrioritySorter
import com.vghost.dairysathiapp.domain.rules.AnimalBreedingSnapshot
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.domain.rules.BreedingAlertEvaluator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HerdCensusSummary(
    val totalActive: Int = 0,
    val cows: Int = 0,
    val buffaloes: Int = 0,
    val females: Int = 0,
    val males: Int = 0,
    val dehorningEligibleCalves: Int = 0
)

data class ReproMatrixSummary(
    val inHeat: Int = 0,
    val bredAi: Int = 0,
    val pregnant: Int = 0,
    val dry: Int = 0,
    val milking: Int = 0
)

data class HomeState(
    val census: HerdCensusSummary = HerdCensusSummary(),
    val reproMatrix: ReproMatrixSummary = ReproMatrixSummary(),
    val alerts: List<BarnAlert> = emptyList(),
    val activities: List<FarmActivityEntity> = emptyList(),
    val isLoading: Boolean = true,
    val alert19Active: Boolean = false,
    val dashboardViewMode: DashboardViewMode = DashboardViewMode.STANDARD,
    val dashboardLayout: List<DashboardSectionConfig> = DashboardLayoutCodec.defaultLayout(),
    val showFertilityPct: Boolean = true,
    val showSpeciesIcons: Boolean = true,
    val dashboardAlertCount: Int = 6,
    val selectedEventEpochDay: Long? = null
)

class HomeViewModel(
    private val farmerId: FarmerId,
    private val animalRepository: RoomAnimalRepository,
    private val db: DairySathiDatabase,
    private val todayEpochDay: () -> Long = { LocalDate.now().toEpochDay() }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = mutableStateOf(HomeState())
    val state: State<HomeState> = _state

    init {
        scope.launch {
            animalRepository.observeAnimals(farmerId).collectLatest { all ->
                val active = all.filter { it.status == AnimalStatus.ACTIVE }
                val today = todayEpochDay()
                val census = buildCensus(active, today)
                val repro = buildReproMatrix(active)
                val alerts = buildAlerts(active, today)
                _state.value = _state.value.copy(
                    census = census,
                    reproMatrix = repro,
                    alerts = alerts,
                    isLoading = false
                )
            }
        }
        scope.launch {
            db.farmActivityDao().observeRecent(farmerId.value, 20).collectLatest { acts ->
                _state.value = _state.value.copy(activities = acts)
            }
        }
        scope.launch {
            db.preferencesDao().observe().collectLatest { prefs ->
                if (prefs != null) {
                    _state.value = _state.value.copy(
                        dashboardLayout = DashboardLayoutCodec.decode(prefs.dashboardLayoutJson),
                        dashboardViewMode = DashboardViewMode.fromPersisted(prefs.dashboardViewMode),
                        showFertilityPct = prefs.showFertilityPct,
                        showSpeciesIcons = prefs.showSpeciesIcons,
                        dashboardAlertCount = prefs.dashboardAlertCount.coerceIn(3, 10)
                    )
                }
            }
        }
    }

    fun selectEventDay(epochDay: Long) {
        _state.value = _state.value.copy(
            selectedEventEpochDay = if (_state.value.selectedEventEpochDay == epochDay) null else epochDay
        )
    }

    fun clearEventDayFilter() {
        _state.value = _state.value.copy(selectedEventEpochDay = null)
    }

    private fun buildCensus(active: List<Animal>, today: Long): HerdCensusSummary {
        var cows = 0
        var buffaloes = 0
        var females = 0
        var males = 0
        var dehorningCalves = 0
        for (a in active) {
            if (a.species == Species.COW) cows++ else buffaloes++
            if (a.sex == Sex.FEMALE) females++ else males++
            if (AnimalDomainRules.evaluateDehorningEligibility(a.species, a.dobEpochDay, today) == DehorningEligibility.ELIGIBLE) {
                dehorningCalves++
            }
        }
        return HerdCensusSummary(
            totalActive = active.size,
            cows = cows,
            buffaloes = buffaloes,
            females = females,
            males = males,
            dehorningEligibleCalves = dehorningCalves
        )
    }

    private fun buildReproMatrix(active: List<Animal>): ReproMatrixSummary {
        var inHeat = 0
        var bredAi = 0
        var pregnant = 0
        var dry = 0
        var milking = 0
        for (a in active) {
            if (a.sex != Sex.FEMALE) continue
            when (a.reproStatus) {
                ReproStatus.IN_HEAT -> inHeat++
                ReproStatus.BRED_AI -> bredAi++
                ReproStatus.PREGNANT -> pregnant++
                ReproStatus.DRY -> dry++
                ReproStatus.MILKING -> milking++
                ReproStatus.OPEN, ReproStatus.BARREN, null -> Unit
            }
        }
        return ReproMatrixSummary(
            inHeat = inHeat,
            bredAi = bredAi,
            pregnant = pregnant,
            dry = dry,
            milking = milking
        )
    }

    private suspend fun buildAlerts(active: List<Animal>, today: Long): List<BarnAlert> {
        val list = mutableListOf<BarnAlert>()
        for (a in active) {
            val label = AnimalDomainRules.formatDisplayLabel(a.name, a.tagNumber)
            when {
                a.isQuarantined -> list.add(
                    BarnAlert(
                        alertId = "quar_${a.animalId.value}",
                        animalId = a.animalId,
                        animalName = label,
                        severity = AlertSeverity.RED,
                        dueOrExpiryEpochDay = today,
                        messageKey = "Quarantined — Sale/Transfer Locked"
                    )
                )
                AnimalDomainRules.isUnderActiveWithdrawal(a.withdrawalEndEpochDay, today) -> list.add(
                    BarnAlert(
                        alertId = "wd_${a.animalId.value}",
                        animalId = a.animalId,
                        animalName = label,
                        severity = AlertSeverity.RED,
                        dueOrExpiryEpochDay = a.withdrawalEndEpochDay ?: today,
                        messageKey = "Milk Withdrawal Active"
                    )
                )
                AnimalDomainRules.evaluateDehorningEligibility(a.species, a.dobEpochDay, today) == DehorningEligibility.ELIGIBLE -> list.add(
                    BarnAlert(
                        alertId = "deh_${a.animalId.value}",
                        animalId = a.animalId,
                        animalName = label,
                        severity = AlertSeverity.ORANGE,
                        dueOrExpiryEpochDay = (a.dobEpochDay ?: today) + 30L,
                        messageKey = "Dehorning Eligible (<30d Calf)"
                    )
                )
                a.sex == Sex.FEMALE && a.reproStatus == ReproStatus.IN_HEAT -> list.add(
                    BarnAlert(
                        alertId = "heat_${a.animalId.value}",
                        animalId = a.animalId,
                        animalName = label,
                        severity = AlertSeverity.YELLOW,
                        dueOrExpiryEpochDay = today,
                        messageKey = "In Heat (વેતર)"
                    )
                )
            }
            if (a.sex == Sex.FEMALE) {
                val aiList = db.aiRecordDao().getForAnimal(a.animalId.value)
                val latestAi = aiList.firstOrNull()
                val snapshot = AnimalBreedingSnapshot(
                    animalId = a.animalId,
                    animalName = label,
                    species = a.species,
                    sex = a.sex,
                    lastCalvingEpochDay = null,
                    lastHeatEpochDay = null,
                    lastAiEpochDay = latestAi?.aiDateEpochDay,
                    consecutiveAiFailures = 0,
                    lactationNumber = 1,
                    status = a.status,
                    expectedCalvingEpochDay = null,
                    dryTargetEpochDay = null
                )
                list.addAll(BreedingAlertEvaluator.evaluateAnimalAlerts(snapshot, today))
            }
        }
        return list.sortedWith(AlertPrioritySorter)
    }

    fun close() {
        scope.cancel()
    }
}
