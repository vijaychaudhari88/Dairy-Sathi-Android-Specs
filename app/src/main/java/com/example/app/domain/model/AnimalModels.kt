package com.example.app.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Canonical biological constants from Dairy Sathi domain rules.
 */
object BiologicalConstants {
    const val CATTLE_GESTATION_DAYS = 280
    const val CATTLE_MIN_VIABLE_GESTATION_DAYS = 250

    const val BUFFALO_GESTATION_DAYS = 310
    const val BUFFALO_MIN_VIABLE_GESTATION_DAYS = 270

    const val CATTLE_DEHORNING_MAX_AGE_DAYS = 30
}

/**
 * Supported dairy species with deterministic gestation parameters.
 */
enum class Species(
    val gestationDays: Int,
    val minViableGestationDays: Int,
) {
    CATTLE(
        gestationDays = BiologicalConstants.CATTLE_GESTATION_DAYS,
        minViableGestationDays = BiologicalConstants.CATTLE_MIN_VIABLE_GESTATION_DAYS,
    ),
    BUFFALO(
        gestationDays = BiologicalConstants.BUFFALO_GESTATION_DAYS,
        minViableGestationDays = BiologicalConstants.BUFFALO_MIN_VIABLE_GESTATION_DAYS,
    );

    /**
     * Calculates expected calving date from the recorded breeding/AI date.
     */
    fun expectedCalvingDate(breedingDate: LocalDate): LocalDate =
        breedingDate.plusDays(gestationDays.toLong())

    /**
     * Returns true if the elapsed days between breeding and calving meet the
     * species-specific minimum viable gestation threshold.
     */
    fun isViableGestation(breedingDate: LocalDate, calvingDate: LocalDate): Boolean {
        val elapsedDays = ChronoUnit.DAYS.between(breedingDate, calvingDate)
        return elapsedDays >= minViableGestationDays
    }
}

/**
 * Animal biological sex used for hard female-only breeding and milking safety locks.
 */
enum class Sex {
    FEMALE,
    MALE,
}
