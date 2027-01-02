package com.vghost.dairysathiapp.domain

import com.vghost.dairysathiapp.domain.model.Paise
import com.vghost.dairysathiapp.domain.rules.DefaultPhoneticSearchMatcher
import com.vghost.dairysathiapp.domain.rules.DefaultPinSecurityPolicy
import com.vghost.dairysathiapp.domain.rules.IndianLocaleFormatter
import com.vghost.dairysathiapp.domain.rules.PinAttemptDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class PhoneticAndFormatterTest {

    @Test
    fun indianLocaleFormatterFormatsPaiseDatesAndUnits() {
        assertEquals("₹0", IndianLocaleFormatter.formatPaise(Paise(0L)))
        assertEquals("₹500", IndianLocaleFormatter.formatPaise(Paise(50_000L)))
        assertEquals("₹1,50,000", IndianLocaleFormatter.formatPaise(Paise(15_000_000L)))
        assertEquals("-₹1,50,000", IndianLocaleFormatter.formatPaise(Paise(-15_000_000L)))
        assertEquals("₹1,23,45,678", IndianLocaleFormatter.formatPaise(Paise(1_234_567_800L)))

        val epochDay = LocalDate.of(2026, 3, 5).toEpochDay()
        assertEquals("05/03/2026", IndianLocaleFormatter.formatEpochDay(epochDay))
        assertEquals("12.5 L", IndianLocaleFormatter.formatLiters(12.5))
        assertEquals("4.0 kg", IndianLocaleFormatter.formatKg(4.0))
    }

    @Test
    fun pinSecurityPolicyHashesVerifiesAndEnforces30sLockout() {
        val policy = DefaultPinSecurityPolicy()
        val salt = "0102030405060708"
        val hash = policy.hashPin("4829", salt)
        assertTrue(policy.verifyPin("4829", salt, hash))
        assertFalse(policy.verifyPin("0000", salt, hash))

        val locked = policy.evaluateAttempt(failedAttempts = 4, nowEpochMs = 100_000L, lockoutUntilEpochMs = null)
        assertTrue(locked is PinAttemptDecision.LockedOut)
        assertEquals(130_000L, (locked as PinAttemptDecision.LockedOut).untilEpochMs)

        val stillLocked = policy.evaluateAttempt(failedAttempts = 5, nowEpochMs = 120_000L, lockoutUntilEpochMs = 130_000L)
        assertTrue(stillLocked is PinAttemptDecision.LockedOut)

        val unlockedAfterCooldown = policy.evaluateAttempt(failedAttempts = 5, nowEpochMs = 130_000L, lockoutUntilEpochMs = 130_000L)
        assertTrue(unlockedAfterCooldown is PinAttemptDecision.Allowed)

        // Post-reset: when caller clears lockoutUntilEpochMs, 5th failure locks out again
        val relockedAfterReset = policy.evaluateAttempt(failedAttempts = 4, nowEpochMs = 140_000L, lockoutUntilEpochMs = null)
        assertTrue(relockedAfterReset is PinAttemptDecision.LockedOut)
        assertEquals(170_000L, (relockedAfterReset as PinAttemptDecision.LockedOut).untilEpochMs)
    }

    @Test
    fun phoneticTransliteratorAndBoundedLevenshteinUnder50MsOn1500Rows() {
        val matcher = DefaultPhoneticSearchMatcher()
        val tokens = matcher.buildPhoneticTokens("ગંગા", "GJ-01", listOf("OLD-1"), "Gir")
        assertTrue(tokens.contains("ganga") || tokens.contains("gng"))

        val indicKeys = matcher.transliterateLatinToIndicKeys("ganga")
        assertTrue(indicKeys.any { it.contains("ગ") || it.contains("ग") })

        assertEquals(1, matcher.boundedLevenshteinDistance("ganga", "gnga", 2))
        assertNull(matcher.boundedLevenshteinDistance("ganga", "murrah", 2))

        val corpus = (1..1500).map { idx ->
            matcher.buildPhoneticTokens("ગાય_$idx", "GJ-$idx", emptyList(), "Gir")
        }
        val startNs = System.nanoTime()
        val hits = corpus.count { matcher.boundedLevenshteinDistance("gj-99", it.take(10), 2) != null }
        val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L
        assertNotNull(hits)
        assertTrue("Expected < 50ms but took ${elapsedMs}ms", elapsedMs < 50L)
    }
}
