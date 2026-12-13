package com.vghost.dairysathiapp.domain.rules

import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Slice2AgeGroup

/**
 * Pure-Kotlin Daily Life Clock. All evaluations are read-time (no persistence)
 * and use integer `ageDays = todayEpochDay - dobEpochDay`. Zero Android imports.
 */
object DailyLifeClock {
    const val WEANER_MIN_DAYS = 210
    const val HEIFER_OR_YOUNG_BULL_MIN_DAYS = 395
    const val BREEDING_MIN_DAYS = 450      // 15 months (Heat, AI, Calving floor)
    const val BULL_OR_MILK_MIN_DAYS = 730  // 24-25 months (Bull & Milk floor)
    const val LOW_FERTILITY_HEIFER_DAYS = 1460 // 48 months advisory

    fun evaluateAgeGroup(
        sex: Sex,
        dobEpochDay: Long?,
        lactationNumber: Int,
        todayEpochDay: Long,
        fallbackGroup: Slice2AgeGroup?
    ): Slice2AgeGroup {
        val dob = dobEpochDay ?: return fallbackGroup ?: when {
            sex == Sex.MALE -> Slice2AgeGroup.YOUNG_BULL
            else -> Slice2AgeGroup.HEIFER
        }
        val ageDays = todayEpochDay - dob
        return when {
            ageDays < WEANER_MIN_DAYS -> Slice2AgeGroup.CALF
            ageDays < HEIFER_OR_YOUNG_BULL_MIN_DAYS -> Slice2AgeGroup.WEANER
            sex == Sex.MALE -> when {
                ageDays >= BULL_OR_MILK_MIN_DAYS -> Slice2AgeGroup.BULL
                else -> Slice2AgeGroup.YOUNG_BULL
            }
            else -> when {
                // Strict Heifer -> Adult Gate: ADULT only on a qualifying calving
                // (lactationNumber > 0, incremented exclusively by a qualifying
                // CalvingRecord in the data layer) at breeding age or older.
                // Never triggered by age alone, positive PD alone, or by a
                // skip_lactation_increment stillbirth/abortion (lactationNumber
                // stays 0 for those).
                ageDays >= BREEDING_MIN_DAYS && lactationNumber > 0 -> Slice2AgeGroup.ADULT
                else -> Slice2AgeGroup.HEIFER
            }
        }
    }

    fun isRecentlyCalved(lastCalvingEpochDay: Long?, todayEpochDay: Long): Boolean {
        if (lastCalvingEpochDay == null) return false
        val delta = todayEpochDay - lastCalvingEpochDay
        return delta in 0L..7L
    }

    fun isGrandfatheredReadTime(
        acquisitionType: AcquisitionType,
        dateOfEntryEpochDay: Long?,
        storedFlag: Boolean,
        todayEpochDay: Long
    ): Boolean {
        if (storedFlag || acquisitionType == AcquisitionType.BORN) return true
        val entry = dateOfEntryEpochDay ?: return false
        return todayEpochDay >= entry + 8L
    }
}
