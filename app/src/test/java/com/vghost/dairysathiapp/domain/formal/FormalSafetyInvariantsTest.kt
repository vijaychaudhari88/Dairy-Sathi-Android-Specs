package com.vghost.dairysathiapp.domain.formal

import com.vghost.dairysathiapp.domain.finance.BatchPaiseAllocator
import com.vghost.dairysathiapp.domain.health.DehorningEligibility as HealthDehorningEligibility
import com.vghost.dairysathiapp.domain.health.DehorningValidator
import com.vghost.dairysathiapp.domain.health.QuarantineGuard
import com.vghost.dairysathiapp.domain.health.WithdrawalCalculator
import com.vghost.dairysathiapp.domain.model.DehorningEligibility as RulesDehorningEligibility
import com.vghost.dairysathiapp.domain.model.ReproStatus
import com.vghost.dairysathiapp.domain.model.Sex
import com.vghost.dairysathiapp.domain.model.Species
import com.vghost.dairysathiapp.domain.rules.AnimalDomainRules
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Deterministic exhaustive & seeded property-based verification of Dairy Sathi's
 * highest-cost safety and conservation invariants against the real Kotlin domain code.
 *
 * Scope & sync commit recorded in .agents/skills/formal-dairy-sathi/SKILL.md.
 * Seed is fixed (0xDA15A71L) for 100% reproducibility.
 */
class FormalSafetyInvariantsTest {

    private val seed = 0xDA15A71L

    @Test
    fun `dehorning eligibility is cattle-only and strictly under 30 days (non-negative age parity)`() {
        val dob = 10_000L
        for (species in Species.entries) {
            for (alreadyDehorned in listOf(false, true)) {
                assertEquals(
                    if (alreadyDehorned) HealthDehorningEligibility.ALREADY_DEHORNED
                    else if (species != Species.COW) HealthDehorningEligibility.BLOCKED_BUFFALO
                    else HealthDehorningEligibility.UNKNOWN_REQUIRES_DOB,
                    DehorningValidator.checkEligibility(species, null, dob + 5L, alreadyDehorned)
                )
            }
            for (ageDays in -5..45) {
                val ref = dob + ageDays
                val rulesRes = AnimalDomainRules.evaluateDehorningEligibility(species, dob, ref)
                if (species == Species.BUFFALO) {
                    assertEquals(RulesDehorningEligibility.BLOCKED_BUFFALO, rulesRes)
                    assertEquals(
                        HealthDehorningEligibility.BLOCKED_BUFFALO,
                        DehorningValidator.checkEligibility(species, dob, ref, alreadyDehorned = false)
                    )
                } else {
                    val expectedEligible = ageDays in 0 until 30
                    assertEquals(
                        "Rules eligibility mismatch for ageDays=$ageDays",
                        expectedEligible,
                        rulesRes == RulesDehorningEligibility.ELIGIBLE
                    )
                    // Non-negative parity between AnimalDomainRules and DehorningValidator.
                    // Negative age (ref < dob) is a documented open finding in DehorningValidator.
                    if (ageDays >= 0) {
                        val healthRes = DehorningValidator.checkEligibility(species, dob, ref, alreadyDehorned = false)
                        assertEquals(
                            "Health vs Rules dehorning mismatch for ageDays=$ageDays",
                            rulesRes.name,
                            healthRes.name
                        )
                    }
                }
            }
        }
    }

