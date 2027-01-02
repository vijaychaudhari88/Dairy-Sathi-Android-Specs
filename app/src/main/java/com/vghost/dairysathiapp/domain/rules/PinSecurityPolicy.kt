package com.vghost.dairysathiapp.domain.rules

import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

sealed interface PinAttemptDecision {
    data object Allowed : PinAttemptDecision
    data class LockedOut(val untilEpochMs: Long) : PinAttemptDecision
}

interface PinSecurityPolicy {
    fun hashPin(pin4Digits: String, saltHex: String): String
    fun verifyPin(pin4Digits: String, saltHex: String, expectedHash: String): Boolean
    fun evaluateAttempt(failedAttempts: Int, nowEpochMs: Long, lockoutUntilEpochMs: Long?): PinAttemptDecision
}

class DefaultPinSecurityPolicy : PinSecurityPolicy {
    override fun hashPin(pin4Digits: String, saltHex: String): String {
        require(pin4Digits.length == 4 && pin4Digits.all { it.isDigit() }) { "PIN must be 4 digits" }
        val spec = PBEKeySpec(pin4Digits.toCharArray(), saltHex.toByteArray(Charsets.UTF_8), ITERATIONS, KEY_LENGTH_BITS)
        val encoded = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return encoded.joinToString("") { "%02x".format(it) }
    }

    override fun verifyPin(pin4Digits: String, saltHex: String, expectedHash: String): Boolean {
        if (pin4Digits.length != 4 || !pin4Digits.all { it.isDigit() }) return false
        val actual = hashPin(pin4Digits, saltHex).toByteArray(Charsets.UTF_8)
        val expected = expectedHash.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(actual, expected)
    }

    /**
     * Legacy stateless lockout helper kept for existing domain tests.
     *
     * When `lockoutUntilEpochMs != null && nowEpochMs >= lockoutUntilEpochMs`, the cooldown has
     * expired and this method returns [PinAttemptDecision.Allowed]; callers MUST reset failed
     * attempt counters on success or re-lock on failure.
     * Authoritative escalating lockout state management lives in `core.security.PinManager`.
     */
    override fun evaluateAttempt(
        failedAttempts: Int,
        nowEpochMs: Long,
        lockoutUntilEpochMs: Long?
    ): PinAttemptDecision {
        if (lockoutUntilEpochMs != null && nowEpochMs < lockoutUntilEpochMs) {
            return PinAttemptDecision.LockedOut(lockoutUntilEpochMs)
        }
        val nextFailures = failedAttempts + 1
        return if (lockoutUntilEpochMs == null && nextFailures >= MAX_ATTEMPTS) {
            PinAttemptDecision.LockedOut(nowEpochMs + LOCKOUT_DURATION_MS)
        } else {
            PinAttemptDecision.Allowed
        }
    }

    companion object {
        private const val ITERATIONS = 10_000
        private const val KEY_LENGTH_BITS = 256
        const val MAX_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MS = 30_000L
    }
}
