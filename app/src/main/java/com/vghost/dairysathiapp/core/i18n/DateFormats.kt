package com.vghost.dairysathiapp.core.i18n

import com.vghost.dairysathiapp.domain.model.BarnLocale
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Indian date, 12-hour localized time, and Financial Year (`Apr 1 – Mar 31`) helpers
 * per Step 016, PRD 9.5, and PRD 11.1 (Report 5).
 */
object DateFormats {

    private val DATE_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ROOT)

    private val TIME_12H_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("hh:mm", Locale.ROOT)

    /** Formats [date] as `DD/MM/YYYY` with ASCII digits. */
    fun formatDate(date: LocalDate): String = date.format(DATE_FORMATTER)

    /**
     * Formats [epochDay] as `DD/MM/YYYY`.
     * Valid negative epoch days are supported (`-1L` → `"31/12/1969"`); out-of-range values
     * propagate `java.time.DateTimeException`.
     */
    fun formatEpochDay(epochDay: Long): String = formatDate(LocalDate.ofEpochDay(epochDay))

    /**
     * Formats [time] in 12-hour `hh:mm` with localized period label:
     * - [BarnLocale.EN]: `AM` / `PM`
     * - [BarnLocale.GU]: 4 barn periods matching `ui/i18n/BarnStrings.kt:496-499`
     *   (`સવાર` 04:00–11:59, `બપોર` 12:00–16:59, `સાંજ` 17:00–20:59, `રાત` 21:00–03:59)
     * - [BarnLocale.HI]: matching 4 periods (`सुबह`, `दोपहर`, `शाम`, `रात`)
     */
    fun formatTime12h(time: LocalTime, locale: BarnLocale = BarnLocale.EN): String {
        val hhmm = time.format(TIME_12H_FORMATTER)
        val hour = time.hour
        val period = when (locale) {
            BarnLocale.EN -> if (hour < 12) "AM" else "PM"
            BarnLocale.GU -> when (hour) {
                in 4..11 -> "સવાર"
                in 12..16 -> "બપોર"
                in 17..20 -> "સાંજ"
                else -> "રાત"
            }
            BarnLocale.HI -> when (hour) {
                in 4..11 -> "सुबह"
                in 12..16 -> "दोपहर"
                in 17..20 -> "शाम"
                else -> "रात"
            }
        }
        return "$hhmm $period"
    }

    /**
     * Returns the Indian Financial Year label (`Apr 1 – Mar 31`) for [date],
     * e.g. `2026-03-31` → `"FY 2025-26"`, `2026-04-01` → `"FY 2026-27"`.
     */
    fun financialYear(date: LocalDate): String {
        val startYear = fyStartYear(date)
        val endTwoDigits = Math.floorMod(startYear + 1, 100).toString().padStart(2, '0')
        return "FY $startYear-$endTwoDigits"
    }

    /**
     * Returns inclusive `(startDate, endDate)` bounds (`Apr 1` to `Mar 31`) for Report 5 queries.
     * Valid for years `1..9998`.
     */
    fun financialYearBounds(date: LocalDate): Pair<LocalDate, LocalDate> {
        val startYear = fyStartYear(date)
        return LocalDate.of(startYear, 4, 1) to LocalDate.of(startYear + 1, 3, 31)
    }

    private fun fyStartYear(date: LocalDate): Int =
        if (date.monthValue >= 4) date.year else date.year - 1
}