    @Test
    fun `withdrawal end date is monotonic and enforces milk sale lock across 2000 seeded chains`() {
        val rng = Random(seed)
        repeat(2_000) { iter ->
            var currentEnd: Long? = null
            val steps = rng.nextInt(1, 8)
            repeat(steps) {
                val treatDay = rng.nextLong(0L, 40_000L)
                val withdrawalDays = rng.nextInt(-3, 61)
                val nextEnd = WithdrawalCalculator.computeMonotonicEndEpochDay(
                    existingEndEpochDay = currentEnd,
                    treatmentEpochDay = treatDay,
                    withdrawalDays = withdrawalDays
                )
                if (currentEnd != null) {
                    assertNotNull("iter=$iter: withdrawalEnd must never disappear", nextEnd)
                    assertTrue(
                        "iter=$iter: monotonic violation prev=$currentEnd next=$nextEnd",
                        nextEnd!! >= currentEnd!!
                    )
                }
                if (withdrawalDays > 0) {
                    assertNotNull(nextEnd)
                    assertTrue(
                        "iter=$iter: nextEnd=$nextEnd < treatDay+days=${treatDay + withdrawalDays}",
                        nextEnd!! >= treatDay + withdrawalDays
                    )
                }
                currentEnd = nextEnd
            }
            if (currentEnd != null) {
                val end = currentEnd!!
                assertTrue(WithdrawalCalculator.isWithdrawalActive(end, end))
                assertTrue(AnimalDomainRules.isUnderActiveWithdrawal(end, end))
                assertFalse(AnimalDomainRules.isMilkSaleAllowed(Sex.FEMALE, end, end))
                assertFalse(WithdrawalCalculator.isWithdrawalActive(end, end + 1L))
                assertFalse(AnimalDomainRules.isUnderActiveWithdrawal(end, end + 1L))
                assertTrue(AnimalDomainRules.isMilkSaleAllowed(Sex.FEMALE, end, end + 1L))
            }
        }
    }

    @Test
    fun `quarantine blocks sale and transfer exhaustively`() {
        val exitReasons = listOf("SOLD", "TRANSFERRED", "DIED", "EUTHANIZED", "CULLED", "OTHER", "")
        for (quarantined in listOf(false, true)) {
            assertEquals(!quarantined, AnimalDomainRules.isSaleOrTransferAllowed(quarantined))
            for (reason in exitReasons) {
                val allowed = QuarantineGuard.canExitHerd(quarantined, reason)
                if (quarantined && (reason == "SOLD" || reason == "TRANSFERRED")) {
                    assertFalse("quarantined animal exited via $reason", allowed)
                } else {
                    assertTrue("unexpected block for quarantined=$quarantined reason=$reason", allowed)
                }
            }
        }
    }

    @Test
    fun `batch paise allocator conserves total paise with max 1 paisa skew across 2000 inputs`() {
        val rng = Random(seed + 1L)
        val boundaryTotals = listOf(0L, 1L, 2L, 99L, 100L, 101L, 9_999L, Long.MAX_VALUE / 4L)
        for (total in boundaryTotals) {
            for (count in listOf(1, 2, 3, 7, 13, 100)) {
                assertPaiseConservation(total, count)
            }
        }
        repeat(2_000) {
            val total = rng.nextLong(0L, 100_000_000L)
            val count = rng.nextInt(1, 200)
            assertPaiseConservation(total, count)
        }
    }

    private fun assertPaiseConservation(total: Long, count: Int) {
        val parts = BatchPaiseAllocator.split(total, count)
        assertEquals("count mismatch for total=$total count=$count", count, parts.size)
        assertTrue("negative part for total=$total count=$count", parts.all { it >= 0L })
        assertEquals("paise conservation violated for total=$total count=$count", total, parts.sum())
        assertTrue(
            "skew > 1 paisa for total=$total count=$count",
            parts.max() - parts.min() <= 1L
        )
    }

    @Test
    fun `male exclusion and species gestation bounds hold exhaustively`() {
        for (sex in Sex.entries) {
            if (sex == Sex.MALE) {
                assertFalse(AnimalDomainRules.isFemaleWorkflowAllowed(sex))
                assertNull(AnimalDomainRules.normalizeReproStatus(sex, ReproStatus.PREGNANT))
                assertFalse(AnimalDomainRules.isMilkSaleAllowed(sex, null, 10_000L))
            } else {
                assertTrue(AnimalDomainRules.isFemaleWorkflowAllowed(sex))
                assertEquals(ReproStatus.PREGNANT, AnimalDomainRules.normalizeReproStatus(sex, ReproStatus.PREGNANT))
            }
        }
        for (species in Species.entries) {
            val std = if (species == Species.COW) 280 else 310
            val min = if (species == Species.COW) 250 else 270
            assertEquals(10_000L + std, AnimalDomainRules.expectedCalvingEpochDay(species, 10_000L))
            for (delta in 240..320) {
                assertEquals(
                    "gestation viability mismatch species=$species delta=$delta",
                    delta >= min,
                    AnimalDomainRules.isViableGestation(species, 10_000L, 10_000L + delta)
                )
            }
        }
    }
}
