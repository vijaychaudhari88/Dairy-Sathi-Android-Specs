package com.vghost.dairysathiapp.core.common

/**
 * Conflated warning payload for `MainScaffold`'s non-blocking `ClockDriftWarningDialog`
 * when observed `|serverTimeMs - deviceTimeMs| > 1 hour` or an offset sample overflows /
 * exceeds the 30-day outlier bound (PRD 2.5).
 */
data class ClockDriftEvent(
    val serverTimeMs: Long,
    val deviceTimeMs: Long,
    val offsetMs: Long?,
    val avgOffsetMs: Long,
    val sampleCount: Int,
    val outlierRejected: Boolean,
    val detectedAtUtcIso: String,
)
