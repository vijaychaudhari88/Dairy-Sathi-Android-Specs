package com.vghost.dairysathiapp.core.common

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/** Canonical wire values for `timestamp_confidence` per PRD 3.1. */
object TimestampConfidence {
    const val VERIFIED: String = "verified"
    const val ESTIMATED: String = "estimated"
}

/**
 * Dual timestamp payload per PRD 2.5.
 *
 * - [userRecordedAtIsoTz]: fixed-width ms local ISO 8601 with numeric offset (`+05:30` / `+00:00`)
 *   for **UI display only**.
 * - [serverNormalizedAtUtcIso]: fixed-width ms UTC ISO 8601 (`Z`) for **validation, sorting,
 *   gestation math, and LWW conflict ordering only**.
 * - [userRecordedAtEpochMs] and [serverNormalizedAtEpochMs] match the exact epoch milliseconds
 *   formatted into the corresponding ISO strings (compatibility with legacy Room `Long` columns).
 */
data class DualStamp(
    val userRecordedAtIsoTz: String,
    val serverNormalizedAtUtcIso: String,
    val timestampConfidence: String,
    val clockDriftDetected: Boolean,
    val clockUnverified: Boolean = false,
    val userRecordedAtEpochMs: Long,
    val serverNormalizedAtEpochMs: Long,
)

/** Outcome returned by [DualTimestampProvider.recordOffset]. */
data class OffsetRecordResult(
    val accepted: Boolean,
    val offsetMs: Long?,
    val clockDriftDetected: Boolean,
    val outlierRejected: Boolean,
    val avgOffsetMs: Long,
    val sampleCount: Int,
)

/**
 * Thread-safe, Hilt-injectable dual-timestamp generator and rolling 5-sample clock-drift tracker
 * per PRD 2.5, PRD 3.1, PRD 4.1, and Step 014.
 *
 * Invariants:
 * - Local timezone is resolved dynamically via [zoneProvider] (`ZoneId::systemDefault` in production)
 *   so `AppModule`'s `Clock.systemUTC()` never flattens `+05:30` IST to `+00:00`.
 * - UTC timestamps use fixed `.SSS'Z'` format to avoid `Instant.toString()`'s lexicographic sort
 *   trap (`'.' (46) < 'Z' (90)`).
 * - [clockDriftEvent] is conflated UI dialog state (latest unresolved warning), not a lossless queue.
 * - Persistence (`rolling_clock_offsets_json`) is deferred to Step 020 (`SecurePrefsStore.kt`).
 *   On cold restart prior to Step 020, the rolling window is empty and `clockUnverified = true`.
 */
