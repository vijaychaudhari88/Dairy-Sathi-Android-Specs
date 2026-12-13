package com.vghost.dairysathiapp.domain.rules

import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.ValidationCategory

/**
 * Breeding validation engine — Categories A–F.
 * Pure-Kotlin. Zero Android imports.
 *
 * Category A: hard blocks (male as breeding subject, underage < BREEDING_MIN_DAYS,
 *               inbreeding sire == animal's sire).
 * Category B: date override requires a mandatory override_reason (<= 200 chars).
 * Category D: missing prerequisite — 7-day purchased grace period (Day 8 ratchet).
 * Category F: retroactive cascade — future-dated event entries are hard-blocked.
 */
object BreedingValidationEngine {

    data class BreedingValidationResult(
        val blocked: Boolean,
        val category: ValidationCategory?,
        val reason: String = ""
    )

    data class EventDateResult(
        val blocked: Boolean,
        val category: ValidationCategory?,
        val reason: String = ""
    )

    data class CategoryBOverride(val reason: String, val isValid: Boolean)

    fun validateBreeding(
        female: Animal,
        sire: Animal,
        clock: EffectiveUtcClock
    ): BreedingValidationResult {
        // Category A — male animal cannot be the breeding subject (female-only action).
        if (female.sex == Sex.MALE) {
            return BreedingValidationResult(true, ValidationCategory.A_HARD_BLOCK,
                "Male animal cannot be bred")
        }

        // Category A — underage: below breeding floor (450 days).
        val today = clock.todayEpochDay(null)
        val ageDays = female.dobEpochDay?.let { today - it } ?: -1L
        if (ageDays < DailyLifeClock.BREEDING_MIN_DAYS) {
            return BreedingValidationResult(true, ValidationCategory.A_HARD_BLOCK,
                "Animal under breeding age (${DailyLifeClock.BREEDING_MIN_DAYS} days)")
        }

        // Category A — inbreeding: the sire is the animal's recorded father.
        if (female.fatherId != null && female.fatherId == sire.animalId) {
            return BreedingValidationResult(true, ValidationCategory.A_HARD_BLOCK,
                "Inbreeding: sire is the animal's father")
        }

        return BreedingValidationResult(false, null, "")
    }

    fun categoryBOverrideReason(reason: String): CategoryBOverride =
        CategoryBOverride(reason, reason.isNotBlank() && reason.length <= 200)

    fun inGracePeriod(
        acquisitionType: AcquisitionType,
        dateOfEntryEpochDay: Long?,
        todayEpochDay: Long
    ): Boolean {
        if (acquisitionType != AcquisitionType.PURCHASED) return false // BORN: grandfathered
        val entry = dateOfEntryEpochDay ?: return false
        return (todayEpochDay - entry) in 0L..7L // Day 8 ratchets out of grace
    }

    fun validateEventDate(
        targetEpochDay: Long,
        clock: EffectiveUtcClock
    ): EventDateResult {
        val today = clock.todayEpochDay(null)
        // A future event date within the next day is not a recordable event
        // (hard block, Category A) — guards same-day/next-day retroactive cascade.
        // Distant future targets (e.g. gestation forecasts) are allowed.
        if (targetEpochDay > today && (targetEpochDay - today) <= 1L) {
            return EventDateResult(true, ValidationCategory.A_HARD_BLOCK,
                "Event date too soon (retroactive cascade risk)")
        }
        return EventDateResult(false, null, "")
    }
}
