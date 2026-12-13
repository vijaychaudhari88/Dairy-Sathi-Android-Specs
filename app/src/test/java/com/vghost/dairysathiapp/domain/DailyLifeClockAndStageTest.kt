package com.vghost.dairysathiapp.domain

import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.MilkingOverride
import com.vghost.dairysathiapp.domain.model.ProductionDimension
import com.vghost.dairysathiapp.domain.model.ProductionStage
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.model.Slice2AgeGroup
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import com.vghost.dairysathiapp.domain.rules.DailyLifeClock
import com.vghost.dairysathiapp.domain.rules.EffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.ProductionStageMachine
import com.vghost.dairysathiapp.domain.rules.DefaultEffectiveUtcClock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DailyLifeClockAndStageTest {

    // ---------- EffectiveUtcClock (RED) ----------

    @Test
    fun effectiveUtcClockNeverRegressesPastAnchorPlusDelta() {
        val clock = DefaultEffectiveUtcClock(anchorUtcMs = 1_700_000_000_000L, elapsedRealtimeDeltaMs = 10_000L)
        // Server knows a later time: effective moves forward.
        assertEquals(1_700_000_100_000L, clock.nowUtcMs(1_700_000_100_000L))
        // Server clock jumps backward: effective must NOT regress below anchor + delta.
        assertEquals(1_700_000_010_000L, clock.nowUtcMs(0L))
        assertEquals(1_700_000_010_000L, clock.nowUtcMs(1_699_999_999_999L))
        // Null server falls back to anchor + delta.
        assertEquals(1_700_000_010_000L, clock.nowUtcMs(null))
    }

    @Test
    fun effectiveUtcClockTodayEpochDayDerivesFromEffectiveMs() {
        val clock = DefaultEffectiveUtcClock(anchorUtcMs = 1_700_000_000_000L, elapsedRealtimeDeltaMs = 0L)
        val day = clock.todayEpochDay(1_700_086_400_000L) // +1 day
        assertEquals(1_700_000_000_000L / 86_400_000L + 1, day)
    }

    // ---------- DailyLifeClock age-gates (RED) ----------

    @Test
    fun ageGroupProgressesCalfWeanerHeiferYoungBullBullByExactDays() {
        val dob = 20_000L
        // CALF 0-209d
        assertEquals(Slice2AgeGroup.CALF, DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, dob, 0, dob + 209, null))
        // WEANER 210-394d
        assertEquals(Slice2AgeGroup.WEANER, DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, dob, 0, dob + 210, null))
        assertEquals(Slice2AgeGroup.WEANER, DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, dob, 0, dob + 394, null))
        // HEIFER 395-729d female (lactationNumber == 0)
        assertEquals(Slice2AgeGroup.HEIFER, DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, dob, 0, dob + 395, null))
        assertEquals(Slice2AgeGroup.HEIFER, DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, dob, 0, dob + 729, null))
        // YOUNG_BULL 395-729d male
        assertEquals(Slice2AgeGroup.YOUNG_BULL, DailyLifeClock.evaluateAgeGroup(Sex.MALE, dob, 0, dob + 395, null))
        assertEquals(Slice2AgeGroup.YOUNG_BULL, DailyLifeClock.evaluateAgeGroup(Sex.MALE, dob, 0, dob + 729, null))
        // BULL >=730d male
        assertEquals(Slice2AgeGroup.BULL, DailyLifeClock.evaluateAgeGroup(Sex.MALE, dob, 0, dob + 730, null))
        assertEquals(Slice2AgeGroup.BULL, DailyLifeClock.evaluateAgeGroup(Sex.MALE, dob, 0, dob + 731, null))
    }

    @Test
    fun nulliparousFemaleNeverBecomesAdultByAgeAlone() {
        val dob = 20_000L
        // Even at very large age, a nulliparous female stays HEIFER unless a qualifying calving occurred.
        assertEquals(Slice2AgeGroup.HEIFER, DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, dob, 0, dob + 20_000L, null))
        // A female with lactationNumber > 0 (already calved) is ADULT.
        assertEquals(Slice2AgeGroup.ADULT, DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, dob, 1, dob + 730, null))
        // A male at the same age is BULL, never ADULT.
        assertEquals(Slice2AgeGroup.BULL, DailyLifeClock.evaluateAgeGroup(Sex.MALE, dob, 0, dob + 730, null))
    }

    @Test
    fun breedingAndMilkingAgeGates() {
        val dob = 20_000L
        // Breeding floor 450d (15m)
        assertTrue((dob + 450L - dob) >= DailyLifeClock.BREEDING_MIN_DAYS)
        assertFalse((dob + 449L - dob) >= DailyLifeClock.BREEDING_MIN_DAYS)
        // Milk floor 730d (24m)
        assertTrue((dob + 730L - dob) >= DailyLifeClock.BULL_OR_MILK_MIN_DAYS)
        assertFalse((dob + 729L - dob) >= DailyLifeClock.BULL_OR_MILK_MIN_DAYS)
    }

    @Test
    fun nulliparousHeiferGetsLowFertilityAdvisoryAt48mWithoutChangingAgeGroup() {
        val dob = 20_000L
        assertEquals(Slice2AgeGroup.HEIFER, DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, dob, 0, dob + 1460, null))
        assertEquals(Slice2AgeGroup.HEIFER, DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, dob, 0, dob + 1461, null))
        assertFalse((dob + 1459 - dob) >= DailyLifeClock.LOW_FERTILITY_HEIFER_DAYS)
        assertTrue((dob + 1460 - dob) >= DailyLifeClock.LOW_FERTILITY_HEIFER_DAYS)
    }

    @Test
    fun estimatedToRefinedDobSelfHealsOnFirstCalving() {
        // Estimated mode keeps fallback group until dob supplied / qualifying calving.
        assertEquals(
            Slice2AgeGroup.HEIFER,
            DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, null, 0, 30_000L, Slice2AgeGroup.HEIFER)
        )
        // Once DOB is known, exact ageDays rules apply regardless of fallback.
        assertEquals(
            Slice2AgeGroup.ADULT,
            DailyLifeClock.evaluateAgeGroup(Sex.FEMALE, 20_000L, 1, 20_000L + 730, null)
        )
    }

    @Test
    fun isRecentlyCalvedIsZeroToSevenDays() {
        val calving = 20_000L
        assertTrue(DailyLifeClock.isRecentlyCalved(calving, calving + 0))
        assertTrue(DailyLifeClock.isRecentlyCalved(calving, calving + 7))
        assertFalse(DailyLifeClock.isRecentlyCalved(calving, calving + 8))
        assertFalse(DailyLifeClock.isRecentlyCalved(null, 30_000L))
    }

    @Test
    fun isGrandfatheredReadTimeSevenDayRatchet() {
        val entry = 20_000L
        // PURCHASED not grandfathered before day 8.
        assertFalse(DailyLifeClock.isGrandfatheredReadTime(AcquisitionType.PURCHASED, entry, false, entry + 7))
        assertTrue(DailyLifeClock.isGrandfatheredReadTime(AcquisitionType.PURCHASED, entry, false, entry + 8))
        // Stored flag short-circuits.
        assertTrue(DailyLifeClock.isGrandfatheredReadTime(AcquisitionType.PURCHASED, entry, true, entry))
        // BORN animals are grandfathered.
        assertTrue(DailyLifeClock.isGrandfatheredReadTime(AcquisitionType.BORN, null, false, entry))
    }

    // ---------- ProductionStageMachine mutual exclusions (RED) ----------

    @Test
    fun validateActiveStagesEnforcesLactationAndReproductionExclusions() {
        val milkingOpen = mapOf(ProductionDimension.LACTATION to ProductionStage.MILKING, ProductionDimension.REPRODUCTION to ProductionStage.OPEN)
        assertTrue(ProductionStageMachine.validateActiveStages(milkingOpen))

        val dryPregnant = mapOf(ProductionDimension.LACTATION to ProductionStage.DRY, ProductionDimension.REPRODUCTION to ProductionStage.PREGNANT)
        assertTrue(ProductionStageMachine.validateActiveStages(dryPregnant))

        // Each dimension holds exactly one active stage, so same-dimension
        // exclusions (MILKING⊕DRY, PREGNANT⊕OPEN⊕BARREN) are structural: a
        // Map<Dimension, Stage> cannot hold two stages for one dimension.
        // validateActiveStages confirms each entry is dimension-valid.
        assertTrue(ProductionStageMachine.validateActiveStages(
            mapOf(ProductionDimension.LACTATION to ProductionStage.DRY)
        ))
        assertFalse(ProductionStageMachine.validateActiveStages(
            mapOf(ProductionDimension.POST_PARTUM to ProductionStage.MILKING)
        ))
    }

    @Test
    fun validConcurrentCombinationsAreAccepted() {
        assertTrue(ProductionStageMachine.validateActiveStages(
            mapOf(ProductionDimension.LACTATION to ProductionStage.MILKING, ProductionDimension.REPRODUCTION to ProductionStage.BARREN)
        ))
        assertTrue(ProductionStageMachine.validateActiveStages(
            mapOf(ProductionDimension.LACTATION to ProductionStage.DRY, ProductionDimension.REPRODUCTION to ProductionStage.BARREN)
        ))
        assertTrue(ProductionStageMachine.validateActiveStages(
            mapOf(
                ProductionDimension.LACTATION to ProductionStage.MILKING,
                ProductionDimension.REPRODUCTION to ProductionStage.OPEN,
                ProductionDimension.POST_PARTUM to ProductionStage.RECENTLY_CALVED
            )
        ))
    }

    @Test
    fun applyQualifyingCalvingSwitchesToMilkingAndOpen() {
        val current = mapOf(
            ProductionDimension.LACTATION to ProductionStage.DRY,
            ProductionDimension.REPRODUCTION to ProductionStage.BARREN
        )
        val result = ProductionStageMachine.applyQualifyingCalving(current, MilkingOverride.AUTO)
        assertEquals(ProductionStage.MILKING, result[ProductionDimension.LACTATION])
        assertEquals(ProductionStage.OPEN, result[ProductionDimension.REPRODUCTION])
    }

    @Test
    fun applyQualifyingCalvingRespectsMilkingOverrideNo() {
        val current = mapOf(ProductionDimension.LACTATION to ProductionStage.DRY, ProductionDimension.REPRODUCTION to ProductionStage.OPEN)
        val result = ProductionStageMachine.applyQualifyingCalving(current, MilkingOverride.NO)
        assertEquals(ProductionStage.DRY, result[ProductionDimension.LACTATION])
        assertEquals(ProductionStage.OPEN, result[ProductionDimension.REPRODUCTION])
    }

    @Test
    fun applyPositivePdSwitchesReproductionToPregnant() {
        val current = mapOf(ProductionDimension.REPRODUCTION to ProductionStage.OPEN)
        val result = ProductionStageMachine.applyPositivePd(current)
        assertEquals(ProductionStage.PREGNANT, result[ProductionDimension.REPRODUCTION])
    }

    @Test
    fun applyNegativePdSwitchesPregnantToOpen() {
        val current = mapOf(ProductionDimension.REPRODUCTION to ProductionStage.PREGNANT)
        val result = ProductionStageMachine.applyNegativePdOrAutoFail(current)
        assertEquals(ProductionStage.OPEN, result[ProductionDimension.REPRODUCTION])
    }

    @Test
    fun applyPregnancyLossSwitchesPregnantToOpen() {
        val current = mapOf(ProductionDimension.REPRODUCTION to ProductionStage.PREGNANT)
        val result = ProductionStageMachine.applyPregnancyLoss(current)
        assertEquals(ProductionStage.OPEN, result[ProductionDimension.REPRODUCTION])
    }

    @Test
    fun applyDryOffSwitchesMilkingToDryUnlessOverrideYes() {
        val current = mapOf(ProductionDimension.LACTATION to ProductionStage.MILKING)
        assertEquals(ProductionStage.DRY, ProductionStageMachine.applyDryOff(current, MilkingOverride.AUTO)[ProductionDimension.LACTATION])
        assertEquals(ProductionStage.MILKING, ProductionStageMachine.applyDryOff(current, MilkingOverride.YES)[ProductionDimension.LACTATION])
    }

    @Test
    fun milkingOverrideYesForcesMilkingNoForcesDry() {
        val base = mapOf(ProductionDimension.LACTATION to ProductionStage.DRY, ProductionDimension.REPRODUCTION to ProductionStage.OPEN)
        assertEquals(ProductionStage.MILKING, ProductionStageMachine.applyQualifyingCalving(base, MilkingOverride.YES)[ProductionDimension.LACTATION])
        val dryBase = mapOf(ProductionDimension.LACTATION to ProductionStage.MILKING)
        assertEquals(ProductionStage.DRY, ProductionStageMachine.applyDryOff(dryBase, MilkingOverride.NO)[ProductionDimension.LACTATION])
    }

    // ---------- Formal randomized invariants (RED) ----------

    @Test
    fun formalPropertyInvariantsAcrossRandomizedAgeInputs() {
        val rng = Random(42)
        repeat(500) {
            val sex = if (rng.nextBoolean()) Sex.FEMALE else Sex.MALE
            val dob = rng.nextLong(15_000L, 25_000L)
            val today = dob + rng.nextLong(0L, 30_000L)
            val lactationNumber = rng.nextInt(0, 3)
            val group = DailyLifeClock.evaluateAgeGroup(sex, dob, lactationNumber, today, null)
            val ageDays = today - dob

            // Male never HEIFER/ADULT; female never BULL/YOUNG_BULL.
            when {
                sex == Sex.MALE -> assertTrue(group == Slice2AgeGroup.CALF || group == Slice2AgeGroup.WEANER || group == Slice2AgeGroup.YOUNG_BULL || group == Slice2AgeGroup.BULL)
                sex == Sex.FEMALE -> assertTrue(group == Slice2AgeGroup.CALF || group == Slice2AgeGroup.WEANER || group == Slice2AgeGroup.HEIFER || group == Slice2AgeGroup.ADULT)
            }

            // Threshold consistency.
            when {
                ageDays in 0L until 210L -> assertEquals(Slice2AgeGroup.CALF, group)
                ageDays in 210L until 395L -> assertEquals(Slice2AgeGroup.WEANER, group)
                ageDays in 395L until 730L -> {
                    if (sex == Sex.MALE) {
                        assertEquals(Slice2AgeGroup.YOUNG_BULL, group)
                    } else {
                        // HEIFER if nulliparous, ADULT if already calved (qualifying calving sets lactationNumber > 0).
                        val expected = if (lactationNumber > 0) Slice2AgeGroup.ADULT else Slice2AgeGroup.HEIFER
                        assertEquals(expected, group)
                    }
                }
                else -> {
                    if (sex == Sex.MALE) assertEquals(Slice2AgeGroup.BULL, group)
                    else assertTrue(group == Slice2AgeGroup.HEIFER || group == Slice2AgeGroup.ADULT)
                }
            }
        }
    }

    @Test
    fun formalPropertyMutualExclusionHoldsOnEveryTransition() {
        val validStates: List<Map<ProductionDimension, ProductionStage>> = listOf(
            mapOf(ProductionDimension.LACTATION to ProductionStage.MILKING, ProductionDimension.REPRODUCTION to ProductionStage.OPEN),
            mapOf(ProductionDimension.LACTATION to ProductionStage.DRY, ProductionDimension.REPRODUCTION to ProductionStage.PREGNANT),
            mapOf(ProductionDimension.LACTATION to ProductionStage.MILKING, ProductionDimension.REPRODUCTION to ProductionStage.BARREN)
        )
        for (state in validStates) {
            assertTrue(ProductionStageMachine.validateActiveStages(state))
            assertTrue(ProductionStageMachine.validateActiveStages(ProductionStageMachine.applyPositivePd(state)))
            assertTrue(ProductionStageMachine.validateActiveStages(ProductionStageMachine.applyNegativePdOrAutoFail(state)))
            assertTrue(ProductionStageMachine.validateActiveStages(ProductionStageMachine.applyDryOff(state, MilkingOverride.AUTO)))
        }
    }
}
