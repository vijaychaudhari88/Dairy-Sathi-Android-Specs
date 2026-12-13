package com.vghost.dairysathiapp.domain.rules

import com.vghost.dairysathiapp.domain.model.CalfBirthStatus
import com.vghost.dairysathiapp.domain.model.Species

/** Pure-Kotlin calving date & outcome validator. Zero Android imports. */
object CalvingDomainValidator {

    private const val MIN_INTERCALVING_DAYS = 240
    private const val COW_ABORTION_DAYS = 250
    private const val COW_ALLOWED_MAX_DAYS = 320
    private const val COW_STRICT_NORMAL_MAX_DAYS = 300
    private const val BUFFALO_ABORTION_DAYS = 270
    private const val BUFFALO_ALLOWED_MAX_DAYS = 350
    private const val BUFFALO_STRICT_NORMAL_MAX_DAYS = 330
    private const val ABORTION_EARLIEST_REBREED_COW_DAYS = 45
    private const val ABORTION_EARLIEST_REBREED_BUFFALO_DAYS = 60

    enum class CalvingDateRoute { NORMAL, CATEGORY_B_CONFIRMATION, ABORTION_ONLY }

    data class CalvingDateDecision(
        val allowed: Boolean,
        val requiresCategoryB: Boolean,
        val route: CalvingDateRoute
    )

    fun validateCalvingDates(
        species: Species,
        calvingEpochDay: Long,
        aiEpochDay: Long?,
        lastCalvingEpochDay: Long?,
        todayEpochDay: Long
    ): CalvingDateDecision {
        // Future calving date hard-blocked
        if (calvingEpochDay > todayEpochDay) {
            return CalvingDateDecision(false, false, CalvingDateRoute.ABORTION_ONLY)
        }

        // Inter-calving guard: must be >= 240d since last calving
        lastCalvingEpochDay?.let { last ->
            if (calvingEpochDay - last < MIN_INTERCALVING_DAYS) {
                return CalvingDateDecision(false, false, CalvingDateRoute.ABORTION_ONLY)
            }
        }

        val minViable = species.minViableGestationDays
        val allowedMax = if (species == Species.COW) COW_ALLOWED_MAX_DAYS else BUFFALO_ALLOWED_MAX_DAYS
        val strictNormalMax = if (species == Species.COW) COW_STRICT_NORMAL_MAX_DAYS else BUFFALO_STRICT_NORMAL_MAX_DAYS

        val daysSinceAi = aiEpochDay?.let { calvingEpochDay - it }

        val linkedAiAllowed = daysSinceAi != null &&
            daysSinceAi in minViable..allowedMax

        val requiresCategoryB = daysSinceAi != null &&
            daysSinceAi > strictNormalMax && daysSinceAi <= allowedMax

        val allowed = if (daysSinceAi == null) true else linkedAiAllowed

        val route = when {
            !allowed -> CalvingDateRoute.ABORTION_ONLY
            requiresCategoryB -> CalvingDateRoute.CATEGORY_B_CONFIRMATION
            else -> CalvingDateRoute.NORMAL
        }

        return CalvingDateDecision(allowed, requiresCategoryB, route)
    }

    data class CalvingOutcomeDecision(
        val createsCalvingRecord: Boolean,
        val incrementsLactation: Boolean,
        val heiferToAdult: Boolean,
        val skipLactationIncrement: Boolean,
        val earliestRebreedDays: Int
    )

    fun evaluateOutcome(
        species: Species,
        gestationDays: Int?,
        calfStatuses: List<CalfBirthStatus>,
        hasUterineProlapse: Boolean
    ): CalvingOutcomeDecision {
        val isAbortion = gestationDays != null && gestationDays < species.minViableGestationDays
        val hasStillbirth = calfStatuses.any { it == CalfBirthStatus.STILLBORN }
        val skipLactation = hasStillbirth && hasUterineProlapse

        val createsCalvingRecord = !isAbortion
        val incrementsLactation = createsCalvingRecord && !skipLactation
        val heiferToAdult = incrementsLactation  // lactation increment -> heifer to adult

        val earliestRebreedDays = if (isAbortion) {
            if (species == Species.COW) ABORTION_EARLIEST_REBREED_COW_DAYS
            else ABORTION_EARLIEST_REBREED_BUFFALO_DAYS
        } else 0

        return CalvingOutcomeDecision(
            createsCalvingRecord,
            incrementsLactation,
            heiferToAdult,
            skipLactation,
            earliestRebreedDays
        )
    }

    fun buildNewbornCalfName(motherName: String, nextLactationNumber: Int): String =
        "${motherName.trim()}-C$nextLactationNumber"

    fun validateTwinTags(tag1: String, tag2: String): Boolean =
        tag1.isNotBlank() && tag2.isNotBlank() && tag1 != tag2
}
