package com.vghost.dairysathiapp.core.common

import java.security.SecureRandom
import java.time.Clock
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thread-safe, Hilt-injectable ID generator per ADR-03 and PRD 3.1.
 *
 * - [pushId]: 20-char ASCII-ordered base62 (`0-9A-Za-z`) monotonic ID (8-char Unix ms prefix +
 *   12-char suffix, ~71.45 bits entropy on a fresh millisecond) for core synced Room entities.
 * - [uuidV7]: 36-char lowercase hyphenated RFC 9562 UUIDv7 string for append-only log tables
 *   (`individual_milk_logs`, `financial_categories`, `ai_telemetry_logs`).
 *
 * Invariants:
 * - Monotonicity is strictly **per-instance / per-process lifetime**. Cross-restart and
 *   cross-device ordering rely on `DualTimestamp` / `server_normalized_at` (Step 014).
 * - Same-millisecond [pushId] suffixes increment sequentially (`+1`), so they are **not**
 *   independent CSPRNG draws and must never be used as security tokens or nonces.
 * - Embedded timestamps are not authoritative business event times; store explicit `created_at`
 *   fields separately.
 */
@Singleton
class IdGenerator @Inject constructor(
    private val clock: Clock,
    private val secureRandom: SecureRandom,
) {
    private val pushLock = Any()
    private var lastPushMs: Long = -1L
    private var lastPushChars: IntArray = IntArray(PUSH_RAND_LEN)

    private val uuidLock = Any()
    private var lastUuidMs: Long = -1L
    private var lastUuidSeq: Int = 0

    /**
     * Generates a 20-char ASCII-ordered base62 (`0-9A-Za-z`) monotonic ID.
     *
     * Negative `clock.millis()` values are clamped to `0L`. Backward clock jumps clamp to
     * `lastPushMs` and carry-increment the 12-char suffix. Overflow past `MAX_PUSH_MS` throws
     * [IllegalStateException] without mutating prior state.
     */
    fun pushId(): String {
        val effectiveMs: Long
        val committedChars: IntArray

        synchronized(pushLock) {
            val rawMs = maxOf(0L, clock.millis())
            val sameOrEarlier = rawMs <= lastPushMs
            var candidateMs = if (sameOrEarlier) lastPushMs else rawMs
            val nextChars = IntArray(PUSH_RAND_LEN)

            if (sameOrEarlier) {
                lastPushChars.copyInto(nextChars)
                var carry = true
                for (i in PUSH_RAND_LEN - 1 downTo 0) {
                    if (!carry) break
                    val incremented = nextChars[i] + 1
                    if (incremented < BASE62_RADIX) {
                        nextChars[i] = incremented
                        carry = false
                    } else {
                        nextChars[i] = 0
                    }
                }
                if (carry) {
                    candidateMs++
                }
            } else {
                // Rejection-sampled nextInt(62) avoids modulo bias; kept inside pushLock because
                // it runs only on fresh-millisecond transitions with negligible single-device contention.
                for (i in 0 until PUSH_RAND_LEN) {
                    nextChars[i] = secureRandom.nextInt(BASE62_RADIX)
                }
            }

            if (candidateMs > MAX_PUSH_MS) {
                throw IllegalStateException("PushID timestamp overflow: $candidateMs")
            }

            lastPushMs = candidateMs
            lastPushChars = nextChars
            effectiveMs = candidateMs
            committedChars = nextChars.copyOf()
        }

        val out = CharArray(PUSH_TOTAL_LEN)
        var remaining = effectiveMs
        for (i in PUSH_TIME_LEN - 1 downTo 0) {
            out[i] = BASE62_CHARS[(remaining % BASE62_RADIX).toInt()]
            remaining /= BASE62_RADIX
        }
        for (i in 0 until PUSH_RAND_LEN) {
            out[PUSH_TIME_LEN + i] = BASE62_CHARS[committedChars[i]]
        }
        return String(out)
    }

    /**
     * Generates a 36-char lowercase RFC 9562 UUIDv7 monotonic string (`8-4-4-4-12`).
     *
     * Uses RFC 9562 Method 1 (`rand_a` 12-bit counter seeded with MSB cleared on each fresh
     * millisecond). On 12-bit overflow (`> 0x0FFF`), advances `effectiveMs` by `1` ms and resets
     * `rand_a` to `0`. Negative `clock.millis()` values are clamped to `0L`. Overflow past
     * `MAX_UUID_MS` throws [IllegalStateException] without mutating prior state.
     */
    fun uuidV7(): String {
        // Generated outside uuidLock to avoid holding the monitor across SecureRandom's lock on every call.
        val randB = secureRandom.nextLong()
        val effectiveMs: Long
        val seq: Int

        synchronized(uuidLock) {
            val rawMs = maxOf(0L, clock.millis())
            val candidateMs: Long
            val candidateSeq: Int

            if (rawMs <= lastUuidMs) {
                val nextSeq = lastUuidSeq + 1
                if (nextSeq > UUID_SEQ_MASK) {
                    candidateMs = lastUuidMs + 1
                    candidateSeq = 0
                } else {
                    candidateMs = lastUuidMs
                    candidateSeq = nextSeq
                }
            } else {
                candidateMs = rawMs
                candidateSeq = secureRandom.nextInt(UUID_SEQ_SEED_BOUND)
            }

            if (candidateMs > MAX_UUID_MS) {
                throw IllegalStateException("UUIDv7 timestamp overflow: $candidateMs")
            }

            lastUuidMs = candidateMs
            lastUuidSeq = candidateSeq
            effectiveMs = candidateMs
            seq = candidateSeq
        }

        val msb = (effectiveMs shl 16) or UUID_VERSION_7_BITS or (seq.toLong() and UUID_SEQ_MASK.toLong())
        val lsb = (randB and UUID_VARIANT_CLEAR_MASK) or Long.MIN_VALUE
        return UUID(msb, lsb).toString()
    }

    companion object {
        private const val BASE62_CHARS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz"
        private const val BASE62_RADIX = 62
        private const val PUSH_TIME_LEN = 8
        private const val PUSH_RAND_LEN = 12
        private const val PUSH_TOTAL_LEN = PUSH_TIME_LEN + PUSH_RAND_LEN

        /** `62^8 - 1` (~year 8888 UTC). */
        const val MAX_PUSH_MS: Long = 218_340_105_584_895L

        /** `2^48 - 1` (~year 10889 UTC). */
        const val MAX_UUID_MS: Long = 0xFFFF_FFFF_FFFFL

        private const val UUID_SEQ_MASK = 0x0FFF
        internal const val UUID_SEQ_SEED_BOUND = 0x0800
        private const val UUID_VERSION_7_BITS = 0x7000L
        private const val UUID_VARIANT_CLEAR_MASK = 0x3FFF_FFFF_FFFF_FFFFL
    }
}
