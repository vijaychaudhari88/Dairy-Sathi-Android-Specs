package com.vghost.dairysathiapp.core.common

import java.util.Locale

const val MISSING_NUMBER_PLACEHOLDER: String = "--"
private const val MAX_DISPLAY_DECIMALS = 10

/**
 * Formats a nullable [Double] for farmer-facing display (PRD 9.4).
 *
 * Returns [MISSING_NUMBER_PLACEHOLDER] (`"--"`) for `null`, [Double.NaN],
 * [Double.POSITIVE_INFINITY], or [Double.NEGATIVE_INFINITY].
 * Uses [Locale.ROOT] decimal dot with ASCII digits and `HALF_UP` rounding via
 * `java.util.Formatter` (e.g., `0.5` → `"1"`, `2.5` → `"3"`, `0.125` at `2` → `"0.13"`,
 * `12.345` at `2` → `"12.35"`, `1.005` at `2` → `"1.01"`).
 * Clamps [decimals] to `0..10` and normalizes negative zero (e.g., `-0.0` → `"0.00"`).
 */
fun safeDisplayNumber(value: Double?, decimals: Int = 2): String {
    if (value == null || !value.isFinite()) return MISSING_NUMBER_PLACEHOLDER
    val safeDecimals = decimals.coerceIn(0, MAX_DISPLAY_DECIMALS)
    val formatted = String.format(Locale.ROOT, "%.${safeDecimals}f", value)
    return if (formatted.startsWith("-") && formatted.drop(1).all { it == '0' || it == '.' }) {
        formatted.drop(1)
    } else {
        formatted
    }
}