@Singleton
class DualTimestampProvider internal constructor(
    private val clock: Clock,
    private val zoneProvider: () -> ZoneId,
    private val rawMillisProvider: () -> Long,
) {
    @Inject
    constructor(clock: Clock) : this(
        clock = clock,
        zoneProvider = ZoneId::systemDefault,
        rawMillisProvider = System::currentTimeMillis,
    )

    private val lock = Any()
    private val offsets = ArrayDeque<Long>(MAX_OFFSET_SAMPLES)
    private var lastObservedDrifted: Boolean = false
    private val _clockDriftEvent = MutableStateFlow<ClockDriftEvent?>(null)

    /** Conflated latest unresolved clock-drift warning (`null` when clear). */
    val clockDriftEvent: StateFlow<ClockDriftEvent?> = _clockDriftEvent.asStateFlow()

    /** Returns the truncating integer mean of accepted sync offsets (`0L` when empty). */
    fun avgOffsetMs(): Long = synchronized(lock) { computeAvgLocked() }

    /**
     * Records a `(serverTimeMs - deviceTimeMs)` sync sample in the rolling 5-sample window.
     *
     * Rejects arithmetic overflows and outliers outside `[-30d, +30d]` without mutating the window,
     * while still flagging `clockDriftDetected = true` and updating [clockDriftEvent].
     */
    fun recordOffset(
        serverTimeMs: Long,
        deviceTimeMs: Long = clock.millis(),
    ): OffsetRecordResult {
        val rawOffset: Long? = try {
            Math.subtractExact(serverTimeMs, deviceTimeMs)
        } catch (_: ArithmeticException) {
            null
        }
        val outlierRejected = rawOffset == null || rawOffset !in -MAX_OFFSET_MS..MAX_OFFSET_MS
        val driftDetected = rawOffset == null || rawOffset !in -DRIFT_THRESHOLD_MS..DRIFT_THRESHOLD_MS

        val avg: Long
        val count: Int
        synchronized(lock) {
            lastObservedDrifted = driftDetected
            if (!outlierRejected) {
                if (offsets.size == MAX_OFFSET_SAMPLES) {
                    offsets.removeFirst()
                }
                offsets.addLast(rawOffset)
            }
            avg = computeAvgLocked()
            count = offsets.size
            if (driftDetected) {
                _clockDriftEvent.value = ClockDriftEvent(
                    serverTimeMs = serverTimeMs,
                    deviceTimeMs = deviceTimeMs,
                    offsetMs = rawOffset,
                    avgOffsetMs = avg,
                    sampleCount = count,
                    outlierRejected = outlierRejected,
                    detectedAtUtcIso = formatUtc(clock.millis()),
                )
            }
        }

        return OffsetRecordResult(
            accepted = !outlierRejected,
            offsetMs = rawOffset,
            clockDriftDetected = driftDetected,
            outlierRejected = outlierRejected,
            avgOffsetMs = avg,
            sampleCount = count,
        )
    }

    /** Produces a calibrated [DualStamp] using the current rolling average sync offset. */
    fun now(isOffline: Boolean = false): DualStamp {
        val deviceNowMs = clock.millis()
        val zone = zoneProvider()
        val avg: Long
        val unverified: Boolean
        val drifted: Boolean
        synchronized(lock) {
            avg = computeAvgLocked()
            unverified = offsets.isEmpty()
            drifted = lastObservedDrifted || avg !in -DRIFT_THRESHOLD_MS..DRIFT_THRESHOLD_MS
        }

        val normalizedMs = saturatingAdd(deviceNowMs, avg)
        val confidence = if (isOffline || unverified) {
            TimestampConfidence.ESTIMATED
        } else {
            TimestampConfidence.VERIFIED
        }

        return DualStamp(
            userRecordedAtIsoTz = formatLocal(deviceNowMs, zone),
            serverNormalizedAtUtcIso = formatUtc(normalizedMs),
            timestampConfidence = confidence,
            clockDriftDetected = drifted,
            clockUnverified = unverified,
            userRecordedAtEpochMs = deviceNowMs,
            serverNormalizedAtEpochMs = normalizedMs,
        )
    }

    /**
     * MOCK DATA GENERATOR ONLY (PRD 2.5 exception).
     * Reads raw `System.currentTimeMillis()` and never applies `avgOffsetMs` or mutates drift state.
     */
    fun rawSystemStamp(): DualStamp {
        val rawMs = rawMillisProvider()
        val zone = zoneProvider()
        return DualStamp(
            userRecordedAtIsoTz = formatLocal(rawMs, zone),
            serverNormalizedAtUtcIso = formatUtc(rawMs),
            timestampConfidence = TimestampConfidence.ESTIMATED,
            clockDriftDetected = false,
            clockUnverified = false,
            userRecordedAtEpochMs = rawMs,
            serverNormalizedAtEpochMs = rawMs,
        )
    }

    /**
     * Clears [clockDriftEvent] to `null` after dialog dismissal.
     * Intentionally preserves `lastObservedDrifted` until a calibrated non-drifted sample arrives.
     */
    fun clearDriftEvent() {
        synchronized(lock) {
            _clockDriftEvent.value = null
        }
    }

    /** Returns an immutable defensive copy of the current rolling offset window. */
    fun snapshotOffsets(): List<Long> = synchronized(lock) { offsets.toList() }

    /**
     * Restores persisted sync offsets (Step 020 readiness).
     * Filters outside `[-30d, +30d]`, keeps the last 5 samples, and does not emit [clockDriftEvent].
     */
    fun restoreOffsets(offsets: List<Long>) {
        val valid = offsets.filter { it in -MAX_OFFSET_MS..MAX_OFFSET_MS }.takeLast(MAX_OFFSET_SAMPLES)
        synchronized(lock) {
            this.offsets.clear()
            valid.forEach(this.offsets::addLast)
            lastObservedDrifted =
                (this.offsets.lastOrNull() ?: 0L) !in -DRIFT_THRESHOLD_MS..DRIFT_THRESHOLD_MS
        }
    }

    private fun computeAvgLocked(): Long =
        if (offsets.isEmpty()) 0L else offsets.sum() / offsets.size

    private fun formatUtc(epochMs: Long): String =
        UTC_ISO_FORMATTER.format(Instant.ofEpochMilli(epochMs))

    private fun formatLocal(epochMs: Long, zone: ZoneId): String =
        LOCAL_ISO_FORMATTER.withZone(zone).format(Instant.ofEpochMilli(epochMs))

    private fun saturatingAdd(a: Long, b: Long): Long = try {
        Math.addExact(a, b)
    } catch (_: ArithmeticException) {
        if (b >= 0L) Long.MAX_VALUE else Long.MIN_VALUE
    }

    companion object {
        const val MAX_OFFSET_SAMPLES: Int = 5
        const val DRIFT_THRESHOLD_MS: Long = 3_600_000L
        const val MAX_OFFSET_MS: Long = 30L * 86_400_000L

        private val UTC_ISO_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT)
                .withZone(ZoneOffset.UTC)

        private val LOCAL_ISO_FORMATTER: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSxxx", Locale.ROOT)
    }
}
