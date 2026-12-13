package com.vghost.dairysathiapp.domain.rules

/**
 * Monotonic effective UTC clock.
 *
 * effectiveMs = max(lastKnownServerNormalizedAtMs ?: 0L, anchorUtcMs + elapsedRealtimeDeltaMs)
 *
 * Backward device-clock jumps can never regress effective UTC time below the
 * anchor + monotonic elapsed-realtime delta, so offline backward clock tampering
 * cannot bypass future-date, age, or withdrawal locks. Zero Android imports.
 */
interface EffectiveUtcClock {
    fun nowUtcMs(lastKnownServerNormalizedAtMs: Long?): Long
    fun todayEpochDay(lastKnownServerNormalizedAtMs: Long?): Long
}

class DefaultEffectiveUtcClock(
    private val anchorUtcMs: Long,
    private val elapsedRealtimeDeltaMs: Long
) : EffectiveUtcClock {

    override fun nowUtcMs(lastKnownServerNormalizedAtMs: Long?): Long =
        maxOf(lastKnownServerNormalizedAtMs ?: 0L, anchorUtcMs + elapsedRealtimeDeltaMs)

    override fun todayEpochDay(lastKnownServerNormalizedAtMs: Long?): Long =
        nowUtcMs(lastKnownServerNormalizedAtMs) / 86_400_000L
}
