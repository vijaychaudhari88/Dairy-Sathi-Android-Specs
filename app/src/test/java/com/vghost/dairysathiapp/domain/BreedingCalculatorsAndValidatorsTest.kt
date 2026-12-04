package com.vghost.dairysathiapp.domain

import com.vghost.dairysathiapp.domain.model.AcquisitionType
import com.vghost.dairysathiapp.domain.model.AlertSeverity
import com.vghost.dairysathiapp.domain.model.Animal
import com.vghost.dairysathiapp.domain.model.AnimalStatus
import com.vghost.dairysathiapp.domain.model.BarnAlert
import com.vghost.dairysathiapp.domain.model.CalfBirthStatus
import com.vghost.dairysathiapp.domain.model.CycleRegularity
import com.vghost.dairysathiapp.domain.model.AiWindowZone
import com.vghost.dairysathiapp.domain.model.HeatIntensity
import com.vghost.dairysathiapp.domain.model.PdTestOutcome
import com.vghost.dairysathiapp.domain.model.PendingAiAction
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.model.ValidationCategory
import com.vghost.dairysathiapp.domain.rules.AnimalBreedingSnapshot
import com.vghost.dairysathiapp.domain.rules.BreedingAlertEvaluator
import com.vghost.dairysathiapp.domain.rules.BreedingValidationEngine
import com.vghost.dairysathiapp.domain.rules.CalvingDomainValidator
import com.vghost.dairysathiapp.domain.rules.CalvingDomainValidator.CalvingDateRoute
import com.vghost.dairysathiapp.domain.rules.DefaultEffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.EffectiveUtcClock
import com.vghost.dairysathiapp.domain.rules.EstrusAndAiCalculator
import com.vghost.dairysathiapp.domain.rules.EstrusAndAiCalculator.AiWindowResult
import com.vghost.dairysathiapp.domain.rules.EstrusAndAiCalculator.HeatPrediction
import com.vghost.dairysathiapp.domain.rules.EstrusAndAiCalculator.PendingAiResolution
import com.vghost.dairysathiapp.domain.rules.EstrusAndAiCalculator.ProxyHeatTarget
import com.vghost.dairysathiapp.domain.rules.HeatSnapshot
import com.vghost.dairysathiapp.domain.rules.PdAndBreedingKpiCalculator
import com.vghost.dairysathiapp.domain.rules.PdAndBreedingKpiCalculator.AiSnapshot
import com.vghost.dairysathiapp.domain.rules.PdAndBreedingKpiCalculator.CalvingSnapshot
import com.vghost.dairysathiapp.domain.rules.PdAndBreedingKpiCalculator.PdSnapshot
import com.vghost.dairysathiapp.domain.rules.PdAndBreedingKpiCalculator.PdWindowStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BreedingCalculatorsAndValidatorsTest {

    // ---------- EstrusAndAiCalculator ----------

    @Test
    fun standingHeatPlusMucusEscalatesWeakToStrong() {
        val (symptoms, intensity) = EstrusAndAiCalculator.normalizeSymptomsAndIntensity(
            setOf("Standing Heat", "Mucus Discharge"), HeatIntensity.WEAK
        )
        assertTrue("Standing Heat + Mucus present",
            symptoms.contains("Standing Heat") && symptoms.contains("Mucus Discharge"))
        assertEquals(HeatIntensity.STRONG, intensity)
    }

    @Test
    fun silentHeatPopulatesReducedMilkAndRestlessness() {
        val (symptoms, intensity) = EstrusAndAiCalculator.normalizeSymptomsAndIntensity(
            emptySet(), HeatIntensity.SILENT
        )
        assertEquals(HeatIntensity.SILENT, intensity)
        assertTrue(symptoms.contains("Reduced milk"))
        assertTrue(symptoms.contains("Slight restlessness"))
    }

    @Test
    fun cycleIntervalClassification() {
        assertEquals(CycleRegularity.SHORT_CYCLE, EstrusAndAiCalculator.classifyCycleInterval(9))
        assertEquals(CycleRegularity.SHORT_CYCLE, EstrusAndAiCalculator.classifyCycleInterval(10))
        assertEquals(CycleRegularity.SHORT_CYCLE, EstrusAndAiCalculator.classifyCycleInterval(14))
        assertEquals(CycleRegularity.REGULAR, EstrusAndAiCalculator.classifyCycleInterval(18))
        assertEquals(CycleRegularity.REGULAR, EstrusAndAiCalculator.classifyCycleInterval(21))
        assertEquals(CycleRegularity.REGULAR, EstrusAndAiCalculator.classifyCycleInterval(24))
        assertEquals(CycleRegularity.LONG_CYCLE, EstrusAndAiCalculator.classifyCycleInterval(25))
        assertEquals(CycleRegularity.LONG_CYCLE, EstrusAndAiCalculator.classifyCycleInterval(42))
        assertEquals(CycleRegularity.LONG_CYCLE, EstrusAndAiCalculator.classifyCycleInterval(45))
        assertEquals(CycleRegularity.IRREGULAR, EstrusAndAiCalculator.classifyCycleInterval(46))
    }

    @Test
    fun wmaNextHeatPredictionUsesLast3to5IntervalsAndWeights() {
        val heats = listOf(
            HeatSnapshot(epochDay = 100, intensity = HeatIntensity.STRONG),
            HeatSnapshot(epochDay = 121, intensity = HeatIntensity.MODERATE),
            HeatSnapshot(epochDay = 142, intensity = HeatIntensity.WEAK),
            HeatSnapshot(epochDay = 164, intensity = HeatIntensity.SILENT)
        )
        val pred = EstrusAndAiCalculator.predictNextHeatEpochDay(Species.COW, heats)
        assertNotNull(pred)
        assertTrue("predicted cycle within bounds", pred.predictedCycleDays in 18..24)
        assertFalse(pred.coldStart)
        assertEquals(3, pred.basisIntervals)
        assertEquals(4, pred.confidenceWindowDays) // last heat SILENT -> ±4d
    }

    @Test
    fun wmaColdStartFallsBackToSpeciesDefault() {
        val cow = EstrusAndAiCalculator.predictNextHeatEpochDay(Species.COW, emptyList())
        assertTrue(cow.coldStart)
        assertEquals(21, cow.predictedCycleDays)
        val buffalo = EstrusAndAiCalculator.predictNextHeatEpochDay(Species.BUFFALO, emptyList())
        assertTrue(buffalo.coldStart)
        assertEquals(22, buffalo.predictedCycleDays)
    }

    @Test
    fun wmaExcludesOutliersBelow10AndAbove45Days() {
        val heats = listOf(
            HeatSnapshot(epochDay = 100, intensity = HeatIntensity.MODERATE),
            HeatSnapshot(epochDay = 105, intensity = HeatIntensity.MODERATE), // 5d outlier -> excluded
            HeatSnapshot(epochDay = 126, intensity = HeatIntensity.MODERATE), // 21d valid
            HeatSnapshot(epochDay = 175, intensity = HeatIntensity.MODERATE)  // 49d outlier -> excluded
        )
        val pred = EstrusAndAiCalculator.predictNextHeatEpochDay(Species.COW, heats)
        assertEquals(1, pred.basisIntervals) // only the 21d interval
        assertEquals(21, pred.predictedCycleDays)
    }

    @Test
    fun nightAwareAiWindowTrafficLightAndNightShift() {
        // heat at epochDay 20_000, 00:00 UTC -> onset, 0h post heat -> Yellow, night warning
        val onset = EstrusAndAiCalculator.evaluateNightAwareAiWindow(20_000L * 86_400_000L, 7, 19)
        assertEquals(AiWindowZone.YELLOW, onset.zone)
        assertTrue(onset.nightWarning)

        // onset + 12h = 12:00 -> Green, not night
        val green = EstrusAndAiCalculator.evaluateNightAwareAiWindowByHours(12, 7, 19)
        assertEquals(AiWindowZone.GREEN, green.zone)
        assertFalse(green.nightWarning)

        // onset + 6h = 06:00 -> Yellow, night-warning -> shift to 06:00-07:00
        val earlyYellow = EstrusAndAiCalculator.evaluateNightAwareAiWindowByHours(6, 7, 19)
        assertEquals(AiWindowZone.YELLOW, earlyYellow.zone)
        assertTrue(earlyYellow.nightWarning)

        // onset + 20h = 20:00 -> Yellow
        val lateYellow = EstrusAndAiCalculator.evaluateNightAwareAiWindowByHours(20, 7, 19)
        assertEquals(AiWindowZone.YELLOW, lateYellow.zone)

        // onset + 30h -> Red (>24h)
        val red = EstrusAndAiCalculator.evaluateNightAwareAiWindowByHours(30, 7, 19)
        assertEquals(AiWindowZone.RED, red.zone)
    }

    @Test
    fun backwardProxyHeatClampedTo1900OnDMinus1() {
        val dayStart = 20_000L * 86_400_000L
        // AI at 20:00 UTC on day D. AI - 12h = 08:00 on D -> inside 07:00-19:00, no clamp.
        val noClamp = EstrusAndAiCalculator.computeBackwardProxyHeat(dayStart + 20L * 3_600_000L)
        assertFalse(noClamp.clamped)
        assertEquals(dayStart + 8L * 3_600_000L, noClamp.proxyUtcMs)

        // AI at 18:00 on D. AI - 12h = 06:00 on D -> outside 07-19 -> clamp to 19:00 on D-1.
        val clamp = EstrusAndAiCalculator.computeBackwardProxyHeat(dayStart + 18L * 3_600_000L)
        assertTrue(clamp.clamped)
        assertEquals(dayStart - 86_400_000L + 19L * 3_600_000L, clamp.proxyUtcMs)
        assertTrue(clamp.proxyUtcMs <= dayStart + 18L * 3_600_000L)
    }

    @Test
    fun pendingAiConflictSplitServiceMergeUnder36h() {
        val pendingAi = 20_000L * 86_400_000L
        val res: PendingAiResolution = EstrusAndAiCalculator.evaluatePendingAiConflict(
            Species.COW, pendingAi, pendingAi + 30L * 3_600_000L, true)
        assertEquals(PendingAiAction.SPLIT_SERVICE_MERGE, res.action)
        assertFalse(res.repeatBreeder)
    }

    @Test
    fun pendingAiConflictPromptAutoFailBetween36hAnd17d() {
        val pendingAi = 20_000L * 86_400_000L
        val res = EstrusAndAiCalculator.evaluatePendingAiConflict(
            Species.COW, pendingAi, pendingAi + 48L * 3_600_000L, true)
        assertEquals(PendingAiAction.PROMPT_AUTO_FAIL, res.action)
    }

    @Test
    fun pendingAiConflictAutoFailCascadeAt18dCow20dBuffalo() {
        val pendingAi = 20_000L * 86_400_000L
        val cow = EstrusAndAiCalculator.evaluatePendingAiConflict(
            Species.COW, pendingAi, pendingAi + 18L * 86_400_000L, false)
        assertEquals(PendingAiAction.AUTO_FAIL_CASCADE, cow.action)
        val buffalo19 = EstrusAndAiCalculator.evaluatePendingAiConflict(
            Species.BUFFALO, pendingAi, pendingAi + 19L * 86_400_000L, false)
        assertEquals(PendingAiAction.PROMPT_AUTO_FAIL, buffalo19.action) // <20d
        val buffalo20 = EstrusAndAiCalculator.evaluatePendingAiConflict(
            Species.BUFFALO, pendingAi, pendingAi + 20L * 86_400_000L, false)
        assertEquals(PendingAiAction.AUTO_FAIL_CASCADE, buffalo20.action)
    }

    // ---------- PdAndBreedingKpiCalculator ----------

    @Test
    fun pdWindowValidationHardBlockUnder21d() {
        assertTrue(PdAndBreedingKpiCalculator.evaluatePdWindow(20).requiresHardBlock)
        assertFalse(PdAndBreedingKpiCalculator.evaluatePdWindow(21).requiresHardBlock)
    }

    @Test
    fun pdWindowValidationEarlyWarning21To59AndOptimal60To90AndLateWarn100Plus() {
        assertEquals(PdWindowStatus.CATEGORY_B_EARLY_WARNING, PdAndBreedingKpiCalculator.evaluatePdWindow(21).status)
        assertEquals(PdWindowStatus.CATEGORY_B_EARLY_WARNING, PdAndBreedingKpiCalculator.evaluatePdWindow(59).status)
        assertEquals(PdWindowStatus.OPTIMAL, PdAndBreedingKpiCalculator.evaluatePdWindow(60).status)
        assertEquals(PdWindowStatus.OPTIMAL, PdAndBreedingKpiCalculator.evaluatePdWindow(90).status)
        assertEquals(PdWindowStatus.LATE_WARN, PdAndBreedingKpiCalculator.evaluatePdWindow(100).status)
        assertEquals(PdWindowStatus.LATE_WARN, PdAndBreedingKpiCalculator.evaluatePdWindow(120).status)
    }

    @Test
    fun expectedCalvingEpochDayAndDryTargetSpeciesBound() {
        val aiDay = 20_000L
        assertEquals(20_000L + 280, PdAndBreedingKpiCalculator.computeExpectedCalvingEpochDay(Species.COW, aiDay))
        assertEquals(20_000L + 310, PdAndBreedingKpiCalculator.computeExpectedCalvingEpochDay(Species.BUFFALO, aiDay))
        assertEquals(20_280L - 75, PdAndBreedingKpiCalculator.computeDryTargetEpochDay(Species.COW, 20_280L))
        assertEquals(20_310L - 90, PdAndBreedingKpiCalculator.computeDryTargetEpochDay(Species.BUFFALO, 20_310L))
    }

    @Test
    fun breedingKpisDeterministicFormulas() {
        val pds = listOf(
            PdSnapshot(outcome = PdTestOutcome.PREGNANT), PdSnapshot(outcome = PdTestOutcome.PREGNANT),
            PdSnapshot(outcome = PdTestOutcome.NOT_PREGNANT), PdSnapshot(outcome = PdTestOutcome.NOT_PREGNANT)
        )
        val calvings = listOf(
            CalvingSnapshot(calvingEpochDay = 20_000L), CalvingSnapshot(calvingEpochDay = 20_380L),
            CalvingSnapshot(calvingEpochDay = 20_760L)
        )
        val heats = listOf(
            HeatSnapshot(epochDay = 100, intensity = HeatIntensity.MODERATE, autoGenerated = false),
            HeatSnapshot(epochDay = 121, intensity = HeatIntensity.MODERATE, autoGenerated = false),
            HeatSnapshot(epochDay = 142, intensity = HeatIntensity.MODERATE, autoGenerated = true)
        )
        val kpis = PdAndBreedingKpiCalculator.computeBreedingKpis(emptyList(), pds, calvings, heats)
        assertEquals(50.0, kpis.conceptionRatePercent, 0.001)
        assertEquals(380.0, kpis.interCalvingPeriodDays, 0.001)
        assertEquals(66.666, kpis.heatDetectionRatePercent, 0.01)
    }

    // ---------- CalvingDomainValidator ----------

    @Test
    fun calvingDateDecisionSpeciesGestationBounds() {
        val aiDay = 20_000L
        val cowNormal = CalvingDomainValidator.validateCalvingDates(Species.COW, aiDay + 280, aiDay, null, aiDay + 300)
        assertTrue(cowNormal.allowed)
        assertFalse(cowNormal.requiresCategoryB)
        val cowLateButAllowed = CalvingDomainValidator.validateCalvingDates(Species.COW, aiDay + 315, aiDay, null, aiDay + 320)
        assertTrue(cowLateButAllowed.allowed)
        assertTrue(cowLateButAllowed.requiresCategoryB)
        val cowAbortion = CalvingDomainValidator.validateCalvingDates(Species.COW, aiDay + 249, aiDay, null, aiDay + 250)
        assertFalse(cowAbortion.allowed)
        assertEquals(CalvingDateRoute.ABORTION_ONLY, cowAbortion.route)

        val bufAbortion = CalvingDomainValidator.validateCalvingDates(Species.BUFFALO, aiDay + 269, aiDay, null, aiDay + 270)
        assertFalse(bufAbortion.allowed)
        assertEquals(CalvingDateRoute.ABORTION_ONLY, bufAbortion.route)
        val bufNormal = CalvingDomainValidator.validateCalvingDates(Species.BUFFALO, aiDay + 310, aiDay, null, aiDay + 320)
        assertTrue(bufNormal.allowed)
    }

    @Test
    fun interCalvingIntervalGuard() {
        val decision = CalvingDomainValidator.validateCalvingDates(
            Species.COW, 20_500L, null, 20_400L, 20_500L) // 100d since last calving < 240d
        assertFalse(decision.allowed)
    }

    @Test
    fun futureCalvingDateHardBlocked() {
        val decision = CalvingDomainValidator.validateCalvingDates(
            Species.COW, 20_000L + 10, null, null, 20_000L) // calving 10d in future
        assertFalse(decision.allowed)
    }

    @Test
    fun calvingOutcomeLiveBirthFullTermStillbirthIncrementsLactationAndAdult() {
        val live = CalvingDomainValidator.evaluateOutcome(
            Species.COW, 280, listOf(CalfBirthStatus.ALIVE_HEALTHY), false)
        assertTrue(live.createsCalvingRecord)
        assertTrue(live.incrementsLactation)
        assertTrue(live.heiferToAdult)
        assertFalse(live.skipLactationIncrement)

        val still = CalvingDomainValidator.evaluateOutcome(
            Species.COW, 270, listOf(CalfBirthStatus.STILLBORN), false)
        assertTrue(still.incrementsLactation)
        assertTrue(still.heiferToAdult)
    }

    @Test
    fun stillbirthPlusProlapseSkipsLactationAndBlocksAdult() {
        val sp = CalvingDomainValidator.evaluateOutcome(
            Species.COW, 270, listOf(CalfBirthStatus.STILLBORN), true)
        assertTrue(sp.createsCalvingRecord)
        assertTrue(sp.skipLactationIncrement)
        assertFalse(sp.incrementsLactation)
        assertFalse(sp.heiferToAdult)
    }

    @Test
    fun abortionCreatesZeroCalvingRecordAndSetsEarliestRebreed() {
        val ab = CalvingDomainValidator.evaluateOutcome(
            Species.COW, 249, listOf(CalfBirthStatus.STILLBORN), false)
        assertFalse(ab.createsCalvingRecord)
        assertFalse(ab.incrementsLactation)
        assertFalse(ab.heiferToAdult)
        assertEquals(45, ab.earliestRebreedDays)

        val abBuf = CalvingDomainValidator.evaluateOutcome(
            Species.BUFFALO, 269, listOf(CalfBirthStatus.STILLBORN), false)
        assertEquals(60, abBuf.earliestRebreedDays)
    }

    @Test
    fun newbornCalfNameAndTwinTagValidation() {
        assertEquals("Ganga-C2", CalvingDomainValidator.buildNewbornCalfName("Ganga", 2))
        assertEquals("ਗੰਗਾ-C1", CalvingDomainValidator.buildNewbornCalfName("ਗੰਗਾ", 1))
        assertTrue(CalvingDomainValidator.validateTwinTags("GJ-01", "GJ-02"))
        assertFalse(CalvingDomainValidator.validateTwinTags("GJ-01", "GJ-01"))
    }

    // ---------- Categories A–F (BreedingValidationEngine) ----------

    @Test
    fun categoryAMaleAndUnderageAndInbreedingHardBlocks() {
        val clock = DefaultEffectiveUtcClock(anchorUtcMs = 1_700_000_000_000L, elapsedRealtimeDeltaMs = 0L)
        val bull = Animal(
            animalId = com.vghost.dairysathiapp.domain.model.AnimalId("b1"),
            farmerId = com.vghost.dairysathiapp.domain.model.FarmerId("f1"),
            tagNumber = "T1", previousTags = emptyList(), name = "Bull", species = Species.COW,
            breed = "Gir", sex = Sex.MALE, ageEstimatorMode = com.vghost.dairysathiapp.domain.model.AgeEstimatorMode.ACTUAL,
            dobEpochDay = 20_000L, ageGroup = null, lactationNumber = null, motherId = null,
            fatherId = null, shedId = null, reproStatus = null, isQuarantined = false,
            withdrawalEndEpochDay = null, acquisitionType = AcquisitionType.BORN, purchaseDateEpochDay = null,
            isGrandfatheredStored = false, photoPath = null, status = AnimalStatus.ACTIVE,
            createdAtEpochMs = 0, updatedAtEpochMs = 0
        )
        val heifer = bull.copy(sex = Sex.FEMALE, dobEpochDay = 20_000L, lactationNumber = 0) // 0d old -> under 450d

        val resMale = BreedingValidationEngine.validateBreeding(bull, heifer, clock)
        assertTrue(resMale.blocked)
        assertEquals(ValidationCategory.A_HARD_BLOCK, resMale.category)

        val resUnderage = BreedingValidationEngine.validateBreeding(heifer, bull, clock)
        assertTrue(resUnderage.blocked)
        assertEquals(ValidationCategory.A_HARD_BLOCK, resUnderage.category)

        val daughter = heifer.copy(fatherId = com.vghost.dairysathiapp.domain.model.AnimalId("sire1"))
        val resInbred = BreedingValidationEngine.validateBreeding(
            daughter, bull.copy(animalId = com.vghost.dairysathiapp.domain.model.AnimalId("sire1")), clock)
        assertTrue(resInbred.blocked)
        assertEquals(ValidationCategory.A_HARD_BLOCK, resInbred.category)
    }

    @Test
    fun categoryBOverrideReasonMandatoryUpTo200Chars() {
        val short = BreedingValidationEngine.categoryBOverrideReason("ok")
        assertTrue(short.isValid)
        val long = BreedingValidationEngine.categoryBOverrideReason("a".repeat(201))
        assertFalse(long.isValid)
        val exact200 = BreedingValidationEngine.categoryBOverrideReason("a".repeat(200))
        assertTrue(exact200.isValid)
    }

    @Test
    fun categoryDSevenDayPurchasedGraceAndDay8Ratchet() {
        val entry = 20_000L
        assertTrue(BreedingValidationEngine.inGracePeriod(AcquisitionType.PURCHASED, entry, 20_007L))
        assertFalse(BreedingValidationEngine.inGracePeriod(AcquisitionType.PURCHASED, entry, 20_008L))
        assertFalse(BreedingValidationEngine.inGracePeriod(AcquisitionType.BORN, null, 20_000L))
    }

    @Test
    fun categoryFFutureEventAgainstEffectiveClockBlocked() {
        val clock = DefaultEffectiveUtcClock(anchorUtcMs = 1_700_000_000_000L, elapsedRealtimeDeltaMs = 0L)
        val today = clock.todayEpochDay(null)
        val res = BreedingValidationEngine.validateEventDate(today + 1, clock)
        assertTrue(res.blocked)
        assertEquals(ValidationCategory.A_HARD_BLOCK, res.category)
        assertFalse(BreedingValidationEngine.validateEventDate(today + 280, clock).blocked)
    }

    // ---------- BreedingAlertEvaluator ----------

    @Test
    fun breedingAlertEvaluatorReturnsAlertsForOverdueBreeding() {
        val animal = AnimalBreedingSnapshot(
            animalId = com.vghost.dairysathiapp.domain.model.AnimalId("a1"),
            animalName = "Ganga", species = Species.COW, sex = Sex.FEMALE,
            lastCalvingEpochDay = 20_000L, lastHeatEpochDay = null, lastAiEpochDay = null,
            consecutiveAiFailures = 0, lactationNumber = 1, status = AnimalStatus.ACTIVE,
            expectedCalvingEpochDay = null, dryTargetEpochDay = null
        )
        val alerts = BreedingAlertEvaluator.evaluateAnimalAlerts(animal, 20_370L) // 370d post-calving
        assertFalse(alerts.isEmpty())
        assertTrue(alerts.any { it.severity == AlertSeverity.YELLOW || it.severity == AlertSeverity.ORANGE })
    }

    // ---------- Formal randomized invariants ----------

    @Test
    fun formalPropertyWmaAndSpeciesGestationAcrossRandomizedInputs() {
        val rng = Random(7)
        repeat(300) {
            val species = if (rng.nextBoolean()) Species.COW else Species.BUFFALO
            val aiDay = rng.nextLong(15_000L, 25_000L)
            val ecd = PdAndBreedingKpiCalculator.computeExpectedCalvingEpochDay(species, aiDay)
            assertEquals(aiDay + species.standardGestationDays, ecd)
            val dry = PdAndBreedingKpiCalculator.computeDryTargetEpochDay(species, ecd)
            assertEquals(ecd - (if (species == Species.COW) 75 else 90), dry)

            val dob = rng.nextLong(1_000L, 10_000L)
            val today = dob + rng.nextLong(0L, 45L)
            val elig = com.vghost.dairysathiapp.domain.rules.AnimalDomainRules.evaluateDehorningEligibility(species, dob, today)
            if (species == Species.BUFFALO) {
                assertEquals(com.vghost.dairysathiapp.domain.model.DehorningEligibility.BLOCKED_BUFFALO, elig)
            } else if (dob == null) {
                assertEquals(com.vghost.dairysathiapp.domain.model.DehorningEligibility.UNKNOWN_REQUIRES_DOB, elig)
            } else {
                val age = today - dob
                val expected = if (age in 14L until 30L) com.vghost.dairysathiapp.domain.model.DehorningEligibility.ELIGIBLE
                else if (age >= 30L) com.vghost.dairysathiapp.domain.model.DehorningEligibility.BLOCKED_AGE_OVER_30D
                else com.vghost.dairysathiapp.domain.model.DehorningEligibility.ELIGIBLE
                assertEquals(expected, elig)
            }
        }
    }
}
