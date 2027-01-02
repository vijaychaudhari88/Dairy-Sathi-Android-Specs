package com.vghost.dairysathiapp.core.security

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

sealed interface PinSetResult {
    data object Success : PinSetResult
    data object InvalidPinFormat : PinSetResult
    data object AlreadyConfigured : PinSetResult
}

sealed interface PinVerifyResult {
    data object Unlocked : PinVerifyResult
    data class WrongPin(val remainingAttempts: Int) : PinVerifyResult
    data class LockedOut(val remainingMs: Long, val lockoutUntilMs: Long) : PinVerifyResult
    data object PinNotConfigured : PinVerifyResult
    data object InvalidPinFormat : PinVerifyResult
    data object CorruptState : PinVerifyResult
}

sealed interface PinResetResult {
    data object Success : PinResetResult
    data object ReauthRequired : PinResetResult
    data object InvalidPinFormat : PinResetResult
}

/**
 * Single-use, non-cacheable re-authentication boundary supplied by the caller
 * (e.g., active Firebase re-auth or BiometricPrompt / device credential).
 * PinManager never caches results across calls.
 */
fun interface ReauthVerifier {
    suspend fun verifyReauth(): Boolean
}

/**
 * Canonical Step 021 offline 4-digit PIN manager backed by Step 020's [SecurePrefsStore].
 *
 * Security invariants:
 * - Only PBKDF2-HMAC-SHA256 digest (`12_000` iterations, 256-bit) and unique 16-byte random salt
 *   are stored (inside Tink AES-256-GCM encrypted DataStore).
 * - Constant-time digest comparison via [MessageDigest.isEqual].
 * - All state transitions serialize on an internal [Mutex] and commit atomically via
 *   [SecurePrefsStore.update].
 * - `setPin` is first-time setup only; replacing or disabling an existing PIN requires [ReauthVerifier].
 * - Residual risks: forward wall-clock jump bypasses wall-clock lockout; `SecurePrefsStore`
 *   corruption recovery returns empty defaults (follow-up wiring must require re-auth on reset).
 * - Heap caveat: public API accepts immutable [String], so plaintext characters may remain until GC;
 *   local [CharArray]/[ByteArray] buffers and [PBEKeySpec] are zeroed in `finally`.
 */
