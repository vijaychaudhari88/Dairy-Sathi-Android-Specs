package com.example.app.domain.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/**
 * Deterministic Indian locale formatters for currency (₹ lakhs/crores grouping)
 * and day-first barn dates (DD/MM/YYYY).
 */
object IndianFormatters {
    private val barnDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    /**
     * Formats an integer rupee amount using Indian lakhs/crores digit grouping
     * (e.g., 150000 -> "₹1,50,000", -150000 -> "-₹1,50,000").
     */
    fun formatRupees(amount: Long): String {
        val prefix = if (amount < 0L) "-₹" else "₹"
        val digits = if (amount == Long.MIN_VALUE) {
            "9223372036854775808"
        } else {
            abs(amount).toString()
        }
        return "$prefix${groupIndianDigits(digits)}"
    }

    /**
     * Formats an integer rupee amount using Indian lakhs/crores digit grouping.
     */
    fun formatRupees(amount: Int): String = formatRupees(amount.toLong())

    /**
     * Formats a [LocalDate] as DD/MM/YYYY.
     */
    fun formatDate(date: LocalDate): String = date.format(barnDateFormatter)

    private fun groupIndianDigits(digits: String): String {
        if (digits.length <= 3) return digits

        val lastThree = digits.takeLast(3)
        val leading = digits.dropLast(3)

        val groupedLeading = buildString {
            var index = leading.length
            while (index > 0) {
                val start = maxOf(0, index - 2)
                if (isNotEmpty()) insert(0, ',')
                insert(0, leading.substring(start, index))
                index = start
            }
        }
        return "$groupedLeading,$lastThree"
    }
}
