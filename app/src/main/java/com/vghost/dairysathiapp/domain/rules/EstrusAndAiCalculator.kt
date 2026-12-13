package com.vghost.dairysathiapp.domain.rules

import com.vghost.dairysathiapp.domain.model.AiWindowZone
import com.vghost.dairysathiapp.domain.model.CycleRegularity
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.PendingAiAction
import com.vghost.dairysathiapp.domain.model.Species

/** Pure-Kotlin estrus / AI engine. Zero Android imports. */
object EstrusAndAiCalculator {

    private const val MIN_VALID_INTERVAL_DAYS = 10
    private const val MAX_VALID_INTERVAL_DAYS = 45
    private const val SPLIT_SERVICE_HOURS = 36L
    private const val COW_AUTO_FAIL_DAYS = 18L
    private const val BUFFALO_AUTO_FAIL_DAYS = 20L
    private const val COW_COLD_START_DAYS = 21L
    private const val BUFFALO_COLD_START_DAYS = 22L
    private const val SERVICE_START_HOUR = 7
    private const val SERVICE_END_HOUR = 19

    /** Symptom auto-escalation & Silent heat mapping. */
    fun normalizeSymptomsAndIntensity(
        symptoms: Set<String>,
        requested: HeatIntensity
    ): Pair<Set<String>, HeatIntensity> {
        val normalized = symptoms.toMutableSet()
        var intensity = requested
        if (requested == HeatIntensity.SILENT) {
            normalized += "Reduced milk"
            normalized += "Slight restlessness"
        } else if (normalized.contains("Standing Heat") &&
                   normalized.contains("Mucus Discharge") &&
                   (requested == HeatIntensity.WEAK || requested == HeatIntensity.NOT_SPECIFIED)) {
            intensity = HeatIntensity.STRONG
        }
        return normalized to intensity
    }

    fun classifyCycleInterval(deltaDays: Int): CycleRegularity = when {
        deltaDays < MIN_VALID_INTERVAL_DAYS -> CycleRegularity.SHORT_CYCLE      // split-heat outlier
        deltaDays in 10..17 -> CycleRegularity.SHORT_CYCLE                    // cystic / short cycle
        deltaDays in 18..24 -> CycleRegularity.REGULAR
        deltaDays in 25..MAX_VALID_INTERVAL_DAYS -> CycleRegularity.LONG_CYCLE
        else -> CycleRegularity.IRREGULAR                                     // missed-cycle outlier (>45d)
    }

    data class HeatPrediction(
        val predictedCycleDays: Int,
        val basisIntervals: Int,
        val confidenceWindowDays: Int,
        val coldStart: Boolean
    )

    fun predictNextHeatEpochDay(
        species: Species,
        heatsDesc: List<HeatSnapshot>
    ): HeatPrediction {
        val validIntervals = mutableListOf<Pair<Int, Double>>() // (intervalDays, weight)
        val size = heatsDesc.size
        for (i in 0 until size - 1) {
            val intervalDays = kotlin.math.abs(heatsDesc[i].epochDay - heatsDesc[i + 1].epochDay).toInt()
            if (intervalDays in MIN_VALID_INTERVAL_DAYS..MAX_VALID_INTERVAL_DAYS) {
                validIntervals.add(intervalDays to heatsDesc[i].intensity.wmaWeight)
            }
        }

        val lastHeat = heatsDesc.lastOrNull() // most recent heat chronologically
        val silent = lastHeat?.intensity == HeatIntensity.SILENT

        if (validIntervals.isEmpty()) {
            val default = if (species == Species.COW) COW_COLD_START_DAYS else BUFFALO_COLD_START_DAYS
            return HeatPrediction(
                predictedCycleDays = default.toInt(),
                basisIntervals = 0,
                confidenceWindowDays = if (silent) 4 else 3,
                coldStart = true
            )
        }

        val take = validIntervals.take(5)
        val weightedSum = take.sumOfDouble { it.first * it.second }
        val weightSum = take.sumOfDouble { it.second }
        val predictedCycleDays = kotlin.math.round(weightedSum / weightSum).toInt()

        return HeatPrediction(
            predictedCycleDays = predictedCycleDays,
            basisIntervals = take.size,
            confidenceWindowDays = if (silent) 4 else 3,
            coldStart = false
        )
    }

    private fun Iterable<Pair<Int, Double>>.sumOfDouble(selector: (Pair<Int, Double>) -> Double): Double =
        fold(0.0) { acc, p -> acc + selector(p) }