@Singleton
class PinManager internal constructor(
    private val securePrefsStore: SecurePrefsStore,
    private val clockMs: () -> Long,
    private val secureRandom: SecureRandom,
    private val defaultDispatcher: CoroutineDispatcher = Dispatchers.Default,
    private val iterations: Int = DEFAULT_PBKDF2_ITERATIONS,
) {
    private val stateMutex = Mutex()

    init {
        require(iterations >= MIN_PBKDF2_ITERATIONS) {
            "PBKDF2 iterations must be >= $MIN_PBKDF2_ITERATIONS"
        }
    }

    @Inject
    constructor(securePrefsStore: SecurePrefsStore) : this(
        securePrefsStore = securePrefsStore,
        clockMs = System::currentTimeMillis,
        secureRandom = SecureRandom(),
        defaultDispatcher = Dispatchers.Default,
        iterations = DEFAULT_PBKDF2_ITERATIONS,
    )

    suspend fun isPinConfigured(): Boolean {
        val prefs = securePrefsStore.readSnapshot()
        return !prefs.pinHash.isNullOrBlank() && !prefs.pinSalt.isNullOrBlank()
    }

    suspend fun setPin(pin: String): PinSetResult {
        if (!isValidPinFormat(pin)) return PinSetResult.InvalidPinFormat
        val (saltB64, hashB64) = deriveSaltAndHash(pin)
        var outcome: PinSetResult = PinSetResult.AlreadyConfigured
        stateMutex.withLock {
            securePrefsStore.update { current ->
                if (!current.pinHash.isNullOrBlank() || !current.pinSalt.isNullOrBlank()) {
                    outcome = PinSetResult.AlreadyConfigured
                    current
                } else {
                    outcome = PinSetResult.Success
                    current.copy(
                        pinHash = hashB64,
                        pinSalt = saltB64,
                        pinFailedAttempts = 0,
                        pinLockoutUntilMs = 0L,
                        lastActiveEpochMs = clockMs(),
                    )
                }
            }
        }
        return outcome
    }

    suspend fun verifyPin(pin: String): PinVerifyResult {
        if (!isValidPinFormat(pin)) return PinVerifyResult.InvalidPinFormat
        return stateMutex.withLock {
            val prefs = securePrefsStore.readSnapshot()
            val nowMs = clockMs()
            val hasHash = !prefs.pinHash.isNullOrBlank()
            val hasSalt = !prefs.pinSalt.isNullOrBlank()

            if (!hasHash && !hasSalt) return@withLock PinVerifyResult.PinNotConfigured
            if (hasHash != hasSalt) return@withLock PinVerifyResult.CorruptState

            if (prefs.pinLockoutUntilMs > nowMs) {
                val remainingMs = (prefs.pinLockoutUntilMs - nowMs).coerceAtMost(MAX_LOCKOUT_MS)
                return@withLock PinVerifyResult.LockedOut(
                    remainingMs = remainingMs,
                    lockoutUntilMs = prefs.pinLockoutUntilMs,
                )
            }

            val saltBytes = decodeBase64OrNull(prefs.pinSalt!!)
            val expectedBytes = decodeBase64OrNull(prefs.pinHash!!)
            if (saltBytes == null ||
                expectedBytes == null ||
                saltBytes.size != SALT_LENGTH_BYTES ||
                expectedBytes.size != DERIVED_KEY_LENGTH_BYTES
            ) {
                saltBytes?.fill(0)
                expectedBytes?.fill(0)
                return@withLock PinVerifyResult.CorruptState
            }

            val actualBytes = try {
                deriveKeyBytes(pin, saltBytes)
            } finally {
                saltBytes.fill(0)
            }

            val matches = try {
                MessageDigest.isEqual(actualBytes, expectedBytes)
            } finally {
                actualBytes.fill(0)
                expectedBytes.fill(0)
            }

            var result: PinVerifyResult = PinVerifyResult.CorruptState
            securePrefsStore.update { current ->
                if (matches) {
                    result = PinVerifyResult.Unlocked
                    current.copy(
                        pinFailedAttempts = 0,
                        pinLockoutUntilMs = 0L,
                        lastActiveEpochMs = nowMs,
                    )
                } else {
                    val nextAttempts = saturatingIncrement(current.pinFailedAttempts.coerceAtLeast(0))
                    if (nextAttempts < MAX_FAILED_ATTEMPTS) {
                        result = PinVerifyResult.WrongPin(MAX_FAILED_ATTEMPTS - nextAttempts)
                        current.copy(
                            pinFailedAttempts = nextAttempts,
                            pinLockoutUntilMs = 0L,
                        )
                    } else {
                        val backoffMs = lockoutDurationForAttempts(nextAttempts)
                        val untilMs = nowMs + backoffMs
                        result = PinVerifyResult.LockedOut(
                            remainingMs = backoffMs,
                            lockoutUntilMs = untilMs,
                        )
                        current.copy(
                            pinFailedAttempts = nextAttempts,
                            pinLockoutUntilMs = untilMs,
                        )
                    }
                }
            }
            result
        }
    }

    suspend fun recordActivity() {
        stateMutex.withLock {
            securePrefsStore.update { current ->
                val nowMs = clockMs()
                val hasCompletePin = !current.pinHash.isNullOrBlank() && !current.pinSalt.isNullOrBlank()
                val isLockedOut = current.pinLockoutUntilMs > nowMs
                val isActiveWindow = current.lastActiveEpochMs > 0L &&
                    nowMs >= current.lastActiveEpochMs &&
                    (nowMs - current.lastActiveEpochMs) < INACTIVITY_TIMEOUT_MS
                if (hasCompletePin && !isLockedOut && isActiveWindow) {
                    current.copy(lastActiveEpochMs = nowMs)
                } else {
                    current
                }
            }
        }
    }

    suspend fun shouldRequirePin(): Boolean {
        val prefs = securePrefsStore.readSnapshot()
        val nowMs = clockMs()
        val hasHash = !prefs.pinHash.isNullOrBlank()
        val hasSalt = !prefs.pinSalt.isNullOrBlank()

        if (!hasHash && !hasSalt) return false
        if (hasHash != hasSalt) return true
        if (prefs.pinLockoutUntilMs > nowMs) return true
        if (prefs.lastActiveEpochMs <= 0L) return true
        if (nowMs < prefs.lastActiveEpochMs) return true
        return (nowMs - prefs.lastActiveEpochMs) >= INACTIVITY_TIMEOUT_MS
    }

    suspend fun disablePin(reauthVerifier: ReauthVerifier): PinResetResult {
        if (!invokeReauthSafely(reauthVerifier)) return PinResetResult.ReauthRequired
        stateMutex.withLock {
            securePrefsStore.update { current ->
                current.copy(
                    pinHash = null,
                    pinSalt = null,
                    pinFailedAttempts = 0,
                    pinLockoutUntilMs = 0L,
                    lastActiveEpochMs = 0L,
                )
            }
        }
        return PinResetResult.Success
    }

    suspend fun resetPin(newPin: String, reauthVerifier: ReauthVerifier): PinResetResult {
        if (!isValidPinFormat(newPin)) return PinResetResult.InvalidPinFormat
        if (!invokeReauthSafely(reauthVerifier)) return PinResetResult.ReauthRequired
        val (saltB64, hashB64) = deriveSaltAndHash(newPin)
        stateMutex.withLock {
            securePrefsStore.update { current ->
                current.copy(
                    pinHash = hashB64,
                    pinSalt = saltB64,
                    pinFailedAttempts = 0,
                    pinLockoutUntilMs = 0L,
                    lastActiveEpochMs = clockMs(),
                )
            }
        }
        return PinResetResult.Success
    }

    private suspend fun invokeReauthSafely(verifier: ReauthVerifier): Boolean = try {
        verifier.verifyReauth()
    } catch (e: CancellationException) {
        throw e
    } catch (_: Exception) {
        false
    }

    private fun isValidPinFormat(pin: String): Boolean =
        pin.length == PIN_LENGTH && pin.all { it in '0'..'9' }

    private fun decodeBase64OrNull(value: String): ByteArray? = try {
        Base64.getDecoder().decode(value)
    } catch (_: IllegalArgumentException) {
        null
    }

    private suspend fun deriveSaltAndHash(pin: String): Pair<String, String> {
        val saltBytes = ByteArray(SALT_LENGTH_BYTES)
        secureRandom.nextBytes(saltBytes)
        return try {
            val hashBytes = deriveKeyBytes(pin, saltBytes)
            try {
                Base64.getEncoder().encodeToString(saltBytes) to
                    Base64.getEncoder().encodeToString(hashBytes)
            } finally {
                hashBytes.fill(0)
            }
        } finally {
            saltBytes.fill(0)
        }
    }

    private suspend fun deriveKeyBytes(pin: String, saltBytes: ByteArray): ByteArray =
        withContext(defaultDispatcher) {
            val chars = pin.toCharArray()
            val spec = PBEKeySpec(chars, saltBytes, iterations, DERIVED_KEY_LENGTH_BITS)
            try {
                SecretKeyFactory.getInstance(KDF_ALGORITHM).generateSecret(spec).encoded
            } finally {
                spec.clearPassword()
                chars.fill('\u0000')
            }
        }

    private fun saturatingIncrement(value: Int): Int =
        if (value == Int.MAX_VALUE) Int.MAX_VALUE else value + 1

    private fun lockoutDurationForAttempts(attempts: Int): Long = when {
        attempts <= MAX_FAILED_ATTEMPTS -> LOCKOUT_TIER_1_MS
        attempts == MAX_FAILED_ATTEMPTS + 1 -> LOCKOUT_TIER_2_MS
        else -> MAX_LOCKOUT_MS
    }

    companion object {
        const val PIN_LENGTH = 4
        const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
        const val MIN_PBKDF2_ITERATIONS = 10_000
        const val DEFAULT_PBKDF2_ITERATIONS = 12_000
        const val SALT_LENGTH_BYTES = 16
        const val DERIVED_KEY_LENGTH_BYTES = 32
        const val DERIVED_KEY_LENGTH_BITS = DERIVED_KEY_LENGTH_BYTES * 8
        const val MAX_FAILED_ATTEMPTS = 5
        const val LOCKOUT_TIER_1_MS = 30_000L
        const val LOCKOUT_TIER_2_MS = 120_000L
        const val MAX_LOCKOUT_MS = 300_000L
        const val INACTIVITY_TIMEOUT_MS = 15 * 60 * 1000L
    }
}