    data class AiWindowResult(
        val zone: AiWindowZone,
        val nightWarning: Boolean
    )

    /**
     * Traffic-light optimal AI window. `heatUtcMs` is heat onset at day start plus the
     * elapsed hours (caller passes onset + N hours). Hours post heat derived from the
     * time-of-day offset, allowing values >= 24h. Zero Android imports.
     */
    fun evaluateNightAwareAiWindow(
        heatUtcMs: Long,
        serviceStartHour: Int = SERVICE_START_HOUR,
        serviceEndHour: Int = SERVICE_END_HOUR
    ): AiWindowResult {
        val msPerDay = 86_400_000L
        val msPerHour = 3_600_000L
        val dayStart = (heatUtcMs / msPerDay) * msPerDay
        val hoursPostHeat = ((heatUtcMs - dayStart) / msPerHour).toInt()
        return evaluateNightAwareAiWindowByHours(hoursPostHeat, serviceStartHour, serviceEndHour)
    }

    /** Evaluate by whole hours post heat (used by callers that know elapsed hours). */
    fun evaluateNightAwareAiWindowByHours(
        hoursPostHeat: Int,
        serviceStartHour: Int = SERVICE_START_HOUR,
        serviceEndHour: Int = SERVICE_END_HOUR
    ): AiWindowResult {
        val zone = when {
            hoursPostHeat in 12..18 -> AiWindowZone.GREEN
            hoursPostHeat in 0 until 12 || hoursPostHeat in 18 until 24 -> AiWindowZone.YELLOW
            else -> AiWindowZone.RED // >24h or negative
        }
        val serviceHour = hoursPostHeat % 24
        val nightWarning = serviceHour < serviceStartHour || serviceHour >= serviceEndHour
        return AiWindowResult(zone, nightWarning)
    }

    data class ProxyHeatTarget(
        val proxyUtcMs: Long,
        val clamped: Boolean
    )

    /** AI - 12h, clamped backward to 19:00 on D-1 if outside 07:00-19:00; never forward past AI timestamp. */
    fun computeBackwardProxyHeat(aiUtcMs: Long): ProxyHeatTarget {
        val msPerDay = 86_400_000L
        val msPerHour = 3_600_000L
        val serviceStartMs = SERVICE_START_HOUR * msPerHour
        val serviceEndMs = SERVICE_END_HOUR * msPerHour

        val proxy = aiUtcMs - 12L * msPerHour
        val proxyDayStart = (proxy / msPerDay) * msPerDay
        val proxyTimeOfDay = proxy - proxyDayStart

        var clamped = false
        var result = proxy
        if (proxyTimeOfDay < serviceStartMs || proxyTimeOfDay >= serviceEndMs) {
            // clamp backward to 19:00 on D-1
            result = proxyDayStart - msPerDay + serviceEndMs
            clamped = true
        }
        // Never forward past AI timestamp (proxy is -12h so always behind; guard anyway)
        if (result > aiUtcMs) {
            result = aiUtcMs
            clamped = true
        }
        return ProxyHeatTarget(result, clamped)
    }

    data class PendingAiResolution(
        val action: PendingAiAction,
        val repeatBreeder: Boolean
    )

    fun evaluatePendingAiConflict(
        species: Species,
        pendingAiUtcMs: Long,
        newEventUtcMs: Long,
        isNewHeat: Boolean
    ): PendingAiResolution {
        val deltaHours = (newEventUtcMs - pendingAiUtcMs) / 3_600_000L
        val deltaDays = (newEventUtcMs - pendingAiUtcMs) / 86_400_000L

        val action = when {
            deltaHours < SPLIT_SERVICE_HOURS -> PendingAiAction.SPLIT_SERVICE_MERGE
            deltaDays < autoFailThresholdDays(species) -> PendingAiAction.PROMPT_AUTO_FAIL // 36h..threshold
            else -> PendingAiAction.AUTO_FAIL_CASCADE                                        // >= threshold
        }
        return PendingAiResolution(action, repeatBreeder = false)
    }

    private fun autoFailThresholdDays(species: Species): Long =
        if (species == Species.COW) COW_AUTO_FAIL_DAYS else BUFFALO_AUTO_FAIL_DAYS
}

/** Heat record snapshot shared by breeding calculators. */
data class HeatSnapshot(
    val epochDay: Long,
    val intensity: HeatIntensity,
    val autoGenerated: Boolean = false
)
